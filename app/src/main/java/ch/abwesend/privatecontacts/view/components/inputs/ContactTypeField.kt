/*
 * Private Contacts
 * Copyright (c) 2023.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.inputs

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.view.model.ResDropDownOption

@Composable
fun ContactTypeField(
    selectedType: ContactType,
    @StringRes labelRes: Int = R.string.type,
    showExplanation: Boolean = true,
    onValueChanged: (ContactType) -> Unit,
) {
    val selectedOption = ResDropDownOption(labelRes = selectedType.label, value = selectedType)
    val options = ContactType.entries.map {
        ResDropDownOption(labelRes = it.label, value = it)
    }

    Column {
        DropDownField(
            labelRes = labelRes,
            selectedOption = selectedOption,
            options = options,
            onValueChanged = onValueChanged
        )

        if (showExplanation) {
            Text(
                text = stringResource(
                    id = when (selectedType) {
                        ContactType.SECRET -> R.string.secret_contact_explanation
                        ContactType.PUBLIC -> R.string.public_contact_explanation
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
