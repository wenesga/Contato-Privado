/*
 * Diálogo "Opções do backup": quais contatos entram e quantos backups ficam guardados.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.backup.BackupContactScope
import ch.abwesend.privatecontacts.domain.model.backup.NumberOfBackupsToKeep
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.dialogs.BottomCardDialog
import ch.abwesend.privatecontacts.view.components.dialogs.DialogButton
import ch.abwesend.privatecontacts.view.components.inputs.DropDownField
import ch.abwesend.privatecontacts.view.model.ResDropDownOption

@Composable
internal fun BackupOptionsDialog(
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
    onScopeSelected: (BackupContactScope) -> Unit,
    onClose: () -> Unit,
) {
    BottomCardDialog(
        title = stringResource(R.string.backup_options_label),
        onDismiss = onClose,
        confirmButton = DialogButton(label = stringResource(R.string.close), onClick = onClose),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) {
            DropDownField(
                labelRes = R.string.backup_contact_type_label,
                value = currentSettings.backupContactScope,
                options = BackupContactScope.entries.map { ResDropDownOption(labelRes = it.label, value = it) },
                onValueChanged = onScopeSelected,
            )
            DropDownField(
                labelRes = R.string.backup_number_to_keep_label,
                value = currentSettings.numberOfBackupsToKeep,
                options = NumberOfBackupsToKeep.entries.sortedBy { it.maxCount }.map { ResDropDownOption(labelRes = it.label, value = it) },
                onValueChanged = { settingsRepository.numberOfBackupsToKeep = it },
            )
        }
    }
}
