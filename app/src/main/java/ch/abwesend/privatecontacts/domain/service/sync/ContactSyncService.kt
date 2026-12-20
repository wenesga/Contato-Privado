/* Uma rodada de sincronização: lê os arquivos dos outros aparelhos, aplica e envia o deste. */
package ch.abwesend.privatecontacts.domain.service.sync

import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveAuthResult
import ch.abwesend.privatecontacts.domain.model.sync.SyncResult
import ch.abwesend.privatecontacts.domain.model.sync.SyncSnapshot
import ch.abwesend.privatecontacts.domain.model.sync.SyncStatus
import ch.abwesend.privatecontacts.domain.repository.IContactSyncRepository
import ch.abwesend.privatecontacts.domain.repository.ISyncPreferences
import ch.abwesend.privatecontacts.domain.service.interfaces.IGoogleDriveAuthorizationRepository
import ch.abwesend.privatecontacts.domain.service.interfaces.IGoogleDriveRepository
import ch.abwesend.privatecontacts.domain.util.injectAnywhere
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class ContactSyncService {
    private val preferences: ISyncPreferences by injectAnywhere()
    private val repository: IContactSyncRepository by injectAnywhere()
    private val authRepository: IGoogleDriveAuthorizationRepository by injectAnywhere()

    companion object {
        private const val FILE_PREFIX = "sync-"
        private val mutex = Mutex()
        private val running = MutableStateFlow(false) // shared: the worker synchronizes too
        private val json = Json { ignoreUnknownKeys = true }
    }

    fun currentStatus(): SyncStatus = SyncStatus(
        enabled = preferences.enabled,
        running = running.value,
        lastSyncAt = preferences.lastSyncAt,
        failed = preferences.lastSyncFailed,
    )

    fun observeStatus(): Flow<SyncStatus> =
        combine(preferences.observeChanges().onStart { emit(Unit) }, running) { _, _ -> currentStatus() }

    suspend fun synchronize(): SyncResult = mutex.withLock {
        if (!preferences.enabled) {
            SyncResult.DISABLED
        } else {
            running.value = true
            try {
                when (val authorization = authRepository.authorize(forSync = true)) {
                    is GoogleDriveAuthResult.Authorized -> synchronize(authorization.data)
                    else -> SyncResult.NO_ACCESS
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logger.warning("Contact synchronization failed", e)
                SyncResult.FAILED
            } finally {
                running.value = false
            }.also { preferences.lastSyncFailed = it != SyncResult.SUCCESS }
        }
    }

    private suspend fun synchronize(drive: IGoogleDriveRepository): SyncResult {
        val ownFileName = "$FILE_PREFIX${preferences.deviceId}.json"
        val driveFiles = drive.listSyncFiles()
        val otherDevices = driveFiles
            .filter { it.name.startsWith(FILE_PREFIX) && it.name != ownFileName }
            .map { json.decodeFromString(SyncSnapshot.serializer(), drive.readSyncFile(it.id)) }

        val syncPlan = ContactSyncMerger.merge(repository.loadSnapshot(), otherDevices, System.currentTimeMillis())
        repository.apply(syncPlan)
        logger.info("Sync applied: ${syncPlan.upserts.size} contacts changed, ${syncPlan.deletions.size} deleted")

        val ownContent = json.encodeToString(SyncSnapshot.serializer(), repository.loadSnapshot())
        val ownFileId = driveFiles.firstOrNull { it.name == ownFileName }?.id
        drive.writeSyncFile(ownFileId, ownFileName, ownContent)
        preferences.lastSyncAt = System.currentTimeMillis()
        return SyncResult.SUCCESS
    }
}
