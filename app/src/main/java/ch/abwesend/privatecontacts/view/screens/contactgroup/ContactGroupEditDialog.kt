/*
 * Private Contacts
 * Copyright (c) 2026.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactgroup

import ch.abwesend.privatecontacts.view.components.dialogs.DialogText
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contactgroup.IContactGroup
import ch.abwesend.privatecontacts.view.components.dialogs.BottomCardDialog
import ch.abwesend.privatecontacts.view.components.dialogs.DialogButton
import ch.abwesend.privatecontacts.view.components.dialogs.YesNoDialog

@Composable
fun ContactGroupEditDialog(
    @StringRes title: Int,
    originalGroup: IContactGroup,
    allGroups: Collection<IContactGroup>,
    onSave: (IContactGroup) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var contactGroup: IContactGroup by remember { mutableStateOf(originalGroup) }
    var showDeleteConfirmation: Boolean by remember { mutableStateOf(false) }

    // the edited group itself is excluded to allow changing only the casing of its name
    val otherGroups = allGroups.filterNot { it.id.name == originalGroup.id.name }

    val groupValidity = when {
        contactGroup.id.name.isBlank() -> ContactGroupValidity.EMPTY_NAME
        otherGroups.any {
            it.id.name.equals(contactGroup.id.name, ignoreCase = true)
        } -> ContactGroupValidity.DUPLICATE_NAME
        else -> ContactGroupValidity.VALID
    }

    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onCancel,
        confirmButton = DialogButton(
            label = stringResource(id = R.string.save),
            enabled = groupValidity == ContactGroupValidity.VALID,
        ) { if (contactGroup == originalGroup) onCancel() else onSave(contactGroup) },
        dismissButton = DialogButton(label = stringResource(id = R.string.cancel), onClick = onCancel),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ContactGroupEditComponent(contactGroup, groupValidity) { contactGroup = it }
            onDelete?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showDeleteConfirmation = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(text = stringResource(id = R.string.delete))
                }
            }
        }
    }

    onDelete?.takeIf { showDeleteConfirmation }?.let { delete ->
        YesNoDialog(
            title = R.string.delete_contact_group_title,
            text = { DialogText(stringResource(id = R.string.delete_contact_group_text, originalGroup.id.name)) },
            onYes = {
                showDeleteConfirmation = false
                delete()
            },
            yesButtonLabel = R.string.delete,
            noButtonLabel = R.string.cancel,
            destructive = true,
            onNo = { showDeleteConfirmation = false },
        )
    }
}
