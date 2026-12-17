/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase

private const val EASTER_EGG_LOVE = "love"

/** Circle with the initial of the contact, or with an icon for special cases */
@Composable
fun ContactAvatar(
    contact: IContactBase,
    selected: Boolean = false,
    size: Dp = 40.dp,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val name = contact.displayName
    val icon = when {
        selected -> Icons.Filled.Check
        contact.isBlocked -> Icons.Filled.Block
        name.lowercase().contains(EASTER_EGG_LOVE) -> Icons.Filled.Favorite
        name.firstOrNull()?.isLetter() != true -> Icons.Filled.Person
        else -> null
    }

    val letterColors = if (icon == null) {
        avatarColorsFor(name, darkTheme = MaterialTheme.colorScheme.surface.isDark())
    } else null

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.primary
                    letterColors != null -> letterColors.container
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
            )
    ) {
        val contentColor =
            when {
                selected -> MaterialTheme.colorScheme.onPrimary
                letterColors != null -> letterColors.content
                else -> MaterialTheme.colorScheme.onPrimaryContainer
            }

        if (icon == null) {
            Text(text = name.first().uppercase(), style = textStyle, color = contentColor)
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(size * 0.6f),
            )
        }
    }
}
