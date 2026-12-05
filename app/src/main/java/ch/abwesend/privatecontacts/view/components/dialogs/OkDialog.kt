/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.inputs.DoNotShowAgainCheckbox

data class OkDialogTexts(
    @param:StringRes val title: Int,
    @param:StringRes val text: Int,
)

@Composable
fun OkDialog(
    texts: OkDialogTexts,
    @StringRes okButtonLabel: Int = R.string.ok,
    onClose: () -> Unit,
) = OkDialog(title = texts.title, text = texts.text, okButtonLabel = okButtonLabel, onClose = onClose)

@Composable
fun OkDialog(
    @StringRes title: Int,
    @StringRes text: Int,
    @StringRes okButtonLabel: Int = R.string.ok,
    onClose: () -> Unit,
) {
    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onClose,
        confirmButton = DialogButton(label = stringResource(id = okButtonLabel), onClick = onClose),
    ) {
        DialogText(
            text = stringResource(id = text),
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
fun OkDialog(
    @StringRes title: Int,
    onClose: () -> Unit,
    @StringRes okButtonLabel: Int = R.string.ok,
    content: @Composable () -> Unit,
) {
    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onClose,
        confirmButton = DialogButton(label = stringResource(id = okButtonLabel), onClick = onClose),
        content = content,
    )
}

@Composable
fun OkDoNotShowAgainDialog(
    @StringRes title: Int,
    @StringRes text: Int,
    onClose: (doNotShowAgain: Boolean) -> Unit,
) {
    var doNotShowAgain by remember { mutableStateOf(false) }

    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = { onClose(doNotShowAgain) },
        confirmButton = DialogButton(label = stringResource(id = R.string.ok)) { onClose(doNotShowAgain) },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            DialogText(text = stringResource(id = text))
            DoNotShowAgainCheckbox(checked = doNotShowAgain) {
                doNotShowAgain = it
            }
        }
    }
}
