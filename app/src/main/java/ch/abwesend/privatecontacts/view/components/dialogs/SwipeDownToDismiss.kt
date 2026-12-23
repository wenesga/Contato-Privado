/*
 * Arrastar para baixo fecha a janela que sobe de baixo. A lista de dentro rola primeiro.
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import kotlin.math.roundToInt

private const val DISMISS_FRACTION = 0.3f
private const val DISMISS_VELOCITY = 1500f
private const val RETURN_DURATION_MS = 250

@Composable
fun Modifier.swipeDownToDismiss(enabled: Boolean, onDismiss: () -> Unit): Modifier {
    var dragged by remember { mutableFloatStateOf(0f) }
    var height by remember { mutableIntStateOf(0) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    fun dragBy(delta: Float): Float {
        val before = dragged
        dragged = (dragged + delta).coerceAtLeast(0f)
        return dragged - before
    }

    suspend fun settle(velocity: Float) {
        val dismiss = dragged > height * DISMISS_FRACTION || (dragged > 0f && velocity > DISMISS_VELOCITY)
        if (dismiss) {
            currentOnDismiss()
        } else {
            animate(dragged, 0f, animationSpec = tween(RETURN_DURATION_MS)) { value, _ -> dragged = value }
        }
    }

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0f && dragged > 0f) Offset(0f, dragBy(available.y)) else Offset.Zero

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (available.y > 0f && source == NestedScrollSource.UserInput) Offset(0f, dragBy(available.y))
                else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity {
                val wasDragged = dragged > 0f
                if (wasDragged) settle(available.y)
                return if (wasDragged) available else Velocity.Zero
            }
        }
    }

    return if (enabled) {
        this
            .onSizeChanged { height = it.height }
            .nestedScroll(scrollConnection)
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { dragBy(it) },
                onDragStopped = { velocity -> settle(velocity) },
            )
            // the offset comes last: the gesture is read on the part that does not move
            .offset { IntOffset(0, dragged.roundToInt()) }
    } else this
}
