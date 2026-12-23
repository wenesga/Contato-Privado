/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.compose.foundation.layout.heightIn
import com.wenes.tema.CartaoPadrao
import ch.abwesend.privatecontacts.view.components.inputs.DropDownField
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.domain.util.doIf
import ch.abwesend.privatecontacts.view.model.DropDownOption
import ch.abwesend.privatecontacts.view.util.disabledContentColor
import ch.abwesend.privatecontacts.view.util.normalContentColor

object SettingsComponents {
    @Composable
    fun SettingsCategorySpacer() = Spacer(modifier = Modifier.height(20.dp))

    @Composable
    fun SettingsEntryDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    /** for content which is not a standard settings-entry */
    @Composable
    fun SettingsPadding(content: @Composable ColumnScope.() -> Unit) =
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), content = content)

    /** the title stands above the card containing the entries */
    @Composable
    fun SettingsCategory(
        @StringRes titleRes: Int,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, bottom = 8.dp),
            ) {
                Text(
                    text = stringResource(id = titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            CartaoPadrao(
                modifier = Modifier.fillMaxWidth(),
                depois = Modifier.animateContentSize(animationSpec = tween(durationMillis = 320)),
            ) {
                Column(content = content)
            }
        }
    }

    /** linha que abre um diálogo */
    @Composable
    fun SettingsAction(label: String, summary: String? = null, onClick: () -> Unit) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            summary?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    @Composable
    fun SettingsCheckbox(
        @StringRes label: Int,
        @StringRes description: Int?,
        value: Boolean,
        enabled: Boolean = true,
        onValueChanged: (Boolean) -> Unit,
    ) {
        val textColor = if (enabled) normalContentColor() else disabledContentColor()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .doIf(enabled) { it.clickable { onValueChanged(!value) } }
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SettingsLabel(labelRes = label, textColor = textColor)
                description?.let { SettingsDescription(descriptionRes = it, textColor = textColor) }
            }

            Switch(
                checked = value,
                enabled = enabled,
                onCheckedChange = onValueChanged,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }

    @Composable
    fun <T> SettingsDropDown(
        @StringRes label: Int,
        @StringRes description: Int?,
        value: T,
        options: List<DropDownOption<T>>,
        enabled: Boolean = true,
        onValueChanged: (T) -> Unit,
    ) {
        val textColor = if (enabled) normalContentColor() else disabledContentColor()

        // caixa de seleção igual à dos formulários (Importar como): seta para baixo e lista suspensa
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            DropDownField(
                labelRes = label,
                value = value,
                options = options,
                enabled = enabled,
                onValueChanged = onValueChanged,
            )
            description?.let {
                Spacer(modifier = Modifier.height(4.dp))
                SettingsDescription(descriptionRes = it, textColor = textColor)
            }
        }
    }

    @Composable
    fun SettingsLabel(
        @StringRes labelRes: Int,
        modifier: Modifier = Modifier,
        textColor: Color = normalContentColor(),
    ) {
        Text(
            text = stringResource(id = labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier,
            color = textColor,
        )
    }

    @Composable
    private fun SettingsDescription(
        @StringRes descriptionRes: Int,
        modifier: Modifier = Modifier,
        textColor: Color = normalContentColor(),
    ) {
        Text(
            text = stringResource(id = descriptionRes),
            style = MaterialTheme.typography.bodyMedium,
            color = if (textColor == normalContentColor()) MaterialTheme.colorScheme.onSurfaceVariant else textColor,
            modifier = modifier,
        )
    }
}
