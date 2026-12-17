/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactdetail.components

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contact.IContact
import ch.abwesend.privatecontacts.view.components.ContactAvatar
import ch.abwesend.privatecontacts.view.theme.AppColors
import ch.abwesend.privatecontacts.view.util.color
import ch.abwesend.privatecontacts.view.util.getFullBitmapImage
import ch.abwesend.privatecontacts.view.util.longClickForCopyToClipboard

private const val IMAGE_MAX_SIZE_PIXELS = 750
private val imageSize = 112.dp

class ContactQuickAction(
    @param:StringRes val label: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/** Picture, name, visibility and the most important actions */
@ExperimentalFoundationApi
@Composable
fun ContactDetailHeader(contact: IContact, quickActions: List<ContactQuickAction>) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
    ) {
        ContactPicture(contact = contact)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = contact.displayName,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.longClickForCopyToClipboard(contact.displayName),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            StatusChip(label = contact.type.label, icon = contact.type.icon, color = contact.type.color)
            if (contact.isBlocked) {
                StatusChip(label = R.string.contact_blocked, icon = Icons.Default.Block, color = AppColors.dangerRed)
            }
        }
        if (quickActions.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                quickActions.forEachIndexed { index, action ->
                    QuickActionButton(action = action, isMain = index == 0, modifier = Modifier.weight(1.0f))
                }
            }
        }
    }
}

@Composable
private fun ContactPicture(contact: IContact) {
    val bitmap: Bitmap? = remember(contact) {
        if (contact.image.isEmpty) null else contact.getFullBitmapImage(IMAGE_MAX_SIZE_PIXELS)
    }

    if (bitmap == null) {
        ContactAvatar(contact = contact, size = imageSize, textStyle = MaterialTheme.typography.displayMedium)
    } else {
        var showFullScreenImage: Boolean by remember { mutableStateOf(false) }

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = stringResource(id = R.string.image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(imageSize)
                .clip(CircleShape)
                .clickable { showFullScreenImage = true },
        )

        if (showFullScreenImage) {
            Dialog(onDismissRequest = { showFullScreenImage = false }) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = stringResource(id = R.string.image),
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                )
            }
        }
    }
}

@Composable
private fun StatusChip(@StringRes label: Int, icon: ImageVector, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(id = label), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun QuickActionButton(action: ContactQuickAction, isMain: Boolean, modifier: Modifier = Modifier) {
    val colors =
        if (isMain) ButtonDefaults.buttonColors()
        else ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )

    // ícone em cima e nome embaixo: com três ou quatro botões, o nome cabe inteiro mesmo com fonte grande
    Button(
        onClick = action.onClick,
        shape = RoundedCornerShape(12.dp),
        colors = colors,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 64.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = action.icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = action.label),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
