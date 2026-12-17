/*
 * Ligação do app com o módulo de tema (com.wenes.tema): cores da barra de cima e tradução do modo de tema.
 */

package ch.abwesend.privatecontacts.view.theme

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import ch.abwesend.privatecontacts.domain.settings.AppTheme
import com.wenes.tema.ModoTema

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appTopAppBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface,
    scrolledContainerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
)

fun AppTheme.toThemeMode(): ModoTema = when (this) {
    AppTheme.LIGHT_MODE -> ModoTema.CLARO
    AppTheme.DARK_MODE -> ModoTema.ESCURO
    AppTheme.SYSTEM_SETTINGS -> ModoTema.SISTEMA
}
