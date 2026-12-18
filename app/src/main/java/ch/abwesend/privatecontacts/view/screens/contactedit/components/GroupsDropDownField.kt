/*
 * Caixa de seleção dos grupos de um contato: marca vários de uma vez, sem fechar, e cria grupo novo.
 */

package ch.abwesend.privatecontacts.view.screens.contactedit.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.flow.AsyncResource
import ch.abwesend.privatecontacts.domain.lib.flow.ReadyResource
import ch.abwesend.privatecontacts.domain.model.contactgroup.ContactGroup
import ch.abwesend.privatecontacts.domain.model.contactgroup.IContactGroup
import ch.abwesend.privatecontacts.view.components.AddIcon
import ch.abwesend.privatecontacts.view.components.inputs.appFilledFieldBorderColor
import ch.abwesend.privatecontacts.view.components.inputs.appFilledTextFieldColors
import ch.abwesend.privatecontacts.view.components.inputs.appTextFieldShape
import ch.abwesend.privatecontacts.view.screens.contactgroup.ContactGroupEditDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsDropDownField(
    allContactGroups: AsyncResource<List<IContactGroup>>,
    selectedGroups: List<IContactGroup>,
    onGroupSelectionChanged: (group: IContactGroup, selected: Boolean) -> Unit,
    onCreateContactGroup: (IContactGroup) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val existingGroups = (allContactGroups as? ReadyResource)?.value
    val selectedNames = selectedGroups.map { it.id.name }.toSet()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextField(
            shape = appTextFieldShape,
            colors = appFilledTextFieldColors(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .border(1.dp, appFilledFieldBorderColor(focused = expanded, isError = false), appTextFieldShape),
            label = { Text(stringResource(id = R.string.contact_groups)) },
            value = selectedGroups.joinToString { it.id.name }
                .ifEmpty { stringResource(id = R.string.no_contact_groups_set) },
            readOnly = true,
            onValueChange = {}, // read-only...
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (existingGroups == null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.contact_groups_load_error)) },
                    enabled = false,
                    onClick = {},
                )
            } else {
                existingGroups.forEach { group ->
                    val selected = group.id.name in selectedNames
                    DropdownMenuItem(
                        text = { Text(group.id.name) },
                        trailingIcon = { Checkbox(checked = selected, onCheckedChange = null) },
                        onClick = { onGroupSelectionChanged(group, !selected) },
                    )
                }
                if (existingGroups.isNotEmpty()) HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.create_contact_group)) },
                    leadingIcon = { AddIcon() },
                    onClick = {
                        expanded = false
                        showCreateDialog = true
                    },
                )
            }
        }
    }

    if (showCreateDialog && existingGroups != null) {
        ContactGroupEditDialog(
            title = R.string.new_contact_group_title,
            originalGroup = ContactGroup.new(""),
            allGroups = existingGroups,
            onSave = { contactGroup ->
                onCreateContactGroup(contactGroup)
                showCreateDialog = false
            },
            onCancel = { showCreateDialog = false },
        )
    }
}
