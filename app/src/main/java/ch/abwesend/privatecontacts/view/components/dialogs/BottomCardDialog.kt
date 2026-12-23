/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.components.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val SCRIM_ALPHA = 0.5f
private const val REOPEN_AFTER_MS = 500L

data class DialogButton(
    val label: String,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/** The standard dialog of the app: a card sliding in from the bottom */
@Composable
fun BottomCardDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmButton: DialogButton? = null,
    dismissButton: DialogButton? = null,
    dismissible: Boolean = true,
    content: @Composable () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val screenHeight = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val sheet = remember { SheetState(screenHeight) }
    LaunchedEffect(Unit) { sheet.enter() }

    fun animateOut(afterwards: () -> Unit) {
        coroutineScope.launch {
            sheet.leave()
            afterwards()
            delay(REOPEN_AFTER_MS)
            sheet.enter() // only reached if the caller keeps the dialog open
        }
    }

    fun dismiss() {
        if (dismissible) {
            animateOut { currentOnDismiss() }
        }
    }

    Dialog(
        onDismissRequest = ::dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // the scrim is drawn by the app itself: without this, the one of the system would come on top
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { dialogWindow?.setDimAmount(0f) }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind { drawRect(Color.Black.copy(alpha = SCRIM_ALPHA * sheet.visibleFraction)) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = ::dismiss,
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { sheet.height = it.height.toFloat().coerceAtLeast(1f) }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(12.dp)
                    .swipeDownToDismiss(sheet, enabled = dismissible, onDismiss = ::dismiss)
                    .offset { IntOffset(0, sheet.offset.roundToInt()) },
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        // clicks on the card must not reach the scrim
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {},
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                        )
                        Box(
                            contentAlignment = Alignment.TopCenter,
                            modifier = Modifier
                                .weight(weight = 1f, fill = false)
                                .fillMaxWidth(),
                        ) {
                            content()
                        }
                        if (confirmButton != null || dismissButton != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
                            ) {
                                dismissButton?.let { button ->
                                    DialogActionButton(
                                        button = button,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        onClick = { animateOut(button.onClick) },
                                    )
                                }
                                confirmButton?.let { button ->
                                    DialogActionButton(
                                        button = button,
                                        filled = true,
                                        color = if (button.destructive) MaterialTheme.colorScheme.onError
                                        else MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.weight(1f),
                                        onClick = button.onClick,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Centered supporting text of a dialog */
@Composable
fun DialogText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun DialogActionButton(
    button: DialogButton,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
) {
    Surface(
        onClick = onClick,
        enabled = button.enabled,
        shape = RoundedCornerShape(12.dp),
        color = when {
            !filled -> MaterialTheme.colorScheme.surfaceContainerHighest
            button.destructive -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.primary
        }.let { fill -> if (button.enabled) fill else fill.copy(alpha = 0.38f) },
        modifier = modifier.height(52.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = button.label,
                style = MaterialTheme.typography.titleMedium,
                color = if (button.enabled) color else color.copy(alpha = 0.38f),
                maxLines = 1,
            )
        }
    }
}
