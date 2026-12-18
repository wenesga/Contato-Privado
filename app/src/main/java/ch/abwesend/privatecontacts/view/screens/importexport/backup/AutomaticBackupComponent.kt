/*
 * Backup automático: frequência, pasta, quantos guardar, criptografia, Google Drive e o botão de fazer
 * o backup agora. Fica na tela de Backup (Importar e Exportar), junto com a importação e a exportação.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import androidx.compose.foundation.layout.heightIn
import com.wenes.tema.relevoBotao
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.BuildConfig
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.backup.BackupContactScope
import ch.abwesend.privatecontacts.domain.model.backup.BackupFrequency
import ch.abwesend.privatecontacts.domain.model.backup.NumberOfBackupsToKeep
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.domain.util.FlavorConstants
import ch.abwesend.privatecontacts.view.components.RefreshIcon
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.routing.Screen.Settings as SettingsScreen
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsLabel
import ch.abwesend.privatecontacts.view.screens.settings.SettingsViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.contracts.ExperimentalContracts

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
        LastSuccessfulBackup(currentSettings.lastSuccessfulBackupDate)
        TriggerBackupButton(
            backupFolder = currentSettings.backupFolder,
            viewModel = viewModel,
        )
    }

    @Composable
    private fun LastSuccessfulBackup(date: LocalDate) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SettingsLabel(labelRes = R.string.backup_last_run_label)
            Text(
                text = formatLastBackupRun(date = date, neverRunText = stringResource(R.string.backup_last_run_never)),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp).relevoBotao(RoundedCornerShape(12.dp), backupFolderSelected),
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

    internal fun formatLastBackupRun(
        date: LocalDate,
        neverRunText: String,
    ): String = when {
        date != LocalDate.MIN -> date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        else -> neverRunText
    }
}
