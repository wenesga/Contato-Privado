/*
 * Botão de sincronizar do topo da lista: a nuvem mostra a situação; um toque sincroniza.
 * Com a sincronização desligada fica só o botão de atualizar a lista.
 */
package ch.abwesend.privatecontacts.view.screens.contactlist

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.buttons.RefreshIconButton

@Composable
fun SyncIndicator(viewModel: ContactListViewModel) {
    val context = LocalContext.current.applicationContext
    val initialStatus = remember { viewModel.currentSyncStatus() }
    val status = viewModel.syncStatus.collectAsStateWithLifecycle(initialValue = initialStatus).value
    val failedText = stringResource(id = R.string.sync_button_failed)
    val refresh = {
        viewModel.refreshContacts { Toast.makeText(context, failedText, Toast.LENGTH_SHORT).show() }
    }

    if (!status.enabled) {
        RefreshIconButton(spinning = viewModel.isRefreshing.value, onClick = refresh)
    } else {
        val running = status.running || viewModel.isRefreshing.value
        val failed = status.failed && !running
        val description = stringResource(
            id = if (running) R.string.sync_button_running else R.string.sync_button_description
        )

        IconButton(
            onClick = refresh,
            enabled = !running,
            modifier = Modifier.semantics { contentDescription = description },
        ) {
            val angle = if (running) spinningAngle() else 0f
            Icon(
                imageVector = when {
                    running -> Icons.Outlined.Sync
                    failed -> Icons.Outlined.CloudOff
                    else -> Icons.Outlined.CloudDone
                },
                contentDescription = null,
                tint = if (failed) MaterialTheme.colorScheme.error else LocalContentColor.current,
                modifier = Modifier.graphicsLayer { rotationZ = angle },
            )
        }
    }
}

@Composable
private fun spinningAngle(): Float {
    val transition = rememberInfiniteTransition(label = "sync")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = LinearEasing)),
        label = "syncAngle",
    ).value
}
