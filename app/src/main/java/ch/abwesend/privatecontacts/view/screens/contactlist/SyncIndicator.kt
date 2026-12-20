/*
 * Botão de sincronizar do topo da lista: hora da última vez e a situação; um toque sincroniza.
 * Com a sincronização desligada fica só o botão de atualizar a lista.
 */
package ch.abwesend.privatecontacts.view.screens.contactlist

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.buttons.RefreshIconButton
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeOnly = DateTimeFormatter.ofPattern("HH:mm")
private val dateOnly = DateTimeFormatter.ofPattern("dd/MM")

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
        // de outro dia, a data: só a hora pareceria de hoje
        val lastSync = if (status.lastSyncAt == 0L) "" else {
            val moment = Instant.ofEpochMilli(status.lastSyncAt).atZone(ZoneId.systemDefault())
            moment.format(if (moment.toLocalDate() == LocalDate.now()) timeOnly else dateOnly)
        }
        val description = if (running) stringResource(id = R.string.sync_button_running)
        else stringResource(id = R.string.sync_button_description, lastSync)

        Row(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !running, onClick = refresh)
                .semantics { contentDescription = description }
                .padding(start = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = lastSync, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                val angle = if (running) spinningAngle() else 0f
                Icon(
                    imageVector = when {
                        running -> Icons.Outlined.Sync
                        failed -> Icons.Outlined.CloudOff
                        else -> Icons.Outlined.CloudDone
                    },
                    contentDescription = null,
                    tint = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = angle },
                )
            }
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
