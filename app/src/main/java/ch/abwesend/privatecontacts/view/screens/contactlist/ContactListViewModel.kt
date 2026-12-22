package ch.abwesend.privatecontacts.view.screens.contactlist

import android.net.Uri
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.abwesend.privatecontacts.domain.lib.flow.Debouncer
import ch.abwesend.privatecontacts.domain.lib.flow.InactiveResource
import ch.abwesend.privatecontacts.domain.lib.flow.LoadingResource
import ch.abwesend.privatecontacts.domain.lib.flow.MutableResourceStateFlow
import ch.abwesend.privatecontacts.domain.lib.flow.ReadyResource
import ch.abwesend.privatecontacts.domain.lib.flow.ResourceFlow
import ch.abwesend.privatecontacts.domain.lib.flow.ResourceStateFlow
import ch.abwesend.privatecontacts.domain.lib.flow.emitInactive
import ch.abwesend.privatecontacts.domain.lib.flow.mapReady
import ch.abwesend.privatecontacts.domain.lib.flow.mutableResourceStateFlow
import ch.abwesend.privatecontacts.domain.lib.flow.withLoadingState
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.contact.ContactId
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.domain.model.contact.IContactBaseWithAccountInformation
import ch.abwesend.privatecontacts.domain.model.contactgroup.IContactGroup
import ch.abwesend.privatecontacts.domain.model.importexport.VCardVersion
import ch.abwesend.privatecontacts.domain.model.result.batch.ContactIdBatchChangeResult
import ch.abwesend.privatecontacts.domain.model.sync.SyncResult
import ch.abwesend.privatecontacts.domain.model.sync.SyncStatus
import kotlinx.coroutines.flow.Flow
import ch.abwesend.privatecontacts.domain.service.ContactExportService
import ch.abwesend.privatecontacts.domain.service.ContactLoadService
import ch.abwesend.privatecontacts.domain.service.ContactSaveService
import ch.abwesend.privatecontacts.domain.service.ContactTypeChangeService
import ch.abwesend.privatecontacts.domain.service.FullTextSearchService
import ch.abwesend.privatecontacts.domain.service.interfaces.PermissionService
import ch.abwesend.privatecontacts.domain.service.interfaces.ISyncScheduler
import ch.abwesend.privatecontacts.domain.service.sync.ContactSyncService
import ch.abwesend.privatecontacts.domain.util.injectAnywhere
import ch.abwesend.privatecontacts.view.model.ContactListScreenState
import ch.abwesend.privatecontacts.view.model.result.BulkContactDeleteResult
import ch.abwesend.privatecontacts.view.model.result.BulkContactExportResult
import ch.abwesend.privatecontacts.view.model.result.BulkOperationResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

private const val MINIMUM_REFRESH_MILLIS = 800L
private const val ACCOUNT_SYNC_RELOAD_MILLIS = 8_000L

class ContactListViewModel : ViewModel() {
    private val loadService: ContactLoadService by injectAnywhere()
    private val saveService: ContactSaveService by injectAnywhere()
    private val searchService: FullTextSearchService by injectAnywhere()
    private val typeChangeService: ContactTypeChangeService by injectAnywhere()
    private val exportService: ContactExportService by injectAnywhere()
    private val permissionService: PermissionService by injectAnywhere()
    private val syncService: ContactSyncService by injectAnywhere()
    private val syncScheduler: ISyncScheduler by injectAnywhere()

    private var showSearch: Boolean = false
        set(value) {
            field = value
            updateScreenState()
        }

    /** current content of the search-field (might not have started filtering for it yet) */
    private var searchText: String = ""
        set(value) {
            field = value
            updateScreenState()
        }

    private var bulkModeEnabled: Boolean = false
        set(value) {
            field = value
            updateScreenState()
        }

    private var bulkModeSelectedContacts: Set<IContactBase> = emptySet()
        set(value) {
            field = value
            updateScreenState()
        }

    private val _screenState: MutableState<ContactListScreenState> =
        mutableStateOf(ContactListScreenState.Normal)
    val screenState: State<ContactListScreenState> = _screenState

    /** the currently applied search-filter for the list */
    private var currentFilter: String? = null

    /** each tab keeps its own list, so that swiping between tabs shows both lists at once */
    private val contactLoadingJobs: MutableMap<ContactListTab, Job> = mutableMapOf()
    private val contactsPerTab: Map<ContactListTab, MutableResourceStateFlow<List<IContactBase>>> =
        ContactListTab.entries.associateWith { mutableResourceStateFlow(InactiveResource()) }

    /** the tabs whose lists are kept loaded (the visible tabs that may be read) */
    private var loadedTabs: Set<ContactListTab> = setOf(ContactListTab.default)

    /** the names of the contact-groups by which the list is currently filtered */
    private val groupFilter = ContactGroupFilterState()
    val contactGroupFilter: State<Set<String>> = groupFilter.selectedGroups

    /** all contact-groups available for the currently selected tab */
    val filterableContactGroups: State<List<IContactGroup>> = groupFilter.filterableGroups

    @FlowPreview
    private val searchQueryDebouncer by lazy {
        Debouncer.Companion.debounce<String>(
            scope = viewModelScope,
            debounceMs = 300,
        ) { query ->
            currentFilter = query.ifEmpty { null }
            reloadContacts()
        }
    }

    private val _selectedTab = mutableStateOf(ContactListTab.default)
    val selectedTab: State<ContactListTab> = _selectedTab

    /** the list of the selected tab */
    val contacts: ResourceStateFlow<List<IContactBase>>
        get() = contactsOf(selectedTab.value)

    fun contactsOf(tab: ContactListTab): ResourceStateFlow<List<IContactBase>> = contactsPerTab.getValue(tab)

    /** implemented as a resource to show a loading-indicator during deletion */
    private val _deleteResult = mutableResourceStateFlow<BulkContactDeleteResult>()
    val deleteResult: ResourceFlow<BulkContactDeleteResult> = _deleteResult

    /** implemented as a resource to show a loading-indicator during type-change */
    private val _typeChangeResult = mutableResourceStateFlow<ContactIdBatchChangeResult>()
    val typeChangeResult: ResourceFlow<ContactIdBatchChangeResult> = _typeChangeResult

    /** implemented as a resource to show a loading-indicator during export */
    private val _exportResult = mutableResourceStateFlow<BulkContactExportResult>()
    val exportResult: ResourceFlow<BulkContactExportResult> = _exportResult

    /** to remember the scrolling-position of each tab after returning from an opened contact */
    private val scrollingStates: Map<ContactListTab, LazyListState> =
        ContactListTab.entries.associateWith { LazyListState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0) }

    fun scrollingStateOf(tab: ContactListTab): LazyListState = scrollingStates.getValue(tab)

    val hasContactWritePermission: Boolean
        get() = permissionService.hasContactWritePermission()

    fun selectTab(tab: ContactListTab) {
        _selectedTab.value = tab
        loadedTabs = loadedTabs + tab
        // the available groups depend on the tab
        groupFilter.resetFilterableGroups()
        if (groupFilter.clear()) {
            reloadContacts()
        } else if (contactsOf(tab).value is InactiveResource) {
            reloadTab(tab)
        }
    }

    /** defines which tabs keep their list loaded; tabs which need a permission are only loaded with it */
    fun keepTabsLoaded(tabs: Collection<ContactListTab>) {
        val readable = tabs.filter { !it.requiresPermission || permissionService.hasContactReadPermission() }
        loadedTabs = (readable + selectedTab.value).toSet()
    }

    /** true while the refresh-button keeps spinning */
    private val _isRefreshing = mutableStateOf(false)
    val isRefreshing: State<Boolean> = _isRefreshing

    val syncStatus: Flow<SyncStatus> by lazy { syncService.observeStatus() }
    fun currentSyncStatus(): SyncStatus = syncService.currentStatus()

    /** reload by the refresh-button, then synchronize: the lists stay on screen until the new ones have arrived */
    fun refreshContacts(onSyncFailed: () -> Unit = {}) {
        if (!_isRefreshing.value) {
            _isRefreshing.value = true
            syncScheduler.requestAccountContactsSync()
            reloadAfterAccountSync()
            val loaded = loadedTabs.map { reloadTab(it, keepList = true) }
            viewModelScope.launch {
                delay(MINIMUM_REFRESH_MILLIS) // sem isso o giro nem chega a aparecer
                loaded.awaitAll()
                when (syncService.synchronize()) {
                    SyncResult.SUCCESS -> loadedTabs.map { reloadTab(it, keepList = true) }.awaitAll()
                    SyncResult.NO_ACCESS, SyncResult.FAILED -> onSyncFailed()
                    SyncResult.DISABLED -> Unit
                }
                _isRefreshing.value = false
            }
        }
    }

    /** the Android sync runs on its own and does not report its end: reload once more after a while */
    private fun reloadAfterAccountSync() {
        viewModelScope.launch {
            delay(ACCOUNT_SYNC_RELOAD_MILLIS)
            reloadContacts()
        }
    }

    /** the lists on screen stay until the new ones arrive: swapping them for the loading-indicator made the screen jump */
    fun reloadContacts(resetSearch: Boolean = false) {
        if (resetSearch) {
            resetSearch()
        }
        loadedTabs.forEach { reloadTab(it, keepList = true) }
    }

    /** @return completes when the new list has arrived (or the loading was cancelled) */
    private fun reloadTab(tab: ContactListTab, keepList: Boolean = false): Deferred<Unit> {
        val arrived = CompletableDeferred<Unit>()
        val keepCurrentList = keepList && contactsOf(tab).value is ReadyResource
        contactLoadingJobs[tab]?.cancel()?.also {
            logger.debug("Cancelling loading-job of $tab to reload")
        }
        val job = viewModelScope.launch {
            val contactsFlow = currentFilter?.let { searchContacts(tab, it) } ?: loadContacts(tab)
            val groupFilteredContactsFlow = groupFilter.apply(contactsFlow)
            val sortedContactsFlow = groupFilteredContactsFlow.mapReady { contacts ->
                contacts.sortedBy { it.displayName }
            }
            val shownContactsFlow = sortedContactsFlow
                .filterNot { keepCurrentList && it is LoadingResource }
                .onEach { if (it !is LoadingResource) arrived.complete(Unit) }
            contactsPerTab.getValue(tab).emitAll(shownContactsFlow)
        }
        job.invokeOnCompletion { arrived.complete(Unit) }
        contactLoadingJobs[tab] = job
        return arrived
    }

    fun loadFilterableContactGroups() {
        viewModelScope.launch { groupFilter.loadFilterableGroups() }
    }

    fun toggleContactGroupFilter(groupName: String) {
        groupFilter.toggle(groupName)
        reloadContacts()
    }

    fun clearContactGroupFilter() {
        if (groupFilter.clear()) reloadContacts()
    }

    fun consumeScrollToTop(): Boolean = groupFilter.consumeScrollToTop()

    /** beware: do not cache the result (when returning from detail-screen we want to reload) */
    private suspend fun loadContacts(tab: ContactListTab): ResourceFlow<List<IContactBase>> {
        logger.debug("Loading contacts of $tab")
        return when (tab) {
            ContactListTab.SECRET_CONTACTS -> loadService.loadSecretContacts()
            ContactListTab.PUBLIC_CONTACTS -> loadService.loadAndroidContacts()
            ContactListTab.ALL_CONTACTS -> loadService.loadAllContacts()
        }
    }

    /** beware: do not cache the result (when returning from detail-screen we want to reload) */
    private suspend fun searchContacts(tab: ContactListTab, query: String): ResourceFlow<List<IContactBase>> {
        logger.debug("Searching contacts of $tab with query '$query'")
        return when (tab) {
            ContactListTab.SECRET_CONTACTS -> loadService.searchSecretContacts(query)
            ContactListTab.PUBLIC_CONTACTS -> loadService.searchAndroidContacts(query)
            ContactListTab.ALL_CONTACTS -> loadService.searchAllContacts(query)
        }
    }

    private fun resetSearch() {
        showSearch = false
        searchText = ""
        currentFilter = null
    }

    fun showSearch() {
        showSearch = true
    }

    fun setBulkMode(enabled: Boolean) {
        bulkModeEnabled = enabled
        if (!enabled) {
            bulkModeSelectedContacts = emptySet()
        }
    }

    @FlowPreview
    fun changeSearchQuery(query: String) {
        searchText = query
        val preparedQuery = searchService.prepareQuery(query)
        if (preparedQuery.isEmpty() || searchService.isLongEnough(preparedQuery)) {
            searchQueryDebouncer.newValue(preparedQuery)
        }
    }

    private fun updateScreenState() {
        val newState: ContactListScreenState = when {
            bulkModeEnabled -> ContactListScreenState.BulkMode(selectedContacts = bulkModeSelectedContacts)
            showSearch -> ContactListScreenState.Search(searchText = searchText)
            else -> ContactListScreenState.Normal
        }
        _screenState.value = newState
    }

    fun toggleContactSelected(contact: IContactBase) {
        if (!bulkModeEnabled) {
            logger.warning("Tried to toggle contact-selection but bulk-mode is disabled.")
            return
        }

        val contactId = contact.id
        val selectedContacts = bulkModeSelectedContacts
        bulkModeSelectedContacts = if (selectedContacts.any { it.id == contactId }) {
            logger.debug("unselecting contact $contactId")
            selectedContacts.minus(contact)
        } else {
            logger.debug("selecting contact $contactId")
            selectedContacts.plus(contact)
        }
        if (bulkModeSelectedContacts.isEmpty()) {
            setBulkMode(enabled = false)
        }
    }

    fun selectAllContacts() {
        contacts.value.valueOrNull?.let { allContacts ->
            bulkModeSelectedContacts = allContacts.toSet()
        }
    }

    fun deselectAllContacts() {
        setBulkMode(enabled = false)
    }

    fun deleteContacts(contactIds: Set<ContactId>) {
        viewModelScope.launch {
            val bulkOperationResult = _deleteResult.withLoadingState {
                BulkOperationResult(saveService.deleteContacts(contactIds), contactIds.size)
            }

            if (bulkOperationResult == null || !bulkOperationResult.result.completelyFailed) {
                launch { reloadContacts() }
                setBulkMode(enabled = false) // bulk-action is over
            }
        }
    }

    fun changeContactType(contacts: Collection<IContactBaseWithAccountInformation>, newType: ContactType) {
        viewModelScope.launch {
            val result = _typeChangeResult.withLoadingState {
                typeChangeService.changeContactType(contacts, newType)
            }

            if (result == null || !result.completelyFailed) {
                launch { reloadContacts() }
                setBulkMode(enabled = false) // bulk-action is over
            }
        }
    }

    fun exportContacts(targetFile: Uri, vCardVersion: VCardVersion, baseContacts: Collection<IContactBase>) {
        logger.debug("Exporting ${baseContacts.size} to vcf file.")

        viewModelScope.launch {
            val contactIds = baseContacts.map { it.id }
            val contacts = loadService.resolveContacts(contactIds)
            _exportResult.withLoadingState {
                val result = exportService.exportContacts(targetFile, vCardVersion, contacts)
                logger.debug("Exported vcf file: result of type ${result.javaClass.simpleName}")
                BulkOperationResult(result, baseContacts.size)
            }
            setBulkMode(enabled = false) // bulk-action is over
        }
    }

    fun resetDeletionResult() {
        viewModelScope.launch {
            _deleteResult.emitInactive()
        }
    }

    fun resetTypeChangeResult() {
        viewModelScope.launch {
            _typeChangeResult.emitInactive()
        }
    }

    fun resetExportResult() {
        viewModelScope.launch {
            _exportResult.emitInactive()
        }
    }
}
