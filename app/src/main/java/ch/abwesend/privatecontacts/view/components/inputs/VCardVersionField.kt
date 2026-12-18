package ch.abwesend.privatecontacts.view.components.inputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.importexport.VCardVersion
import ch.abwesend.privatecontacts.view.components.inputs.helper.DropDownFieldProvider
import ch.abwesend.privatecontacts.view.model.ResDropDownOption

@Composable
fun VCardVersionField(
    selectedVersion: VCardVersion,
    onValueChanged: (VCardVersion) -> Unit,
) {
    VCardVersionField(
        selectedVersion = selectedVersion,
        onValueChanged = onValueChanged,
        DropDownFieldProvider = { options, selectedOption, onOptionSelected ->
            DropDownField(
                labelRes = R.string.vcard_version_label,
                selectedOption = selectedOption,
                options = options,
                onValueChanged = { onOptionSelected(it) },
            )
        }
    )
}

@Composable
fun VCardVersionField(
    selectedVersion: VCardVersion,
    onValueChanged: (VCardVersion) -> Unit,
    DropDownFieldProvider: VCardVersionDropDownFieldProvider,
) {
    val selectedOption = ResDropDownOption(labelRes = selectedVersion.label, value = selectedVersion)
    val options = VCardVersion.entries.map {
        ResDropDownOption(labelRes = it.label, value = it)
    }

    DropDownFieldProvider(options, selectedOption, onValueChanged)
}

internal typealias VCardVersionDropDownFieldProvider = DropDownFieldProvider<VCardVersion>
