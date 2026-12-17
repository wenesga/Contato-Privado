/*
 * Gesto de deslizar para o lado, usado para trocar de aba. Só toma o gesto quando existe aba
 * naquela direção; sem aba, o gesto passa adiante (por exemplo, para abrir o menu lateral).
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp

private val SWIPE_DISTANCE = 72.dp

/** Dedo para a esquerda chama [onSwipeLeft] (aba seguinte); dedo para a direita chama [onSwipeRight]. */
fun Modifier.swipeBetweenTabs(
    canSwipeLeft: Boolean,
    canSwipeRight: Boolean,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
): Modifier = pointerInput(canSwipeLeft, canSwipeRight) {
    val minimumDistance = SWIPE_DISTANCE.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        var total = 0f
        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
            val allowed = if (overSlop < 0f) canSwipeLeft else canSwipeRight
            if (allowed) {
                change.consume()
                total += overSlop
            }
        }
        if (drag != null) {
            horizontalDrag(drag.id) { change ->
                total += change.positionChange().x
                change.consume()
            }
            when {
                total <= -minimumDistance -> onSwipeLeft()
                total >= minimumDistance -> onSwipeRight()
            }
        }
    }
}
