/*
 * Lista principal da tela de Configurações: um cartão só com uma linha por assunto (ícone, título e valor atual)
 * e, no fim, a linha que abre a tela Sobre.
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.view.routing.Screen
import com.wenes.tema.relevoCartao

@Composable
fun SettingsHome(
    currentSettings: ISettingsState,
    onOpenPage: (SettingsPage) -> Unit,
    onOpenBackup: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().relevoCartao(RoundedCornerShape(16.dp)),
    ) {
        Column {
            SettingsPage.entries.forEachIndexed { index, page ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsHomeRow(page.icon, page.titleRes, page.subtitle(currentSettings)) { onOpenPage(page) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsHomeRow(Screen.ImportExport.icon, Screen.ImportExport.titleRes, subtitle = null, onClick = onOpenBackup)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsHomeRow(Screen.ContactGroups.icon, Screen.ContactGroups.titleRes, subtitle = null, onClick = onOpenGroups)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsHomeRow(Screen.AboutTheApp.icon, Screen.AboutTheApp.titleRes, subtitle = null, onClick = onOpenAbout)
        }
    }
}

@Composable
private fun SettingsHomeRow(
    icon: ImageVector,
    @StringRes titleRes: Int,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = stringResource(id = titleRes), style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** só o tema mostra o valor atual: nos outros assuntos o valor não cabe em uma linha */
private fun SettingsPage.subtitle(settings: ISettingsState): String? = when (this) {
    SettingsPage.THEME -> "${settings.darkBackground.rotulo} · ${settings.accentColor.rotulo}"
    else -> null
}
