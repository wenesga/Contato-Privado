/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.settings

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.domain.util.doIf
import ch.abwesend.privatecontacts.view.components.buttons.InfoIconButton
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialogTexts
import ch.abwesend.privatecontacts.view.components.inputs.DropDownComponent
import ch.abwesend.privatecontacts.view.model.DropDownOption
import ch.abwesend.privatecontacts.view.util.disabledContentColor
import ch.abwesend.privatecontacts.view.util.normalContentColor
import com.wenes.tema.textoDestaque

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
        @StringRes infoPopupText: Int? = null,
        hideInfoPopup: Boolean = false,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        var showInfoPopup: Boolean by remember { mutableStateOf(false) }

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
                infoPopupText?.takeIf { !hideInfoPopup }?.let {
                    InfoIconButton { showInfoPopup = true }
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(durationMillis = 320)),
            ) {
                Column(content = content)
            }
        }

        if (showInfoPopup && infoPopupText != null) {
            OkDialog(
                title = titleRes,
                text = infoPopupText,
            ) { showInfoPopup = false }
        }
    }

    @Composable
    fun SettingsCheckbox(
        @StringRes label: Int,
        @StringRes description: Int?,
        value: Boolean,
        enabled: Boolean = true,
        infoDialogTexts: OkDialogTexts? = null,
        onValueChanged: (Boolean) -> Unit,
    ) {
        val textColor = if (enabled) normalContentColor() else disabledContentColor()
        var showInfoDialog: Boolean by remember { mutableStateOf(false) }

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

            if (infoDialogTexts != null) {
                InfoIconButton { showInfoDialog = true }
            }

            Switch(
                checked = value,
                enabled = enabled,
                onCheckedChange = onValueChanged,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        if (infoDialogTexts != null && showInfoDialog) {
            OkDialog(texts = infoDialogTexts) { showInfoDialog = false }
        }
    }

    @Composable
    fun <T> SettingsDropDown(
        @StringRes label: Int,
        @StringRes description: Int?,
        value: T,
        options: List<DropDownOption<T>>,
        enabled: Boolean = true,
        trailingContent: (@Composable () -> Unit)? = null,
        onValueChanged: (T) -> Unit,
    ) {
        val selectedOption = remember(value) { options.find { it.value == value } }
        val textColor = if (enabled) normalContentColor() else disabledContentColor()

        DropDownComponent(options = options, enabled = enabled, onValueChanged = onValueChanged) { _, modifier ->
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = modifier
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .weight(1f)
                ) {
                    SettingsLabel(labelRes = label, textColor = textColor)
                    selectedOption?.let {
                        Text(
                            text = it.getLabel(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (enabled) textoDestaque() else textColor,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    description?.let { SettingsDescription(descriptionRes = it, textColor = textColor) }
                }
                trailingContent?.invoke()
                if (enabled) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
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
