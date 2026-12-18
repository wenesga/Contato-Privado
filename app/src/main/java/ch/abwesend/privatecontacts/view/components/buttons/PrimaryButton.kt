/*
 * Botão de confirmação (Salvar, Importar, Exportar): cor de destaque cheia, raio 12 dp.
 */

package ch.abwesend.privatecontacts.view.components.buttons

import androidx.compose.foundation.layout.heightIn
import com.wenes.tema.relevoBotao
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
    val shape = RoundedCornerShape(12.dp)
    Button(
        colors = corBotao(),
        shape = shape,
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp).relevoBotao(shape, enabled),
        enabled = enabled,
        content = content,
    )
}
