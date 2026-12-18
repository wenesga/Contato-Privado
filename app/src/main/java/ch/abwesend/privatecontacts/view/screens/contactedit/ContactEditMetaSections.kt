/*
 * Seções do editor sobre o contato em si: visibilidade, bloqueio, conta, grupos e notas.
 */

package ch.abwesend.privatecontacts.view.screens.contactedit

import ch.abwesend.privatecontacts.view.screens.contactedit.components.GroupsDropDownField
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.SpeakerNotes
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Visibility
import ch.abwesend.privatecontacts.view.components.inputs.AppTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.Sentences
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.flow.AsyncResource
import ch.abwesend.privatecontacts.domain.model.ModelStatus
import ch.abwesend.privatecontacts.domain.model.contact.ContactAccount
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contact.IContactEditable
import ch.abwesend.privatecontacts.domain.model.contactgroup.IContactGroup
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.view.components.inputs.AccountSelectionDropDownField
import ch.abwesend.privatecontacts.view.components.inputs.ContactTypeField
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactEditCommonComponents.ContactCategory
import ch.abwesend.privatecontacts.view.util.accountSelectionRequired
import ch.abwesend.privatecontacts.view.util.bringIntoViewDelayed
import kotlinx.coroutines.launch
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun Visibility(contact: IContactEditable, onChanged: (IContactEditable) -> Unit) {
    ContactCategory(
        categoryTitle = R.string.visibility,
        icon = Icons.Default.Visibility,
        initiallyExpanded = contact.isNew,
    ) {
        Column {
            ContactTypeField(contact, onChanged)
            AccountSelectionField(contact, onChanged)
        }
    }
}

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun CallBlocking(
    contact: IContactEditable,
    settings: ISettingsState,
    onChanged: (IContactEditable) -> Unit
) {
    val showCallBlocking = contact.type == ContactType.SECRET &&
            (settings.allowBlockingContacts || contact.isBlocked)
    if (!showCallBlocking) return

    ContactCategory(
        categoryTitle = R.string.call_blocking,
        icon = Icons.Default.Block,
        initiallyExpanded = contact.isBlocked,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(id = R.string.block_contact))
                Text(
                    text = stringResource(id = R.string.block_contact_info_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = contact.isBlocked,
                onCheckedChange = { newValue ->
                    contact.isBlocked = newValue
                    onChanged(contact)
                },
            )
        }
    }
}

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun ContactTypeField(contact: IContactEditable, onChanged: (IContactEditable) -> Unit) {
    ContactTypeField(selectedType = contact.type) { newValue ->
        val oldValue = contact.type
        contact.type = newValue
        adaptSaveInAccount(contact, oldValue, newValue)
        onChanged(contact)
    }
}

internal fun adaptSaveInAccount(
    contact: IContactEditable,
    oldType: ContactType,
    newType: ContactType,
) {
    if (oldType != newType) {
        val newAccount = ContactAccount.currentDefaultForContactType(newType)
        contact.saveInAccount = newAccount
    }
}

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun AccountSelectionField(
    contact: IContactEditable,
    onChanged: (IContactEditable) -> Unit,
) {
    if (contact.type.accountSelectionRequired) {
        AccountSelectionDropDownField(selectedAccount = contact.saveInAccount) { newValue ->
            contact.saveInAccount = newValue
            onChanged(contact)
        }
    }
}

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun Groups(
    contact: IContactEditable,
    onChanged: (IContactEditable) -> Unit,
    allContactGroups: AsyncResource<List<IContactGroup>>,
    onCreateContactGroup: (IContactGroup) -> Unit,
) {
    ContactCategory(
        categoryTitle = R.string.contact_groups,
        icon = Icons.Default.Groups,
        initiallyExpanded = contact.contactGroups.isNotEmpty(),
    ) {
        var groupsOfContact by remember(contact) { mutableStateOf(contact.contactGroups.toList()) }
        val onGroupSelectionChanged: (IContactGroup, Boolean) -> Unit = { group, selected ->
            val otherGroups = groupsOfContact.filterNot { it.id == group.id }
            val newStatus = if (selected) ModelStatus.NEW else ModelStatus.DELETED
            groupsOfContact = (otherGroups + group.changeStatus(newStatus)).sortedBy { it.id.name }
            contact.contactGroups.clear()
            contact.contactGroups.addAll(groupsOfContact)
            onChanged(contact)
        }

        GroupsDropDownField(
            allContactGroups = allContactGroups,
            selectedGroups = groupsOfContact.filterNot { it.modelStatus == ModelStatus.DELETED },
            onGroupSelectionChanged = onGroupSelectionChanged,
            onCreateContactGroup = { newGroup ->
                onCreateContactGroup(newGroup)
                onGroupSelectionChanged(newGroup, true)
            },
        )
    }
}

@ExperimentalContracts
@ExperimentalFoundationApi
@Composable
internal fun Notes(
    contact: IContactEditable,
    onChanged: (IContactEditable) -> Unit,
) {
    val viewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    ContactCategory(
        categoryTitle = R.string.notes,
        icon = Icons.AutoMirrored.Default.SpeakerNotes,
        modifier = Modifier.bringIntoViewRequester(viewRequester),
    ) {
        AppTextField(
            label = { Text(stringResource(id = R.string.notes)) },
            value = contact.notes,
            onValueChange = { newValue ->
                contact.notes = newValue
                onChanged(contact)
            },
            singleLine = false,
            maxLines = 10,
            keyboardOptions = KeyboardOptions.Default.copy(capitalization = Sentences),
            modifier = Modifier
                .heightIn(min = 100.dp)
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused) {
                        coroutineScope.launch {
                            viewRequester.bringIntoViewDelayed()
                        }
                    }
                },
        )
    }
}
