/*
 * Arrastar para baixo fecha a janela que sobe de baixo. A lista de dentro rola primeiro.
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val DISMISS_DISTANCE = 100.dp
private const val DISMISS_VELOCITY = 1200f

/** The bounce of the dialog, both when it comes in and when it returns */
fun <T> dialogSpring() = spring<T>(dampingRatio = 0.65f, stiffness = 400f)

@Composable
fun Modifier.swipeDownToDismiss(enabled: Boolean, onDismiss: () -> Unit): Modifier {
    var dragged by remember { mutableFloatStateOf(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val distance = with(LocalDensity.current) { DISMISS_DISTANCE.toPx() }

    fun dragBy(delta: Float): Float {
        val before = dragged
        dragged = (dragged + delta).coerceAtLeast(0f)
        return dragged - before
    }

    // on dismiss the card stays where it is: the exit animation of the dialog continues from there
    suspend fun settle(velocity: Float) {
        if (dragged > distance || velocity > DISMISS_VELOCITY) {
            currentOnDismiss()
        } else {
            animate(dragged, 0f, animationSpec = dialogSpring()) { value, _ -> dragged = value }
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
