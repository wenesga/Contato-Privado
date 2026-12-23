/*
 * Backup automático: frequência, pasta, quantos guardar, e o botão de fazer o backup agora.
 * Fica na tela de Backup (Importar e Exportar), junto com a importação e a exportação.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import androidx.compose.foundation.layout.height
import ch.abwesend.privatecontacts.view.screens.importexport.shared.ImportExportScreenComponents
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsAction
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsPadding
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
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
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.backup.BackupContactScope
import ch.abwesend.privatecontacts.domain.model.backup.BackupFrequency
import ch.abwesend.privatecontacts.domain.model.backup.NumberOfBackupsToKeep
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.routing.Screen.Settings as SettingsScreen
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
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
        var requestPermissionsFor: BackupContactScope? by remember { mutableStateOf(null) }

        var showOptions: Boolean by remember { mutableStateOf(false) }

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

        val scopeText = stringResource(currentSettings.backupContactScope.label)
        val keptText = if (currentSettings.numberOfBackupsToKeep == NumberOfBackupsToKeep.ALL) {
            stringResource(R.string.backup_summary_all)
        } else {
            stringResource(R.string.backup_summary_count, currentSettings.numberOfBackupsToKeep.maxCount)
        }
        SettingsAction(
            label = stringResource(R.string.backup_options_label),
            summary = "$scopeText, $keptText",
        ) { showOptions = true }

        SettingsEntryDivider()

        LastBackupAndTrigger(currentSettings, viewModel)

        if (showOptions) {
            BackupOptionsDialog(
                settingsRepository = settingsRepository,
                currentSettings = currentSettings,
                onScopeSelected = {
                    if (!it.permissionRequired) {
                        settingsRepository.backupContactScope = it
                    } else {
                        requestPermissionsFor = it
                    }
                },
                onClose = { showOptions = false },
            )
        }
    }

    @Composable
    private fun LastBackupAndTrigger(currentSettings: ISettingsState, viewModel: SettingsViewModel) {
        val context = LocalContext.current
        val lastRun = formatLastBackupRun(
            date = currentSettings.lastSuccessfulBackupDate,
            neverRunText = stringResource(R.string.backup_last_run_never),
        )

        SettingsPadding {
            Text(
                text = "${stringResource(R.string.backup_last_run_label)}: $lastRun",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ImportExportScreenComponents.ActionButton(
                text = stringResource(R.string.backup_trigger_once_label),
                enabled = currentSettings.backupFolder.isNotBlank(),
                onClick = {
                    viewModel.triggerOneTimeBackup()
                    Toast.makeText(context, R.string.backup_trigger_once_announcement, Toast.LENGTH_LONG).show()
                },
            )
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
