// Filtro da lista de contatos por grupo: grupos escolhidos, grupos que aparecem no menu e o pedido de voltar ao topo.

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import ch.abwesend.privatecontacts.domain.lib.flow.ResourceFlow
import ch.abwesend.privatecontacts.domain.lib.flow.mapReady
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.domain.model.contact.IContactIdInternal
import ch.abwesend.privatecontacts.domain.model.contactgroup.IContactGroup
import ch.abwesend.privatecontacts.domain.service.ContactGroupService
import ch.abwesend.privatecontacts.domain.util.injectAnywhere

class ContactGroupFilterState {
    private val contactGroupService: ContactGroupService by injectAnywhere()

    private val _selectedGroups = mutableStateOf<Set<String>>(emptySet())
    val selectedGroups: State<Set<String>> = _selectedGroups

    private val _filterableGroups = mutableStateOf<List<IContactGroup>>(emptyList())
    val filterableGroups: State<List<IContactGroup>> = _filterableGroups

    private var scrollToTopPending = false

    fun toggle(groupName: String) {
        val currentGroups = _selectedGroups.value
        _selectedGroups.value =
            if (currentGroups.contains(groupName)) currentGroups.minus(groupName)
            else currentGroups.plus(groupName)
        scrollToTopPending = true
    }

    /** @return true se havia filtro (a lista precisa recarregar) */
    fun clear(): Boolean {
        val hadFilter = _selectedGroups.value.isNotEmpty()
        if (hadFilter) {
            _selectedGroups.value = emptySet()
            scrollToTopPending = true
        }
        return hadFilter
    }

    /** os grupos do menu dependem da aba */
    fun resetFilterableGroups() {
        _filterableGroups.value = emptyList()
    }

    suspend fun loadFilterableGroups() {
        val contactGroups = contactGroupService.loadAllContactGroups(ContactType.SECRET, ignoreEmptyGroups = true)
        _filterableGroups.value = contactGroups.sortedBy { it.id.name }
    }

    /**
     * Sem isso, a lista filtrada de novo tenta manter o mesmo contato no lugar e esconde a letra do topo.
     * @return true uma vez depois de o filtro mudar: a lista deve voltar ao topo
     */
    fun consumeScrollToTop(): Boolean = scrollToTopPending.also { scrollToTopPending = false }

    /**
     * Beware: currently only filters secret contacts
     * (group-filtering is not supported for android contacts)
     */
    suspend fun apply(contactsFlow: ResourceFlow<List<IContactBase>>): ResourceFlow<List<IContactBase>> {
        val groupFilter = removeUnknownGroups()
        return if (groupFilter.isEmpty()) contactsFlow else {
            logger.debug("Filtering contacts by ${groupFilter.size} contact-groups")
            val contactIds = contactGroupService.getContactIdsInGroups(groupFilter).map { it.uuid }.toSet()
            contactsFlow.mapReady { contacts ->
                contacts.filter { contact -> (contact.id as? IContactIdInternal)?.uuid in contactIds }
            }
        }
    }

    /** the groups might have been renamed or deleted since the filter was set */
    private suspend fun removeUnknownGroups(): Set<String> {
        val groupFilter = _selectedGroups.value
        val validGroupFilter = if (groupFilter.isEmpty()) groupFilter else {
            val existingGroupNames = contactGroupService.loadAllContactGroups(ContactType.SECRET)
                .map { it.id.name }
                .toSet()
            groupFilter.intersect(existingGroupNames)
        }

        if (validGroupFilter != groupFilter) {
            logger.info("Removing ${groupFilter.size - validGroupFilter.size} unknown contact-groups from the filter")
            _selectedGroups.value = validGroupFilter
        }
        return validGroupFilter
    }
}
