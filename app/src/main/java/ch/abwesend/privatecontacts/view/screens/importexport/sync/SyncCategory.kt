/* Seção "Sincronização" da tela Backup. Só desenha; o estado fica em SyncSectionState. */
package ch.abwesend.privatecontacts.view.screens.importexport.sync

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsPadding
import com.wenes.tema.relevoBotao
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@Composable
fun SyncCategory() {
    val sectionState = remember { SyncSectionState() }
    val coroutineScope = rememberCoroutineScope()
    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result -> coroutineScope.launch { sectionState.onConsent(result.data) } }

    val consentRequest = sectionState.consentRequest
    LaunchedEffect(consentRequest) {
        if (consentRequest != null) {
            consentLauncher.launch(IntentSenderRequest.Builder(consentRequest).build())
        }
    }

    SettingsCategory(titleRes = R.string.sync_title) {
        SettingsCheckbox(
            label = R.string.sync_enable_label,
            description = R.string.sync_enable_description,
            value = sectionState.enabled,
            enabled = !sectionState.busy,
            onValueChanged = { enabled -> coroutineScope.launch { sectionState.setEnabled(enabled) } },
        )

        sectionState.errorRes?.let {
            SettingsPadding {
                Text(text = stringResource(it), color = MaterialTheme.colorScheme.error)
            }
        }

        if (sectionState.enabled) {
            SettingsPadding {
                val lastSync = if (sectionState.lastSyncAt == 0L) {
                    stringResource(R.string.backup_last_run_never)
                } else {
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(sectionState.lastSyncAt))
                }
                Text(
                    text = stringResource(R.string.sync_last_run, lastSync),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.relevoBotao(RoundedCornerShape(12.dp)),
                    enabled = !sectionState.busy,
                    onClick = { coroutineScope.launch { sectionState.synchronizeNow() } },
                ) {
                    Text(stringResource(R.string.sync_now))
                }
            }
        }
    }
}
