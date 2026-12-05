/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.inputs.DoNotShowAgainCheckbox

@Composable
fun YesNoNeverDialog(
    @StringRes title: Int,
    @StringRes text: Int,
    @StringRes secondaryTextBlock: Int?,
    onYes: () -> Unit,
    onNo: (doNotShowAgain: Boolean) -> Unit,
) {
    var doNotShowAgainState by remember { mutableStateOf(false) }

    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = { onNo(doNotShowAgainState) },
        confirmButton = DialogButton(label = stringResource(id = R.string.yes), onClick = onYes),
        dismissButton = DialogButton(label = stringResource(id = R.string.no)) { onNo(doNotShowAgainState) },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            DialogText(text = stringResource(id = text))
            secondaryTextBlock?.let {
                DialogText(text = stringResource(id = it), modifier = Modifier.padding(top = 10.dp))
            }
            DoNotShowAgainCheckbox(checked = doNotShowAgainState) {
                doNotShowAgainState = it
            }
        }
    }
}
