/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.annotation.StringRes
import ch.abwesend.privatecontacts.view.components.inputs.AppTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.R

@Composable
fun EditTextDialog(
    @StringRes title: Int,
    @StringRes label: Int,
    initialValue: String = "",
    saveButtonEnabled: Boolean = true,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var value: String by remember { mutableStateOf(initialValue) }
    val focusRequester = remember { FocusRequester() }

    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onCancel,
        confirmButton = DialogButton(label = stringResource(id = R.string.ok), enabled = saveButtonEnabled) {
            onSave(value)
        },
        dismissButton = DialogButton(label = stringResource(id = R.string.cancel), onClick = onCancel),
    ) {
        AppTextField(
            label = { Text(stringResource(id = label)) },
            value = value,
            onValueChange = { newValue -> value = newValue },
            modifier = Modifier.focusRequester(focusRequester)
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }
}
