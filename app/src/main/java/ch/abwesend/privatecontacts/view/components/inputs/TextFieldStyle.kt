/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.inputs

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The look of all text fields: soft corners and a background darker than the card around them */
val appTextFieldShape = RoundedCornerShape(12.dp)

/**
 * Estilo tonal preenchido: bloco em surfaceContainerLowest sem linha de baixo.
 * O contorno (só no foco ou no erro) vem de [appFilledFieldBorderColor] aplicado com Modifier.border.
 */
@Composable
fun appFilledTextFieldColors(): TextFieldColors = with(MaterialTheme.colorScheme) {
    TextFieldDefaults.colors(
        focusedContainerColor = surfaceContainerLowest,
        unfocusedContainerColor = surfaceContainerLowest,
        disabledContainerColor = surfaceContainerLowest,
        errorContainerColor = surfaceContainerLowest,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
    )
}

@Composable
fun appFilledFieldBorderColor(focused: Boolean, isError: Boolean): Color = when {
    isError -> MaterialTheme.colorScheme.error
    focused -> MaterialTheme.colorScheme.primary
    else -> Color.Transparent
}
