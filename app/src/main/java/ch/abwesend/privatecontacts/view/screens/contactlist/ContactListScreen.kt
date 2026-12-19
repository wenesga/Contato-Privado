/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.flow.ErrorResource
import ch.abwesend.privatecontacts.domain.lib.flow.InactiveResource
import ch.abwesend.privatecontacts.domain.lib.flow.LoadingResource
import ch.abwesend.privatecontacts.domain.lib.flow.ReadyResource
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.domain.model.result.batch.flattenedErrors
import ch.abwesend.privatecontacts.domain.model.result.generic.ErrorResult
import ch.abwesend.privatecontacts.domain.model.result.generic.SuccessResult
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.view.components.FullScreenError
import ch.abwesend.privatecontacts.view.components.LoadingIndicatorFullScreen
import ch.abwesend.privatecontacts.view.components.SegmentedOption
import ch.abwesend.privatecontacts.view.components.SegmentedSelector
import ch.abwesend.privatecontacts.view.components.contactmenu.ChangeContactTypeErrorDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.ChangeContactTypeLoadingDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.DeleteContactsLoadingDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.DeleteContactsResultDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.ExportContactsLoadingDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.ExportContactsResultDialog
import ch.abwesend.privatecontacts.view.components.dialogs.ResourceFlowProgressAndResultDialog
import ch.abwesend.privatecontacts.view.components.indicatorPosition
import ch.abwesend.privatecontacts.view.components.rememberTabPager
import ch.abwesend.privatecontacts.view.model.ContactListScreenState
import ch.abwesend.privatecontacts.view.model.config.ButtonConfig
import ch.abwesend.privatecontacts.view.model.screencontext.IContactListScreenContext
import ch.abwesend.privatecontacts.view.routing.Screen
import ch.abwesend.privatecontacts.view.screens.BaseScreen
import ch.abwesend.privatecontacts.view.screens.contactlist.ContactListTab.ALL_CONTACTS
import ch.abwesend.privatecontacts.view.screens.contactlist.ContactListTab.PUBLIC_CONTACTS
import ch.abwesend.privatecontacts.view.screens.contactlist.ContactListTab.SECRET_CONTACTS
import com.wenes.tema.relevoBotao
import kotlinx.coroutines.FlowPreview
import kotlin.contracts.ExperimentalContracts

@ExperimentalFoundationApi
@FlowPreview
@ExperimentalContracts
object ContactListScreen {
    @Composable
    fun Screen(screenContext: IContactListScreenContext) {
        val viewModel = screenContext.contactListViewModel
        val settings = screenContext.settings
        val permissionProvider = screenContext.permissionProvider

        LaunchedEffect(Unit) { initializeScreen(viewModel, settings) }

        val selectTab = rememberContactListTabSelector(viewModel, permissionProvider)
        val visibleTabs = visibleContactListTabs(settings)
        val selectedPosition = visibleTabs.indexOf(viewModel.selectedTab.value)
        val pager = rememberTabPager(selectedPosition, visibleTabs.size) { page ->
            visibleTabs.getOrNull(page)?.let(selectTab)
        }

        BaseScreen(
            screenContext = screenContext,
            selectedScreen = Screen.ContactList,
            bottomBarHandlesInsets = true, // the list runs down to the edge of the screen
            topBar = {
                ContactListTopBar(viewModel = viewModel) {
                    screenContext.navigateToSelfInitializingScreen(Screen.Settings)
                }
            },
            floatingActionButton = {
                if (viewModel.screenState.value !is ContactListScreenState.BulkMode) {
                    AddContactButton(screenContext)
                }
            }
        ) { padding ->
            val bulkMode = viewModel.screenState.value as? ContactListScreenState.BulkMode

            Box(modifier = Modifier.padding(padding)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // na seleção as abas ficam no lugar, apagadas: se sumissem, a lista subiria debaixo do dedo
                    if (visibleTabs.size > 1) {
                        TabBox(viewModel, visibleTabs, enabled = bulkMode == null, selectTab) { pager.indicatorPosition() }
                    }
                    HorizontalPager(
                        state = pager,
                        userScrollEnabled = bulkMode == null && visibleTabs.size > 1,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier
                            .weight(1.0f) // let the tabs and the actions get their space first
                            .fillMaxWidth(),
                    ) { page ->
                        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
                            ContactListContent(screenContext, visibleTabs.getOrNull(page) ?: ContactListTab.default)
                        }
                    }
                }
                if (bulkMode != null) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        ContactSelectionBar(viewModel, bulkMode.selectedContacts)
                    }
                }
            }
        }
    }

    private fun initializeScreen(viewModel: ContactListViewModel, settings: ISettingsState) {
        val selectedTab = viewModel.selectedTab.value
        val visibleTabs = visibleContactListTabs(settings)
        viewModel.keepTabsLoaded(visibleTabs)

        if (!selectedTab.isVisible(settings)) { // typically after a settings-change
            viewModel.selectTab(ContactListTab.default)
            return
        }

        when (selectedTab) {
            SECRET_CONTACTS -> { /* nothing to do */ }
            ALL_CONTACTS, PUBLIC_CONTACTS -> if (!settings.showAndroidContacts) {
                viewModel.selectTab(ContactListTab.default)
                return
            }
        }

        viewModel.reloadContacts()
    }

    @Composable
    private fun TabBox(
        viewModel: ContactListViewModel,
        visibleTabs: List<ContactListTab>,
        enabled: Boolean,
        onSelectTab: (ContactListTab) -> Unit,
        position: () -> Float,
    ) {
        val options = visibleTabs.map {
            SegmentedOption(value = it, label = stringResource(id = it.label), icon = ImageVector.vectorResource(it.icon))
        }

        SegmentedSelector(
            options = options,
            selected = viewModel.selectedTab.value,
            onSelected = { if (enabled) onSelectTab(it) },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .alpha(if (enabled) 1f else 0.38f),
            position = position,
        )
    }

    @Composable
    private fun AddContactButton(screenContext: IContactListScreenContext) {
        FloatingActionButton(
            onClick = { createContact(screenContext) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(8.dp),
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .navigationBarsPadding()
                .relevoBotao(RoundedCornerShape(8.dp)),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(id = R.string.create_contact),
            )
        }
    }

    @Composable
    private fun ContactListContent(screenContext: IContactListScreenContext, tab: ContactListTab) {
        val viewModel = screenContext.contactListViewModel
        val contactsResource = viewModel.contactsOf(tab).collectAsStateWithLifecycle(initialValue = InactiveResource()).value

        val screenState = viewModel.screenState.value
        val bulkMode = screenState is ContactListScreenState.BulkMode
        val selectedContacts = (screenState as? ContactListScreenState.BulkMode)
            ?.selectedContacts.orEmpty().map { it.id }.toSet()

        val showTypeIcons = tab.showContactTypeIcons &&
            screenContext.settings.showContactTypeInList

        val showContactList: @Composable (contacts: List<IContactBase>) -> Unit = { contacts ->
            ContactList(
                contacts = contacts,
                selectedContacts = selectedContacts,
                scrollingState = viewModel.scrollingStateOf(tab),
                showTypeIcons = showTypeIcons,
                onContactClicked = { contact -> selectContact(screenContext, contact, bulkMode) },
                onContactLongClicked = { contact -> longClickContact(screenContext, contact) },
                consumeScrollToTop = viewModel::consumeScrollToTop,
            )
        }

        when (contactsResource) {
            is ErrorResource -> LoadingError(viewModel)
            is LoadingResource -> ContactLoadingIndicator()
            is InactiveResource -> showContactList(emptyList())
            is ReadyResource -> showContactList(contactsResource.value)
        }

        val progressForMultiple = selectedContacts.size > 1
        TypeChangeResultHandler(viewModel, progressForMultiple)
        DeletionResultHandler(viewModel, progressForMultiple)
        ExportResultHandler(viewModel, progressForMultiple)
    }

    @Composable
    private fun DeletionResultHandler(viewModel: ContactListViewModel, progressForMultiple: Boolean) {
        ResourceFlowProgressAndResultDialog(
            flow = viewModel.deleteResult,
            onCloseDialog = { viewModel.resetDeletionResult() },
            ProgressDialog = { DeleteContactsLoadingDialog(deleteMultiple = progressForMultiple) },
            ResultDialog = { bulkOperationResult, onClose ->
                val numberOfFailed = bulkOperationResult.result.failedChanges.size
                val totalNumber = bulkOperationResult.numberOfSelectedContacts
                DeleteContactsResultDialog(
                    numberOfErrors = numberOfFailed,
                    numberOfAttemptedChanges = totalNumber,
                    onClose = onClose,
                )
            }
        )
    }

    @Composable
    private fun TypeChangeResultHandler(viewModel: ContactListViewModel, progressForMultiple: Boolean) {
        ResourceFlowProgressAndResultDialog(
            flow = viewModel.typeChangeResult,
            onCloseDialog = { viewModel.resetTypeChangeResult() },
            ProgressDialog = { ChangeContactTypeLoadingDialog(changeMultiple = progressForMultiple) },
            ResultDialog = { result, onClose ->
                val flattenedErrors = result.flattenedErrors()
                ChangeContactTypeErrorDialog(
                    validationErrors = flattenedErrors.validationErrors,
                    errors = flattenedErrors.errors,
                    numberOfAttemptedChanges = result.numberOfAttemptedChanges,
                    numberOfSuccessfulChanges = result.successfulChanges.size,
                    onClose = onClose,
                )
            }
        )
    }

    @Composable
    private fun ExportResultHandler(viewModel: ContactListViewModel, progressForMultiple: Boolean) {
        ResourceFlowProgressAndResultDialog(
            flow = viewModel.exportResult,
            onCloseDialog = { viewModel.resetExportResult() },
            ProgressDialog = { ExportContactsLoadingDialog(exportMultiple = progressForMultiple) },
            ResultDialog = { bulkOperationResult, onClose ->
                val numberOfFailed = when (val result = bulkOperationResult.result) {
                    is ErrorResult -> bulkOperationResult.numberOfSelectedContacts
                    is SuccessResult -> result.value.failedContacts.size
                }
                val totalNumber = bulkOperationResult.numberOfSelectedContacts
                ExportContactsResultDialog(
                    numberOfErrors = numberOfFailed,
                    numberOfAttemptedChanges = totalNumber,
                    onClose = onClose,
                )
            }
        )
    }

    @Composable
    private fun ContactLoadingIndicator() = LoadingIndicatorFullScreen()

    @Composable
    private fun LoadingError(viewModel: ContactListViewModel) {
        FullScreenError(
            errorMessage = R.string.data_loading_error,
            buttonConfig = ButtonConfig(
                label = R.string.reload_data,
                icon = Icons.Default.Sync
            ) { viewModel.reloadContacts() },
        )
    }

    private fun selectContact(screenContext: IContactListScreenContext, contact: IContactBase, bulkMode: Boolean) {
        if (bulkMode) {
            screenContext.contactListViewModel.toggleContactSelected(contact)
        } else {
            screenContext.navigateToContactDetailScreen(contact)
        }
    }

    private fun longClickContact(screenContext: IContactListScreenContext, contact: IContactBase) {
        screenContext.contactListViewModel.setBulkMode(enabled = true)
        selectContact(screenContext, contact, bulkMode = true)
    }

    private fun createContact(screenContext: IContactListScreenContext) {
        screenContext.navigateToContactCreateScreen()
    }
}
