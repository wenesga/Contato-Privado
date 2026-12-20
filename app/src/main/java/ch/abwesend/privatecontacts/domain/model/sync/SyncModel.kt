/* Formato do que é sincronizado entre os aparelhos: contatos secretos e exclusões. */
package ch.abwesend.privatecontacts.domain.model.sync

import kotlinx.serialization.Serializable

@Serializable
data class SyncData(
    val id: String,
    val category: String,
    val typeKey: String,
    val typeCustomValue: String?,
    val isMain: Boolean,
    val valueRaw: String,
    val valueFormatted: String,
    val valueForMatching: String,
    val sortOrder: Int,
)

@Serializable
data class SyncGroup(val name: String, val notes: String)

@Serializable
data class SyncContact(
    val id: String,
    val modifiedAt: Long,
    val importId: String?,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val middleName: String,
    val namePrefix: String,
    val nameSuffix: String,
    val notes: String,
    val isBlocked: Boolean,
    val fullTextSearch: String,
    val data: List<SyncData> = emptyList(),
    val groups: List<SyncGroup> = emptyList(),
    val thumbnailUri: String? = null,
    val imageBase64: String? = null,
)

@Serializable
data class SyncDeletion(val id: String, val deletedAt: Long)

@Serializable
data class SyncSnapshot(
    val contacts: List<SyncContact> = emptyList(),
    val deletions: List<SyncDeletion> = emptyList(),
)

/** o que precisa mudar neste aparelho */
data class SyncPlan(
    val upserts: List<SyncContact>,
    val deletions: List<SyncDeletion>,
)

enum class SyncResult { SUCCESS, DISABLED, NO_ACCESS, FAILED }

/** what the sync-button of the contact list shows */
data class SyncStatus(val enabled: Boolean, val running: Boolean, val lastSyncAt: Long, val failed: Boolean)
