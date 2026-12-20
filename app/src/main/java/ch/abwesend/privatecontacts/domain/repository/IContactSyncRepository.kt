/* Acesso aos contatos secretos e às preferências da sincronização. */
package ch.abwesend.privatecontacts.domain.repository

import ch.abwesend.privatecontacts.domain.model.sync.SyncPlan
import ch.abwesend.privatecontacts.domain.model.sync.SyncSnapshot
import kotlinx.coroutines.flow.Flow

interface IContactSyncRepository {
    suspend fun loadSnapshot(): SyncSnapshot
    suspend fun apply(plan: SyncPlan)
}

interface ISyncPreferences {
    var enabled: Boolean
    var lastSyncAt: Long
    var lastSyncFailed: Boolean
    val deviceId: String

    /** emits whenever one of the values changes */
    fun observeChanges(): Flow<Unit>
}
