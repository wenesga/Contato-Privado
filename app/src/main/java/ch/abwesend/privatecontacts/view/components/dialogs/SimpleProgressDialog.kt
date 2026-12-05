/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.LoadingIndicatorFullWidth

/** a dialog showing a loading indicator / spinner */
@Composable
fun SimpleProgressDialog(
    @StringRes title: Int,
    allowRunningInBackground: Boolean,
    onClose: () -> Unit = {},
) {
    val onCloseDialog = if (allowRunningInBackground) onClose else ({ })

    BottomCardDialog(
        title = stringResource(id = title),
        onDismiss = onCloseDialog,
        dismissible = allowRunningInBackground,
        confirmButton = if (allowRunningInBackground) {
            DialogButton(label = stringResource(id = R.string.run_in_background), onClick = onCloseDialog)
        } else null,
    ) {
        LoadingIndicatorFullWidth(loadingIndicatorSize = 50.dp)
    }
}
