/*
 * Indicador de carregamento do app: anel fino com pontas redondas, na cor de destaque.
 * Em tela cheia ele só aparece depois de um instante e entra com fade, para não piscar quando a carga é rápida.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wenes.tema.corTrilho
import kotlinx.coroutines.delay

private const val SHOW_DELAY_MILLIS = 400L

@Composable
fun LoadingIndicatorFullScreen(modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SHOW_DELAY_MILLIS)
        visible = true
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            LoadingRing(size = 44.dp)
        }
    }
}

@Composable
fun LoadingIndicatorFullWidth(
    modifier: Modifier = Modifier,
    loadingIndicatorSize: Dp = 150.dp,
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        LoadingRing(size = loadingIndicatorSize)
    }
}

@Composable
private fun LoadingRing(size: Dp) {
    CircularProgressIndicator(
        modifier = Modifier.size(size), // needs a fixed size for alignment/arrangement
        strokeWidth = size / 11,
        strokeCap = StrokeCap.Round,
        trackColor = corTrilho(),
    )
}
