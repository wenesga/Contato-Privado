/*
 * Posição da janela que sobe de baixo: ela entra, é arrastada e sai pelo mesmo valor. A lista de dentro rola primeiro.
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity

private const val DISMISS_FRACTION = 0.3f
private const val DISMISS_VELOCITY = 1500f
private const val ENTER_DURATION_MS = 480
private const val EXIT_DURATION_MS = 300
private const val RETURN_DURATION_MS = 250

/** How far the card is below its resting place: it starts outside the screen */
@Stable
class SheetState(screenHeight: Float) {
    var offset by mutableFloatStateOf(screenHeight)
        private set
    var height by mutableFloatStateOf(screenHeight)

    /** 1 with the card at rest, 0 with the card gone: the dimmed background follows it */
    val visibleFraction: Float
        get() = (1f - offset / height).coerceIn(0f, 1f)

    fun dragBy(delta: Float): Float {
        val before = offset
        offset = (offset + delta).coerceAtLeast(0f)
        return offset - before
    }

    suspend fun enter() = moveTo(0f, ENTER_DURATION_MS)

    suspend fun leave() = moveTo(height, EXIT_DURATION_MS)

    suspend fun settle(velocity: Float, onDismiss: () -> Unit) {
        if (offset > height * DISMISS_FRACTION || velocity > DISMISS_VELOCITY) onDismiss()
        else moveTo(0f, RETURN_DURATION_MS)
    }

    private suspend fun moveTo(target: Float, durationMillis: Int) {
        animate(offset, target, animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)) { value, _ ->
            offset = value
        }
    }
}

/** Has to come before the offset: the gesture is read on the part that does not move */
@Composable
fun Modifier.swipeDownToDismiss(state: SheetState, enabled: Boolean, onDismiss: () -> Unit): Modifier {
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    val scrollConnection = remember(state) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0f && state.offset > 0f) Offset(0f, state.dragBy(available.y)) else Offset.Zero

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (available.y > 0f && source == NestedScrollSource.UserInput) Offset(0f, state.dragBy(available.y))
                else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity {
                val wasDragged = state.offset > 0f
                if (wasDragged) state.settle(available.y) { currentOnDismiss() }
                return if (wasDragged) available else Velocity.Zero
            }
        }
    }

    return if (enabled) {
        this
            .nestedScroll(scrollConnection)
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { state.dragBy(it) },
                onDragStopped = { velocity -> state.settle(velocity) { currentOnDismiss() } },
            )
    } else this
}
