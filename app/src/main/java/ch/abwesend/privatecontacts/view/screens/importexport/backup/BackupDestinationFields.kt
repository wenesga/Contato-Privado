/*
 * Pasta onde o backup é guardado.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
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
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.coroutine.IDispatchers
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.domain.util.getAnywhere
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsLabel
import ch.abwesend.privatecontacts.view.util.normalContentColor
import kotlin.contracts.ExperimentalContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
