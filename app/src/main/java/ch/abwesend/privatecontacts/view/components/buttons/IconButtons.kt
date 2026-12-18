/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.buttons

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import ch.abwesend.privatecontacts.view.components.BackIcon
import ch.abwesend.privatecontacts.view.components.EditIcon
import ch.abwesend.privatecontacts.view.components.FilterIcon
import ch.abwesend.privatecontacts.view.components.MoreActionsIcon
import ch.abwesend.privatecontacts.view.components.RefreshIcon
import ch.abwesend.privatecontacts.view.components.SearchIcon

@Composable
fun BackIconButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) { BackIcon() }
}

@Composable
fun EditIconButton(enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(enabled = enabled, onClick = onClick) { EditIcon() }
}

@Composable
fun SearchIconButton(enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(enabled = enabled, onClick = onClick) { SearchIcon() }
}

@Composable
fun FilterIconButton(enabled: Boolean = true, numberOfActiveFilters: Int = 0, onClick: () -> Unit) {
    IconButton(enabled = enabled, onClick = onClick) {
        BadgedBox(
            badge = {
                if (numberOfActiveFilters > 0) {
                    Badge { Text(text = numberOfActiveFilters.toString()) }
                }
            }
        ) { FilterIcon() }
    }
}

@Composable
fun RefreshIconButton(spinning: Boolean = false, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        val angle = if (spinning) {
            val rotation = rememberInfiniteTransition(label = "refresh")
            rotation.animateFloat(
                initialValue = 0f,
                targetValue = -360f,
                animationSpec = infiniteRepeatable(tween(durationMillis = 800, easing = LinearEasing)),
                label = "refreshAngle",
            ).value
        } else 0f
        Box(modifier = Modifier.graphicsLayer { rotationZ = angle }) { RefreshIcon() }
    }
}

/** like settings */
@Composable
fun MoreActionsIconButton(enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(enabled = enabled, onClick = onClick) { MoreActionsIcon() }
}
