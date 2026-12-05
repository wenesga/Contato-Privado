/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import ch.abwesend.privatecontacts.domain.settings.AccentColor
import ch.abwesend.privatecontacts.domain.settings.DarkBackground

data class AccentTones(
    val primary: Color,
    val container: Color,
    val onPrimary: Color,
    val onContainer: Color,
)

private fun tones(primary: Long, container: Long, onPrimary: Long, onContainer: Long) =
    AccentTones(Color(primary), Color(container), Color(onPrimary), Color(onContainer))

val isAutomaticAccentSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

fun AccentColor.tones(context: Context, dark: Boolean): AccentTones = when (this) {
    AccentColor.AUTOMATIC -> automaticTones(context, dark)
    AccentColor.BLUE ->
        if (dark) tones(0xFF9DC0F1, 0xFF243D60, 0xFF0C1C31, 0xFFD6E3F5)
        else tones(0xFF1D56A5, 0xFFD1E2FA, 0xFFFFFFFF, 0xFF0B203D)
    AccentColor.STEEL_BLUE ->
        if (dark) tones(0xFFB0C8DD, 0xFF344351, 0xFF0C2031, 0xFFD6E7F5)
        else tones(0xFF3F6383, 0xFFDEE6ED, 0xFFFFFFFF, 0xFF0B253D)
    AccentColor.GREEN ->
        if (dark) tones(0xFF80C6B1, 0xFF283E37, 0xFF0C3126, 0xFFD6F5EC)
        else tones(0xFF257E5E, 0xFFE0F0EA, 0xFFFFFFFF, 0xFF0B3D2A)
    AccentColor.TURQUOISE ->
        if (dark) tones(0xFF81CFC9, 0xFF2A4644, 0xFF0C312E, 0xFFD6F5F2)
        else tones(0xFF2D7670, 0xFFDCEAE9, 0xFFFFFFFF, 0xFF0B3D39)
    AccentColor.ORANGE ->
        if (dark) tones(0xFFF1C09D, 0xFF603D24, 0xFF311C0C, 0xFFF5E3D6)
        else tones(0xFF946E4C, 0xFFF0EAE5, 0xFFFFFFFF, 0xFF3D220B)
    AccentColor.GREY ->
        if (dark) tones(0xFFC2C5CB, 0xFF3D4148, 0xFF0C1831, 0xFFD6E0F5)
        else tones(0xFF50545E, 0xFFE3E5E8, 0xFFFFFFFF, 0xFF0B1B3D)
}

private fun automaticTones(context: Context, dark: Boolean): AccentTones =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        AccentTones(scheme.primary, scheme.primaryContainer, scheme.onPrimary, scheme.onPrimaryContainer)
    } else {
        AccentColor.BLUE.tones(context, dark)
    }

val DarkBackground.color: Color
    get() = when (this) {
        DarkBackground.BLACK -> Color(0xFF000000)
        DarkBackground.SLATE -> Color(0xFF303642)
        DarkBackground.NAVY -> Color(0xFF171A26)
        DarkBackground.WINE -> Color(0xFF1A1113)
        DarkBackground.GRAPHITE -> Color(0xFF121416)
        DarkBackground.GREEN -> Color(0xFF0B1512)
        DarkBackground.PURPLE -> Color(0xFF14101D)
    }

/** the color of a surface which is [level] (1 is a card) above the background */
private fun DarkBackground.elevated(level: Float): Color =
    if (this == DarkBackground.SLATE) lerp(color, Color(0xFF3D4552), level)
    else lerp(color, Color.White, 0.07f * level)

fun ColorScheme.withDarkBackground(background: DarkBackground): ColorScheme = copy(
    background = background.color,
    surface = background.color,
    surfaceContainerLowest = lerp(background.color, Color.Black, 0.35f),
    surfaceContainerLow = background.elevated(0.6f),
    surfaceContainer = background.elevated(1f),
    surfaceContainerHigh = background.elevated(1f),
    surfaceContainerHighest = background.elevated(2.1f),
    surfaceVariant = background.elevated(1.6f),
    outlineVariant = background.elevated(2.1f),
)

fun ColorScheme.withAccent(accent: AccentTones): ColorScheme = copy(
    primary = accent.primary,
    onPrimary = accent.onPrimary,
    primaryContainer = accent.container,
    onPrimaryContainer = accent.onContainer,
    secondary = accent.primary,
    onSecondary = accent.onPrimary,
    secondaryContainer = accent.container,
    onSecondaryContainer = accent.onContainer,
)
