/* Agenda a sincronização: uma vez agora e a cada hora. */
package ch.abwesend.privatecontacts.infrastructure.sync

import android.content.ContentResolver
import android.content.Context
import android.os.Bundle
import android.provider.ContactsContract
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import ch.abwesend.privatecontacts.domain.repository.ISyncPreferences
import ch.abwesend.privatecontacts.domain.service.interfaces.ISyncScheduler
import ch.abwesend.privatecontacts.domain.util.injectAnywhere
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SyncScheduler(private val context: Context) : ISyncScheduler {
    private companion object {
        const val DELAY_AFTER_CHANGE_MS = 3_000L
        val lock = Any()
        val scope = CoroutineScope(SupervisorJob())
        var pendingSync: Job? = null
    }

    private val preferences: ISyncPreferences by injectAnywhere()
    private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    override fun syncSoon() {
        if (preferences.enabled) {
            val request = OneTimeWorkRequestBuilder<ContactSyncWorker>().setConstraints(constraints).build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("contact_sync_once", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
        }
    }

    override fun syncAfterChange() {
        synchronized(lock) {
            pendingSync?.cancel()
            pendingSync = scope.launch {
                delay(DELAY_AFTER_CHANGE_MS)
                syncSoon()
            }
        }
    }

    override fun requestAccountContactsSync() {
        val extras = Bundle().apply {
            putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true)
            putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true)
        }
        // conta nula: todas as contas que sincronizam contatos
        ContentResolver.requestSync(null, ContactsContract.AUTHORITY, extras)
    }

    override fun updatePeriodicSync() {
        val workManager = WorkManager.getInstance(context)
        if (preferences.enabled) {
            val request = PeriodicWorkRequestBuilder<ContactSyncWorker>(1, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork("contact_sync_periodic", ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork("contact_sync_periodic")
        }
    }
}
