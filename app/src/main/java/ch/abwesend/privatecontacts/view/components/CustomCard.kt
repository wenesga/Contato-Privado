package ch.abwesend.privatecontacts.view.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wenes.tema.CartaoPadrao

/** The shared card of the theme module ([CartaoPadrao]) with the small outer padding used by this app. */
@Composable
fun CustomCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    CartaoPadrao(modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp), conteudo = content)
}
