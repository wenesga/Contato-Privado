/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.inputs

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** The look of all text fields: soft corners and a background darker than the card around them */
val appTextFieldShape = RoundedCornerShape(12.dp)

@Composable
fun appTextFieldColors(): TextFieldColors = with(MaterialTheme.colorScheme) {
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = surfaceContainerLowest,
        unfocusedContainerColor = surfaceContainerLowest,
        disabledContainerColor = surfaceContainerLowest,
        errorContainerColor = surfaceContainerLowest,
        unfocusedBorderColor = outlineVariant,
    )
}
