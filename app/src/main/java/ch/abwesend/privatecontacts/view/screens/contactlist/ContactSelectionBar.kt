/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.domain.model.contact.withAccountInformation
import ch.abwesend.privatecontacts.view.components.contactmenu.ChangeContactTypeConfirmationDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.DeleteContactConfirmationDialog
import ch.abwesend.privatecontacts.view.components.contactmenu.ExportContactConfirmationDialog
import ch.abwesend.privatecontacts.view.model.ContactTypeChangeMenuConfig
import kotlinx.coroutines.FlowPreview

/** The actions for the selected contacts, shown at the bottom of the screen */
@FlowPreview
@Composable
fun ContactSelectionBar(
    viewModel: ContactListViewModel,
    selectedContacts: Set<IContactBase>,
) {
    val hasWritePermission = remember { viewModel.hasContactWritePermission }
    val hasSelection = selectedContacts.isNotEmpty()
    var exportDialogVisible by remember { mutableStateOf(false) }
    var deleteDialogVisible by remember { mutableStateOf(false) }
    var targetType: ContactType? by remember { mutableStateOf(null) }

    Surface(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            BarAction(
                label = R.string.export_title,
                icon = Icons.Default.FileUpload,
                enabled = hasSelection,
            ) { exportDialogVisible = true }

            ContactType.entries.forEach { type ->
                BarAction(
                    label = type.label,
                    icon = type.icon,
                    enabled = selectedContacts.any { it.type != type } &&
                        (hasWritePermission || !type.androidPermissionRequired),
                ) { targetType = type }
            }

            BarAction(
                label = R.string.delete,
                icon = Icons.Default.Delete,
                enabled = hasSelection,
            ) { deleteDialogVisible = true }
        }
    }

    ExportContactConfirmationDialog(
        contacts = selectedContacts,
        visible = exportDialogVisible,
        onCancel = { exportDialogVisible = false },
        onExport = { targetFile, vCardVersion ->
            exportDialogVisible = false
            viewModel.exportContacts(targetFile, vCardVersion, selectedContacts)
        },
    )

    DeleteContactConfirmationDialog(
        numberOfContacts = selectedContacts.size,
        visible = deleteDialogVisible,
        hideDialog = { delete ->
            deleteDialogVisible = false
            if (delete) {
                viewModel.deleteContacts(selectedContacts.map { it.id }.toSet())
            }
        },
    )

    targetType?.let { type ->
        val contacts = remember(selectedContacts) { selectedContacts.map { it.withAccountInformation() }.toSet() }

        ChangeContactTypeConfirmationDialog(
            contacts = contacts,
            visible = true,
            config = ContactTypeChangeMenuConfig.fromTargetType(type),
            hideDialog = { change ->
                targetType = null
                if (change) {
                    viewModel.changeContactType(contacts, type)
                }
            },
        )
    }
}

@Composable
private fun RowScope.BarAction(
    @StringRes label: Int,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color)
        Text(
            text = stringResource(id = label),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
        )
    }
}
