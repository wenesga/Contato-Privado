/*
 * Private Contacts
 * Copyright (c) 2023.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.importexport.import

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import ch.abwesend.privatecontacts.view.components.dialogs.BottomCardDialog
import ch.abwesend.privatecontacts.view.components.dialogs.DialogButton
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsAction
import android.net.Uri

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contact.ContactAccount
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.components.dialogs.PasswordInputDialog
import ch.abwesend.privatecontacts.view.filepicker.OpenFileFilePickerLauncher.Companion.rememberOpenFileLauncher
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.screens.importexport.shared.ActionWithContactPermission.Companion.rememberActionWithContactPermission
import ch.abwesend.privatecontacts.view.screens.importexport.shared.ImportExportConstants.ALL_BACKUP_MIME_TYPES
import ch.abwesend.privatecontacts.view.screens.importexport.shared.ImportExportConstants.CRYPT_FILE_EXTENSION
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
object ImportCategoryComponent {
    /** linha "Importar contatos": o diálogo junta as opções e o seletor de arquivo fica fora dele */
    @Composable
    fun ImportEntry(viewModel: ContactImportViewModel, permissionProvider: IPermissionProvider) {
        val targetType = viewModel.targetType.value
        val defaultAccount = ContactAccount.currentDefaultForContactType(targetType)
        val selectedAccount = viewModel.targetAccount.value ?: defaultAccount
        var replaceExisting: Boolean by remember { mutableStateOf(true) }
        var showOptions: Boolean by remember { mutableStateOf(false) }

        val importAction = rememberActionWithContactPermission(permissionProvider)
        var showFilePickerErrorDialog: Boolean by remember { mutableStateOf(false) }
        var showPasswordDialog: Boolean by remember { mutableStateOf(false) }
        var pendingFileUri: Uri? by remember { mutableStateOf(null) }

        val launcher = rememberOpenFileLauncher(mimeTypes = ALL_BACKUP_MIME_TYPES) { sourceFile ->
            if (sourceFile != null && sourceFile.path?.endsWith(CRYPT_FILE_EXTENSION) == true) {
                pendingFileUri = sourceFile
                showPasswordDialog = true
            } else {
                viewModel.importContacts(sourceFile, targetType, selectedAccount, replaceExisting)
            }
        }

        SettingsAction(label = stringResource(R.string.import_contacts)) { showOptions = true }

        if (showOptions) {
            BottomCardDialog(
                title = stringResource(R.string.import_contacts),
                onDismiss = { showOptions = false },
                dismissButton = DialogButton(label = stringResource(R.string.cancel)) { showOptions = false },
                confirmButton = DialogButton(label = stringResource(R.string.import_title)) {
                    showOptions = false
                    importAction.executeAction(targetType.androidPermissionRequired) {
                        showFilePickerErrorDialog = !launcher.launch()
                    }
                },
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    ImportComponents.TargetTypeFields(
                        targetType = targetType,
                        selectedAccount = selectedAccount,
                        onTargetTypeChanged = { viewModel.selectTargetType(it) },
                        onTargetAccountChanged = { viewModel.selectTargetAccount(it) },
                    )
                    if (targetType == ContactType.SECRET) {
                        ImportComponents.ReplaceExistingContactsCheckBox(replaceExisting) {
                            replaceExisting = !replaceExisting
                        }
                    }
                }
            }
        }

        if (showPasswordDialog) {
            PasswordInputDialog(
                title = R.string.backup_encryption_password_dialog_title,
                label = R.string.backup_encryption_password_label,
                onConfirm = { password ->
                    viewModel.importContacts(
                        sourceFile = pendingFileUri,
                        targetType = targetType,
                        targetAccount = selectedAccount,
                        replaceExisting = replaceExisting,
                        decryptionPassword = password
                    )
                    showPasswordDialog = false
                    pendingFileUri = null
                },
                onCancel = {
                    showPasswordDialog = false
                    pendingFileUri = null
                },
            )
        }

        importAction.VisibleComponent()

        if (showFilePickerErrorDialog) {
            OkDialog(title = R.string.unexpected_error, text = R.string.file_picker_error) {
                showFilePickerErrorDialog = false
            }
        }

        ImportComponents.ProgressAndResultHandler(
            importResult = viewModel.importResult,
            onResetResult = { viewModel.resetImportResult() }
        )
    }
}
