/*
 * Moldura da barra solta embaixo, usada pela barra de seleção de contatos.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.wenes.tema.relevoCartao

private val OUTER_GAP = 14.dp
private val BOTTOM_GAP = 4.dp
private val BAR_HEIGHT = 64.dp

/** Moldura da barra de baixo, solta das bordas e com relevo */
@Composable
fun BottomBarFrame(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    // no escuro a barra precisa de um tom acima do fundo, senão some nele
    val barColor = if (isDark) colors.surfaceContainer else colors.surfaceContainerLowest
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val shape = RoundedCornerShape(BAR_HEIGHT / 2)

    Surface(
        shape = shape,
        color = barColor,
        modifier = Modifier
            .fillMaxWidth()
            // a barra entra até a metade da área da barra de gestos
            .padding(bottom = navigationBarHeight / 2 + BOTTOM_GAP)
            .padding(start = OUTER_GAP, end = OUTER_GAP, top = OUTER_GAP)
            .height(BAR_HEIGHT)
            .relevoCartao(shape),
        content = content,
    )
}
