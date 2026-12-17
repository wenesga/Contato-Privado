/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.settings.AppTheme
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.SegmentedOption
import ch.abwesend.privatecontacts.view.components.SegmentedSelector
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.theme.toThemeMode
import com.wenes.tema.CorDestaque
import com.wenes.tema.EstilosDeCor
import com.wenes.tema.FundoEscuro
import com.wenes.tema.amostraDe
import com.wenes.tema.amostraDoFundo
import com.wenes.tema.escuro

private val DOT_SIZE = 40.dp
private val MIN_DOT_GAP = 6.dp

@Composable
fun ThemeCategory(settingsRepository: SettingsRepository, currentSettings: ISettingsState) {
    val isDark = currentSettings.appTheme.toThemeMode().escuro()
    val themeOptions = listOf(AppTheme.SYSTEM_SETTINGS, AppTheme.LIGHT_MODE, AppTheme.DARK_MODE).map { theme ->
        SegmentedOption(value = theme, label = stringResource(id = theme.labelRes))
    }
    val styleOptions = EstilosDeCor.map { (classic, label) -> SegmentedOption(value = classic, label = label) }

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

            SegmentedSelector(
                options = styleOptions,
                selected = currentSettings.classicColorStyle,
                onSelected = { settingsRepository.classicColorStyle = it },
            )

            AccentColorPicker(
                selected = currentSettings.accentColor,
                isDark = isDark,
                classicStyle = currentSettings.classicColorStyle,
            ) { settingsRepository.accentColor = it }
        }
    }
}

@Composable
private fun DarkBackgroundPicker(selected: FundoEscuro, onSelected: (FundoEscuro) -> Unit) {
    PickerRow(title = stringResource(id = R.string.dark_background_label), selectedName = selected.rotulo, dotCount = FundoEscuro.entries.size) { dotSize ->
        FundoEscuro.entries.forEach { background ->
            val isSelected = background == selected
            ColorDot(
                color = amostraDoFundo(background),
                name = background.rotulo,
                size = dotSize,
                selected = isSelected,
                borderWidth = if (isSelected) 3 else 1,
                onClick = { onSelected(background) },
            )
        }
    }
}

@Composable
private fun AccentColorPicker(
    selected: CorDestaque,
    isDark: Boolean,
    classicStyle: Boolean,
    onSelected: (CorDestaque) -> Unit,
) {
    val context = LocalContext.current

    PickerRow(title = stringResource(id = R.string.accent_color_label), selectedName = selected.rotulo, dotCount = CorDestaque.disponiveis().size) { dotSize ->
        CorDestaque.disponiveis().forEach { accent ->
            val isSelected = accent == selected
            ColorDot(
                color = amostraDe(accent, isDark, context, classicStyle),
                name = accent.rotulo,
                size = dotSize,
                selected = isSelected,
                borderWidth = if (isSelected) 3 else 0,
                onClick = { onSelected(accent) },
            ) {
                if (accent == CorDestaque.AUTOMATICA) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (isDark) Color.White else Color(0xFF1A1A1A),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerRow(title: String, selectedName: String, dotCount: Int, dots: @Composable (Dp) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "$title · $selectedName",
            style = MaterialTheme.typography.bodyLarge,
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // as bolinhas encolhem se não couberem, com folga mínima entre elas
            val dotSize = minOf(DOT_SIZE, (maxWidth - MIN_DOT_GAP * (dotCount - 1)) / dotCount)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                dots(dotSize)
            }
        }
    }
}

@Composable
private fun ColorDot(
    color: Color,
    name: String,
    size: Dp,
    selected: Boolean,
    borderWidth: Int,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .then(if (borderWidth > 0) Modifier.border(borderWidth.dp, borderColor, CircleShape) else Modifier)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = name },
    ) {
        content()
    }
}
