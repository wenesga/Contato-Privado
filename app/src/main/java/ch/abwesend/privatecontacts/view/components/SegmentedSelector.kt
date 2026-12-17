/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs

data class SegmentedOption<T>(val value: T, val label: String, val icon: ImageVector? = null)

private val SEGMENT_GAP = 6.dp
private val SEGMENT_RADIUS = 8.dp

/**
 * Seletor em pílulas. O destaque desliza entre as opções; com [position] (posição contínua, por exemplo
 * a de um paginador) ele acompanha o dedo durante o deslize.
 */
@Composable
fun <T> SegmentedSelector(
    options: List<SegmentedOption<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
) {
    val selectedIndex = options.indexOfFirst { it.value == selected }.coerceAtLeast(0)
    val ownPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = tween(durationMillis = 280),
        label = "segmentPosition",
    )
    val lastIndex = (options.size - 1).coerceAtLeast(0).toFloat()
    val currentPosition = { (position?.invoke() ?: ownPosition).coerceIn(0f, lastIndex) }
    val indicatorColor = MaterialTheme.colorScheme.primary
    val selectedContent = MaterialTheme.colorScheme.onPrimary
    val unselectedContent = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        horizontalArrangement = Arrangement.spacedBy(SEGMENT_GAP),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(6.dp)
            .drawBehind {
                val gap = SEGMENT_GAP.toPx()
                val count = options.size.coerceAtLeast(1)
                val itemWidth = (size.width - gap * (count - 1)) / count
                drawRoundRect(
                    color = indicatorColor,
                    topLeft = Offset(currentPosition() * (itemWidth + gap), 0f),
                    size = Size(itemWidth, size.height),
                    cornerRadius = CornerRadius(SEGMENT_RADIUS.toPx()),
                )
            }
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            val closeness = (1f - abs(index - currentPosition())).coerceIn(0f, 1f)
            val contentColor = lerp(unselectedContent, selectedContent, closeness)

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(SEGMENT_RADIUS))
                    .selectable(selected = isSelected, role = Role.Tab) { onSelected(option.value) }
                    .padding(vertical = 10.dp, horizontal = 8.dp)
            ) {
                option.icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = option.label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
