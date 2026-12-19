/* Estado e ações da seção "Sincronização". */
package ch.abwesend.privatecontacts.view.screens.importexport.sync

import android.app.PendingIntent
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveAuthResult
import ch.abwesend.privatecontacts.domain.model.result.generic.SuccessResult
import ch.abwesend.privatecontacts.domain.model.sync.SyncResult
import ch.abwesend.privatecontacts.domain.repository.ISyncPreferences
import ch.abwesend.privatecontacts.domain.service.interfaces.IGoogleDriveAuthorizationRepository
import ch.abwesend.privatecontacts.domain.service.interfaces.ISyncScheduler
import ch.abwesend.privatecontacts.domain.service.sync.ContactSyncService
import ch.abwesend.privatecontacts.domain.util.injectAnywhere

class SyncSectionState {
    private val preferences: ISyncPreferences by injectAnywhere()
    private val scheduler: ISyncScheduler by injectAnywhere()
    private val syncService: ContactSyncService by injectAnywhere()
    private val authRepository: IGoogleDriveAuthorizationRepository by injectAnywhere()

    var enabled by mutableStateOf(preferences.enabled)
        private set
    var lastSyncAt by mutableStateOf(preferences.lastSyncAt)
        private set
    var busy by mutableStateOf(false)
        private set
    var consentRequest by mutableStateOf<PendingIntent?>(null)
        private set
    var errorRes by mutableStateOf<Int?>(null)
        private set

    suspend fun setEnabled(value: Boolean) {
        errorRes = null
        if (value) {
            busy = true
            val authorization = runCatching { authRepository.authorize(forSync = true) }.getOrNull()
            busy = false
            when (authorization) {
                is GoogleDriveAuthResult.Authorized -> activate()
                is GoogleDriveAuthResult.ConsentRequired -> consentRequest = authorization.pendingIntent
                else -> errorRes = R.string.sync_error_access
            }
        } else {
            preferences.enabled = false
            enabled = false
            scheduler.updatePeriodicSync()
        }
    }

    suspend fun onConsent(data: Intent?) {
        consentRequest = null
        if (authRepository.authorizeFromIntent(data) is SuccessResult) {
            activate()
        } else {
            errorRes = R.string.sync_error_access
        }
    }

    private suspend fun activate() {
        preferences.enabled = true
        enabled = true
        scheduler.updatePeriodicSync()
        runSynchronization()
    }

    /** Botão "Sincronizar agora": se a permissão venceu, abre de novo a tela do Google. */
    suspend fun synchronizeNow() {
        val result = runSynchronization()
        if (result == SyncResult.NO_ACCESS || result == SyncResult.FAILED) {
            val authorization = runCatching { authRepository.authorize(forSync = true) }.getOrNull()
            if (authorization is GoogleDriveAuthResult.ConsentRequired) {
                consentRequest = authorization.pendingIntent
            }
        }
    }

    private suspend fun runSynchronization(): SyncResult {
        busy = true
        val result = syncService.synchronize()
        errorRes = when (result) {
            SyncResult.SUCCESS, SyncResult.DISABLED -> null
            SyncResult.NO_ACCESS -> R.string.sync_error_access
            SyncResult.FAILED -> R.string.sync_error_failed
        }
        lastSyncAt = preferences.lastSyncAt
        busy = false
        return result
    }
}
