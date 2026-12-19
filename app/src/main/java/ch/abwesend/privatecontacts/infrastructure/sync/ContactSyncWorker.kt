/* Sincronização em segundo plano (WorkManager). */
package ch.abwesend.privatecontacts.infrastructure.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.backup.BackupMessage
import ch.abwesend.privatecontacts.domain.model.backup.BackupMessageSeverity
import ch.abwesend.privatecontacts.domain.model.sync.SyncResult
import ch.abwesend.privatecontacts.domain.repository.IBackupMessageRepository
import ch.abwesend.privatecontacts.domain.service.sync.ContactSyncService
import ch.abwesend.privatecontacts.domain.util.injectAnywhere

class ContactSyncWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {
    private val syncService: ContactSyncService by injectAnywhere()
    private val messageRepository: IBackupMessageRepository by injectAnywhere()

    override suspend fun doWork(): Result {
        val syncResult = syncService.synchronize()

        if (syncResult == SyncResult.NO_ACCESS) {
            val message = applicationContext.getString(R.string.sync_error_access)
            messageRepository.addDriveMessage(BackupMessage(text = message, severity = BackupMessageSeverity.ERROR))
        }

        return if (syncResult == SyncResult.FAILED) Result.retry() else Result.success()
    }
}
