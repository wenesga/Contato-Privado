/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.theme

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import ch.abwesend.privatecontacts.domain.settings.AccentColor
import ch.abwesend.privatecontacts.domain.settings.DarkBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appTopAppBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface,
    scrolledContainerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
)

@Composable
fun PrivateContactsTheme(
    darkTheme: Boolean,
    accentColor: AccentColor,
    darkBackground: DarkBackground,
    content: @Composable () -> Unit,
) {
    val accent = accentColor.tones(LocalContext.current, darkTheme)
    val baseScheme = if (darkTheme) DarkColorScheme.withDarkBackground(darkBackground) else LightColorScheme
    val colorScheme = baseScheme.withAccent(accent)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
