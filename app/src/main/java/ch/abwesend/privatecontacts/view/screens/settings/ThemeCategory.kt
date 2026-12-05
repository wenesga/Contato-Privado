/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.settings.AccentColor
import ch.abwesend.privatecontacts.domain.settings.AppTheme
import ch.abwesend.privatecontacts.domain.settings.DarkBackground
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.SegmentedOption
import ch.abwesend.privatecontacts.view.components.SegmentedSelector
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.theme.color
import ch.abwesend.privatecontacts.view.theme.isAutomaticAccentSupported
import ch.abwesend.privatecontacts.view.theme.tones

@Composable
fun ThemeCategory(settingsRepository: SettingsRepository, currentSettings: ISettingsState) {
    val isDark = when (currentSettings.appTheme) {
        AppTheme.LIGHT_MODE -> false
        AppTheme.DARK_MODE -> true
        AppTheme.SYSTEM_SETTINGS -> isSystemInDarkTheme()
    }
    val themeOptions = listOf(AppTheme.SYSTEM_SETTINGS, AppTheme.LIGHT_MODE, AppTheme.DARK_MODE).map { theme ->
        SegmentedOption(value = theme, label = stringResource(id = theme.labelRes))
    }

    SettingsCategory(titleRes = R.string.settings_category_theme) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            SegmentedSelector(
                options = themeOptions,
                selected = currentSettings.appTheme,
                onSelected = { settingsRepository.appTheme = it },
            )

            if (isDark) {
                DarkBackgroundPicker(currentSettings.darkBackground) { settingsRepository.darkBackground = it }
            }

            AccentColorPicker(currentSettings.accentColor, isDark) { settingsRepository.accentColor = it }
        }
    }
}

@Composable
private fun DarkBackgroundPicker(selected: DarkBackground, onSelected: (DarkBackground) -> Unit) {
    PickerRow(title = R.string.dark_background_label, selectedName = selected.labelRes) {
        DarkBackground.entries.forEach { background ->
            val isSelected = background == selected
            ColorDot(
                color = background.color,
                name = stringResource(id = background.labelRes),
                selected = isSelected,
                borderWidth = if (isSelected) 3 else 1,
                onClick = { onSelected(background) },
            )
        }
    }
}

@Composable
private fun AccentColorPicker(selected: AccentColor, isDark: Boolean, onSelected: (AccentColor) -> Unit) {
    val context = LocalContext.current

    PickerRow(title = R.string.accent_color_label, selectedName = selected.labelRes) {
        AccentColor.entries
            .filter { it != AccentColor.AUTOMATIC || isAutomaticAccentSupported }
            .forEach { accent ->
                val isSelected = accent == selected
                ColorDot(
                    color = accent.tones(context, isDark).primary,
                    name = stringResource(id = accent.labelRes),
                    selected = isSelected,
                    borderWidth = if (isSelected) 3 else 0,
                    onClick = { onSelected(accent) },
                ) {
                    if (accent == AccentColor.AUTOMATIC) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF1A1A1A) else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
    }
}

@Composable
private fun PickerRow(title: Int, selectedName: Int, dots: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${stringResource(id = title)} - ${stringResource(id = selectedName)}",
            style = MaterialTheme.typography.bodyLarge,
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            dots()
        }
    }
}

@Composable
private fun ColorDot(
    color: Color,
    name: String,
    selected: Boolean,
    borderWidth: Int,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .then(if (borderWidth > 0) Modifier.border(borderWidth.dp, borderColor, CircleShape) else Modifier)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = name },
    ) {
        content()
    }
}
