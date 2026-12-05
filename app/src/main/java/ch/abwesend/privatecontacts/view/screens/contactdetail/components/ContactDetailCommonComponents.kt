/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactdetail.components

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.domain.model.contact.IContact
import ch.abwesend.privatecontacts.domain.model.contactdata.ContactData
import ch.abwesend.privatecontacts.view.components.CustomCard
import ch.abwesend.privatecontacts.view.model.config.IconButtonConfigGeneric
import ch.abwesend.privatecontacts.view.util.AsIconButton
import ch.abwesend.privatecontacts.view.util.contactDataForDisplay
import ch.abwesend.privatecontacts.view.util.getTitle
import ch.abwesend.privatecontacts.view.util.longClickForCopyToClipboard

@ExperimentalFoundationApi
object ContactDetailCommonComponents {
    @Composable
    fun ContactSection(
        @StringRes title: Int,
        content: @Composable () -> Unit,
    ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            Text(
                text = stringResource(id = title),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 24.dp, bottom = 2.dp),
            )
            CustomCard(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }

    @Composable
    fun ContactSectionDivider() {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }

    @Composable
    inline fun <reified T : ContactData> ContactDataCategory(
        contact: IContact,
        @StringRes title: Int,
        secondaryActionConfigs: List<IconButtonConfigGeneric<T>> = emptyList(),
        noinline factory: (sortOrder: Int) -> T,
        noinline primaryAction: (T) -> Unit,
    ) {
        val data = contact.contactDataForDisplay(addEmptyElement = false, factory = factory)

        if (data.isNotEmpty()) {
            ContactSection(title = title) {
                data.forEachIndexed { index, element ->
                    if (index > 0) {
                        ContactSectionDivider()
                    }
                    ContactDataRow(
                        primaryText = element.displayValue,
                        secondaryText = element.type.getTitle(),
                        textToCopy = element.displayValue,
                        onClick = { primaryAction(element) },
                    ) {
                        secondaryActionConfigs.forEach { it.AsIconButton(element) }
                    }
                }
            }
        }
    }

    @Composable
    fun ContactDataRow(
        primaryText: String,
        textToCopy: String,
        secondaryText: String? = null,
        onClick: () -> Unit = {},
        actions: @Composable () -> Unit = {},
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .longClickForCopyToClipboard(textToCopy = textToCopy, onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Column(modifier = Modifier.weight(1.0f).padding(end = 12.dp)) {
                Text(text = primaryText, style = MaterialTheme.typography.bodyLarge)
                secondaryText?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            actions()
        }
    }
}
