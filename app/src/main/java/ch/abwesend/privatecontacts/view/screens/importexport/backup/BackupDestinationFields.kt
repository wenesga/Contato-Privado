/*
 * Onde e como o backup é guardado: senha, pasta e Google Drive.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.coroutine.IDispatchers
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveSetupState
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.domain.util.getAnywhere
import ch.abwesend.privatecontacts.view.components.dialogs.ErrorDialog
import ch.abwesend.privatecontacts.view.components.dialogs.PasswordInputDialog
import ch.abwesend.privatecontacts.view.components.dialogs.SimpleProgressDialog
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsLabel
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsPadding
import ch.abwesend.privatecontacts.view.screens.settings.SettingsViewModel
import ch.abwesend.privatecontacts.view.util.normalContentColor
import kotlin.contracts.ExperimentalContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@ExperimentalContracts
@Composable
internal fun BackupEncryptionField(
    settingsRepository: SettingsRepository,
    encryptionEnabled: Boolean,
    viewModel: SettingsViewModel,
) {
    var showPasswordDialog by remember { mutableStateOf(false) }

    SettingsCheckbox(
        label = R.string.backup_encryption_enabled_label,
        description = R.string.backup_encryption_info_dialog_message,
        value = encryptionEnabled,
        onValueChanged = { newValue ->
            if (newValue) {
                showPasswordDialog = true
            } else {
                viewModel.disableBackupEncryption()
            }
        },
    )

    if (showPasswordDialog) {
        PasswordInputDialog(
            title = R.string.backup_encryption_password_dialog_title,
            label = R.string.backup_encryption_password_label,
            confirmationRequired = true,
            onConfirm = { password ->
                showPasswordDialog = false
                viewModel.encryptAndSaveBackupPassword(password)
            },
            onCancel = {
                showPasswordDialog = false
                settingsRepository.backupEncryptionEnabled = false
            },
        )
    }
}

@ExperimentalContracts
@Composable
internal fun BackupFolderField(settingsRepository: SettingsRepository, currentFolder: String) {
    val context = LocalContext.current

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            settingsRepository.backupFolder = it.toString()
        }
    }

    val currentFolderUri = remember(currentFolder) {
        currentFolder.takeUnless { it.isEmpty() }?.toUri()
    }
    // o nome vem do app que guarda a pasta (pode ser o Drive), então é lido fora da tela
    val readableName by produceState<String?>(initialValue = null, currentFolderUri) {
        val dispatchers: IDispatchers = getAnywhere()
        value = currentFolderUri?.let { uri -> withContext(dispatchers.io) { BackupFolderName.describe(context, uri) } }
    }
    val folderDisplayName = when {
        currentFolderUri == null -> stringResource(id = R.string.backup_folder_not_selected)
        else -> readableName ?: stringResource(id = R.string.backup_folder_selected)
    }

    val textColor = if (currentFolder.isNotBlank()) normalContentColor() else MaterialTheme.colorScheme.error

    // a linha inteira abre a escolha da pasta, como nos outros apps
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { folderPickerLauncher.launch(currentFolderUri) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SettingsLabel(
                labelRes = R.string.backup_folder_label,
                textColor = textColor,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folderDisplayName,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Icon(
            imageVector = Icons.Default.FolderOpen,
            contentDescription = stringResource(id = R.string.backup_folder_select),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@ExperimentalContracts
@Composable
internal fun GoogleDriveBackupSubSection(
    currentSettings: ISettingsState,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    SettingsCheckbox(
        label = R.string.drive_backup_title,
        description = R.string.drive_backup_description,
        value = currentSettings.googleDriveBackupEnabled,
        onValueChanged = { newValue ->
            if (newValue) {
                viewModel.requestGoogleDriveAuthorization()
            } else {
                viewModel.disableGoogleDriveBackup()
            }
        },
    )

    DriveSetupProgressAndResultHandler(viewModel = viewModel)

    if (currentSettings.googleDriveBackupEnabled) SettingsPadding {
        Spacer(modifier = Modifier.height(10.dp))
        SettingsLabel(labelRes = R.string.drive_backup_account_label)
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = currentSettings.googleDriveAccountEmail.ifEmpty { "—" },
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingsLabel(labelRes = R.string.drive_backup_folder_label)
        Text(
            text = currentSettings.googleDriveFolderName.ifEmpty { "—" },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable(enabled = currentSettings.googleDriveFolderId.isNotEmpty()) {
                openGoogleDriveFolder(
                    context = context,
                    folderId = currentSettings.googleDriveFolderId,
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))
        SettingsLabel(labelRes = R.string.backup_last_run_label)
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = AutomaticBackupComponent.formatLastBackupRun(
                date = currentSettings.lastBackupDate,
                neverRunText = stringResource(R.string.backup_last_run_never),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

internal fun openGoogleDriveFolder(context: Context, folderId: String) {
    val folderUri = "https://drive.google.com/drive/folders/$folderId".toUri()
    try {
        val intent = Intent(Intent.ACTION_VIEW, folderUri).apply {
            setPackage(GOOGLE_DRIVE_PACKAGE)
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.drive_backup_folder_open_failed, Toast.LENGTH_LONG).show()
    }
}

@ExperimentalContracts
@Composable
internal fun DriveSetupProgressAndResultHandler(viewModel: SettingsViewModel) {
    val setupState by viewModel.driveSetupState.collectAsStateWithLifecycle()

    val authorizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        viewModel.handleGoogleDriveConsentResponse(result.data)
    }

    when (val state = setupState) {
        is GoogleDriveSetupState.Loading -> {
            SimpleProgressDialog(
                title = R.string.drive_backup_setup_in_progress,
                allowRunningInBackground = false,
            )
        }
        is GoogleDriveSetupState.Error -> {
            ErrorDialog(
                errorMessage = stringResource(id = state.error.errorMessageRes),
                title = R.string.drive_backup_setup_failed_title,
                onClose = { viewModel.resetDriveSetupState() },
            )
        }
        is GoogleDriveSetupState.ConsentRequired -> {
            LaunchedEffect(state) {
                val request = IntentSenderRequest.Builder(state.intent).build()
                authorizationLauncher.launch(request)
            }
        }
        is GoogleDriveSetupState.Inactive -> { /* nothing to do */ }
    }
}

private const val GOOGLE_DRIVE_PACKAGE = "com.google.android.apps.docs"
