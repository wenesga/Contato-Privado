/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val primaryOnLight = Color(0xFF1D56A5)
val primaryOnDark = Color(0xFF9DC0F1)

internal val LightColorScheme = lightColorScheme(
    primary = primaryOnLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1E2FA),
    onPrimaryContainer = Color(0xFF0B203D),
    secondary = primaryOnLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E2FA),
    onSecondaryContainer = Color(0xFF0B203D),
    background = Color(0xFFF3F4F7),
    onBackground = Color(0xFF1B1D21),
    surface = Color(0xFFF3F4F7),
    onSurface = Color(0xFF1B1D21),
    surfaceVariant = Color(0xFFE9EBF0),
    onSurfaceVariant = Color(0xFF5C616B),
    outlineVariant = Color(0xFFE3E5EA),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFFE5E7EC),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE9EBF0),
)

internal val DarkColorScheme = darkColorScheme(
    primary = primaryOnDark,
    onPrimary = Color(0xFF0C1C31),
    primaryContainer = Color(0xFF243D60),
    onPrimaryContainer = Color(0xFFD6E3F5),
    secondary = primaryOnDark,
    onSecondary = Color(0xFF0C1C31),
    secondaryContainer = Color(0xFF243D60),
    onSecondaryContainer = Color(0xFFD6E3F5),
    background = Color(0xFF171A26),
    onBackground = Color(0xFFE8E9EE),
    surface = Color(0xFF171A26),
    onSurface = Color(0xFFE8E9EE),
    surfaceVariant = Color(0xFF31333E),
    onSurfaceVariant = Color(0xFFB4B7C2),
    outlineVariant = Color(0xFF3A3C47),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF10121B),
    surfaceContainerLow = Color(0xFF20232F),
    surfaceContainer = Color(0xFF272A35),
    surfaceContainerHigh = Color(0xFF272A35),
    surfaceContainerHighest = Color(0xFF3A3C47),
)

val ColorScheme.selectedElement: Color
    get() = primaryContainer

object AppColors {
    val greyText = Color(0xFF7A7F8A)
    val greyBackground = Color(0xFFBBBBBB)
    val goodGreen = Color(0xFF257E5E)
    val dangerRed = Color(0xFFC0392B)
    val transparent = Color.Transparent
}
