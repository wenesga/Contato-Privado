/*
 * Backup automático: frequência, pasta, quantos guardar, criptografia, Google Drive e o botão de fazer
 * o backup agora. Fica na tela de Backup (Importar e Exportar), junto com a importação e a exportação.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.BuildConfig
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.coroutine.IDispatchers
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.appearance.SecondTabMode
import ch.abwesend.privatecontacts.domain.model.backup.BackupContactScope
import ch.abwesend.privatecontacts.domain.model.backup.BackupFrequency
import ch.abwesend.privatecontacts.domain.model.backup.NumberOfBackupsToKeep
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.importexport.VCardVersion
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveSetupState
import ch.abwesend.privatecontacts.domain.settings.AppLanguage
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.Settings
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.domain.util.FlavorConstants
import ch.abwesend.privatecontacts.domain.util.callIdentificationPossible
import ch.abwesend.privatecontacts.domain.util.getAnywhere
import ch.abwesend.privatecontacts.view.components.RefreshIcon
import ch.abwesend.privatecontacts.view.components.dialogs.ErrorDialog
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialogTexts
import ch.abwesend.privatecontacts.view.components.dialogs.PasswordInputDialog
import ch.abwesend.privatecontacts.view.components.dialogs.SimpleProgressDialog
import ch.abwesend.privatecontacts.view.components.dialogs.YesNoDialog
import ch.abwesend.privatecontacts.view.components.inputs.AccountSelectionDropDownField
import ch.abwesend.privatecontacts.view.components.inputs.VCardVersionInfoButton
import ch.abwesend.privatecontacts.view.initialization.CallPermissionHandler
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.CANCELLED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.DENIED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.ERROR
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NOT_AUTHENTICATED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NO_DEVICE_AUTHENTICATION_REGISTERED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.SUCCESS
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.model.screencontext.ISettingsScreenContext
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.routing.Screen.Settings as SettingsScreen
import ch.abwesend.privatecontacts.view.screens.BaseScreen
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategorySpacer
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsLabel
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsPadding
import ch.abwesend.privatecontacts.view.screens.settings.SettingsViewModel
import ch.abwesend.privatecontacts.view.util.authenticateWithBiometrics
import ch.abwesend.privatecontacts.view.util.canUseBiometrics
import ch.abwesend.privatecontacts.view.util.getCurrentActivity
import ch.abwesend.privatecontacts.view.util.normalContentColor
import ch.abwesend.privatecontacts.view.util.tryChangeAppLanguage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.contracts.ExperimentalContracts
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@ExperimentalContracts
object AutomaticBackupComponent {
    @Composable
    fun AutomaticBackupCategory(
        permissionProvider: IPermissionProvider,
        settingsRepository: SettingsRepository,
        currentSettings: ISettingsState,
        viewModel: SettingsViewModel,
    ) {
        val frequencyOptions = remember {
            BackupFrequency.entries.map { ResDropDownOption(labelRes = it.label, value = it) }
        }

        SettingsCategory(titleRes = R.string.settings_category_periodic_backup) {
            SettingsDropDown(
                label = R.string.backup_frequency_label,
                description = null,
                value = currentSettings.backupFrequency,
                options = frequencyOptions,
                onValueChanged = { settingsRepository.backupFrequency = it },
            )

            if (currentSettings.backupFrequency != BackupFrequency.DISABLED) {
                PeriodicBackupCategoryContent(
                    permissionProvider = permissionProvider,
                    settingsRepository = settingsRepository,
                    currentSettings = currentSettings,
                    viewModel = viewModel,
                )
            }
        }
    }

    @Composable
    private fun PeriodicBackupCategoryContent(
        permissionProvider: IPermissionProvider,
        settingsRepository: SettingsRepository,
        currentSettings: ISettingsState,
        viewModel: SettingsViewModel,
    ) {
        val contactScopeOptions = remember {
            BackupContactScope.entries.map {
                ResDropDownOption(
                    labelRes = it.label,
                    value = it
                )
            }
        }
        var requestPermissionsFor: BackupContactScope? by remember { mutableStateOf(null) }

        SettingsDropDown(
            label = R.string.backup_contact_type_label,
            description = null,
            value = currentSettings.backupContactScope,
            options = contactScopeOptions,
            onValueChanged = {
                if (!it.permissionRequired) {
                    settingsRepository.backupContactScope = it
                } else {
                    requestPermissionsFor = it
                }
            },
        )

        val targetScope = requestPermissionsFor
        if (targetScope != null) {
            permissionProvider.contactPermissionHelper.requestAndroidContactPermissions {
                logger.debug("Android contact permission result: $it")
                requestPermissionsFor = null
                if (it.usable) {
                    settingsRepository.backupContactScope = targetScope
                }
            }
        }

        BackupFolderField(settingsRepository, currentSettings.backupFolder)

        SettingsEntryDivider()

        val numberOfBackupsToKeepOptions = remember {
            NumberOfBackupsToKeep.entries.map { ResDropDownOption(labelRes = it.label, value = it) }
        }
        SettingsDropDown(
            label = R.string.backup_number_to_keep_label,
            description = null,
            value = currentSettings.numberOfBackupsToKeep,
            options = numberOfBackupsToKeepOptions,
            onValueChanged = { settingsRepository.numberOfBackupsToKeep = it },
        )

        SettingsEntryDivider()

        BackupEncryptionField(
            settingsRepository = settingsRepository,
            encryptionEnabled = currentSettings.backupEncryptionEnabled,
            viewModel = viewModel,
        )

        @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
        if (BuildConfig.FLAVOR == FlavorConstants.GOOGLE_PLAY) {
            SettingsEntryDivider()
            GoogleDriveBackupSubSection(
                currentSettings = currentSettings,
                viewModel = viewModel,
            )
        }

        SettingsEntryDivider()
        TriggerBackupButton(
            backupFolder = currentSettings.backupFolder,
            viewModel = viewModel,
        )
    }

    @Composable
    private fun TriggerBackupButton(
        backupFolder: String,
        viewModel: SettingsViewModel,
    ) {
        val context = LocalContext.current
        val backupFolderSelected = remember(backupFolder) {
            backupFolder.isNotBlank()
        }

        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Button(
                shape = RoundedCornerShape(8.dp),
                enabled = backupFolderSelected,
                onClick = {
                    viewModel.triggerOneTimeBackup()
                    Toast.makeText(
                        context,
                        R.string.backup_trigger_once_announcement,
                        Toast.LENGTH_LONG
                    ).show()
                }
            ) {
                RefreshIcon()
                Spacer(modifier = Modifier.padding(end = 5.dp))
                Text(text = stringResource(id = R.string.backup_trigger_once_label))
            }
        }
    }

    @Composable
    private fun BackupEncryptionField(
        settingsRepository: SettingsRepository,
        encryptionEnabled: Boolean,
        viewModel: SettingsViewModel,
    ) {
        var showPasswordDialog by remember { mutableStateOf(false) }

        SettingsCheckbox(
            label = R.string.backup_encryption_enabled_label,
            description = R.string.backup_encryption_enabled_description,
            infoDialogTexts = OkDialogTexts(
                title = R.string.backup_encryption_info_dialog_title,
                text = R.string.backup_encryption_info_dialog_message,
            ),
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

    @Composable
    private fun BackupFolderField(settingsRepository: SettingsRepository, currentFolder: String) {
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

    @Composable
    private fun GoogleDriveBackupSubSection(
        currentSettings: ISettingsState,
        viewModel: SettingsViewModel,
    ) {
        val context = LocalContext.current
        SettingsCheckbox(
            label = R.string.drive_backup_title,
            description = R.string.drive_backup_description,
            infoDialogTexts = OkDialogTexts(
                title = R.string.drive_backup_info_dialog_title,
                text = R.string.drive_backup_info_dialog_message,
            ),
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
                text = formatLastBackupRun(
                    date = currentSettings.lastBackupDate,
                    neverRunText = stringResource(R.string.backup_last_run_never),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    private fun openGoogleDriveFolder(context: Context, folderId: String) {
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

    private fun formatLastBackupRun(
        date: LocalDate,
        neverRunText: String,
    ): String = when {
        date != LocalDate.MIN -> date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        else -> neverRunText
    }

    @Composable
    private fun DriveSetupProgressAndResultHandler(viewModel: SettingsViewModel) {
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
}
