/*
 * Troca de aba por deslize, com o paginador do Compose. O toque na aba e o deslize andam juntos, e a
 * posição contínua do paginador (página mais a fração do arrasto) move o destaque do seletor junto com o dedo.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop

/**
 * Paginador das abas. Segue [selectedIndex] (toque na aba) e, quando o deslize termina numa página
 * diferente, chama [onSettled] com ela.
 */
@Composable
fun rememberTabPager(selectedIndex: Int, pageCount: Int, onSettled: (Int) -> Unit): PagerState {
    val pager = rememberPagerState(initialPage = selectedIndex.coerceAtLeast(0)) { pageCount.coerceAtLeast(1) }
    val currentSelected by rememberUpdatedState(selectedIndex)
    val currentOnSettled by rememberUpdatedState(onSettled)

    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0 && pager.currentPage != selectedIndex) {
            pager.animateScrollToPage(selectedIndex)
        }
    }
    LaunchedEffect(pager) {
        // o primeiro valor é a página restaurada, que pode estar velha: a escolha pode ter mudado em outra tela
        snapshotFlow { pager.settledPage }.drop(1).collect { page ->
            if (page != currentSelected) {
                currentOnSettled(page)
            }
        }
    }
    return pager
}

/** Posição contínua do destaque: página atual mais a fração do arrasto */
fun PagerState.indicatorPosition(): Float = currentPage + currentPageOffsetFraction
