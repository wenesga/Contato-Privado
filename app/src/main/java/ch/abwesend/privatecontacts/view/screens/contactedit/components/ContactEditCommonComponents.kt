/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactedit.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.CustomCard

object ContactEditCommonComponents {
    private const val ANIMATION_MILLIS = 320

    val textFieldModifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 6.dp)

    /** Expanded: title above a card with the fields. Collapsed: a single row to open the section */
    @Composable
    fun ContactCategory(
        @StringRes categoryTitle: Int,
        icon: ImageVector,
        modifier: Modifier = Modifier,
        initiallyExpanded: Boolean = true,
        content: @Composable () -> Unit
    ) {
        var expanded by remember { mutableStateOf(initiallyExpanded) }

        // SizeTransform sem recorte: o animateContentSize cortaria a sombra do cartão
        AnimatedContent(
            targetState = expanded,
            modifier = modifier,
            transitionSpec = {
                val tempo = tween<Float>(durationMillis = ANIMATION_MILLIS, easing = FastOutSlowInEasing)
                (fadeIn(tempo) togetherWith fadeOut(tempo)) using SizeTransform(clip = false) { _, _ ->
                    tween(durationMillis = ANIMATION_MILLIS, easing = FastOutSlowInEasing)
                }
            },
            label = "contactCategory",
        ) { isExpanded ->
            Column {
                if (isExpanded) {
                    SectionHeader(title = categoryTitle) { expanded = false }
                    CustomCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            content()
                        }
                    }
                } else {
                    CollapsedSection(title = categoryTitle, icon = icon) { expanded = true }
                }
            }
        }
    }

    @Composable
    private fun SectionHeader(@StringRes title: Int, onCollapse: () -> Unit) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clickable { onCollapse() }
                .padding(horizontal = 24.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(id = title),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1.0f),
            )
            Icon(
                imageVector = Icons.Default.ExpandLess,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    @Composable
    private fun CollapsedSection(@StringRes title: Int, icon: ImageVector, onExpand: () -> Unit) {
        CustomCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpand() }
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp),
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = stringResource(id = title),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1.0f)
                        .padding(start = 16.dp),
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = stringResource(id = R.string.expand),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
