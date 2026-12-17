/*
 * Botão de confirmação (Salvar, Importar, Exportar): cor de destaque cheia, raio 12 dp.
 */

package ch.abwesend.privatecontacts.view.components.buttons

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wenes.tema.corBotao

@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        colors = corBotao(),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        content = content,
    )
}
