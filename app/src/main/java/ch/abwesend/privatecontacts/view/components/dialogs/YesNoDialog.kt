/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.annotation.StringRes
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.R

@Composable
fun YesNoDialog(
    @StringRes title: Int,
    @StringRes text: Int,
    destructive: Boolean = false,
    onYes: () -> Unit,
    onNo: () -> Unit,
) = YesNoDialog(
    title = title,
    destructive = destructive,
    text = {
        DialogText(
            text = stringResource(id = text),
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    },
    onYes = onYes,
    onNo = onNo,
)

@Composable
fun YesNoDialog(
    @StringRes title: Int,
    text: @Composable () -> Unit,
    yesButtonEnabled: Boolean = true,
    @StringRes yesButtonLabel: Int = R.string.yes,
    @StringRes noButtonLabel: Int = R.string.no,
    destructive: Boolean = false,
    onYes: () -> Unit,
    onNo: () -> Unit,
) {
    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onNo,
        confirmButton = DialogButton(
            label = stringResource(id = yesButtonLabel),
            enabled = yesButtonEnabled,
            destructive = destructive,
            onClick = onYes,
        ),
        dismissButton = DialogButton(label = stringResource(id = noButtonLabel), onClick = onNo),
        content = text,
    )
}
