/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val thumbHeight = 56.dp
private val touchWidth = 28.dp
private val bubbleSize = 64.dp
private val verticalMargin = 8.dp
private val bottomMargin = 88.dp // the action-button sits there
private const val HIDE_DELAY_MS = 1200L

/** A thin handle which only appears while scrolling. Dragging it shows the current letter. */
@Composable
fun FastScroller(
    letters: List<String>,
    scrollingState: LazyListState,
) {
    val canScroll by remember { derivedStateOf { scrollingState.canScrollForward || scrollingState.canScrollBackward } }
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var recentlyScrolled by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(scrollingState.isScrollInProgress, dragging) {
        if (scrollingState.isScrollInProgress || dragging) {
            recentlyScrolled = true
        } else {
            delay(HIDE_DELAY_MS)
            recentlyScrolled = false
        }
    }

    val listFraction by remember(letters.size) {
        derivedStateOf {
            val visibleItems = scrollingState.layoutInfo.visibleItemsInfo.size
            val scrollableItems = (letters.size - visibleItems + 1).coerceAtLeast(1)
            if (!scrollingState.canScrollForward) 1f
            else (scrollingState.firstVisibleItemIndex.toFloat() / scrollableItems).coerceIn(0f, 1f)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = verticalMargin, bottom = bottomMargin)
    ) {
        val trackPixels = with(LocalDensity.current) { (maxHeight - thumbHeight).toPx() }.coerceAtLeast(1f)
        val fraction = if (dragging) dragFraction else listFraction

        AnimatedVisibility(
            visible = canScroll && recentlyScrolled,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(320)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(x = 0, y = (fraction * trackPixels).roundToInt()) },
        ) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .size(width = touchWidth, height = thumbHeight)
                    .draggable(
                        orientation = Orientation.Vertical,
                        startDragImmediately = true,
                        state = rememberDraggableState { delta ->
                            dragFraction = (dragFraction + delta / trackPixels).coerceIn(0f, 1f)
                            val index = (dragFraction * letters.lastIndex).roundToInt()
                            coroutineScope.launch { scrollingState.scrollToItem(index) }
                        },
                        onDragStarted = {
                            dragFraction = listFraction
                            dragging = true
                        },
                        onDragStopped = { dragging = false },
                    )
            ) {
                val width by animateDpAsState(
                    targetValue = if (dragging) 8.dp else 5.dp,
                    animationSpec = tween(150),
                    label = "thumbWidth",
                )
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .width(width)
                        .height(thumbHeight)
                        .clip(CircleShape)
                        .background(
                            if (dragging) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                )
            }
        }

        AnimatedVisibility(
            visible = dragging,
            enter = scaleIn(tween(150)) + fadeIn(tween(150)),
            exit = scaleOut(tween(200)) + fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(x = 0, y = (fraction * trackPixels).roundToInt()) }
                .padding(end = 40.dp),
        ) {
            val index = (fraction * letters.lastIndex).roundToInt()
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier.size(bubbleSize),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letters.getOrNull(index).orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
        }
    }
}
