/* Regras para juntar as mudanças dos outros aparelhos. Função pura, sem Android. */
package ch.abwesend.privatecontacts.domain.service.sync

import ch.abwesend.privatecontacts.domain.model.contactdata.ContactDataCategory
import ch.abwesend.privatecontacts.domain.model.sync.SyncContact
import ch.abwesend.privatecontacts.domain.model.sync.SyncDeletion
import ch.abwesend.privatecontacts.domain.model.sync.SyncPlan
import ch.abwesend.privatecontacts.domain.model.sync.SyncSnapshot

object ContactSyncMerger {
    private class Record(val timestamp: Long, val contact: SyncContact?)

    fun merge(local: SyncSnapshot, remotes: List<SyncSnapshot>, now: Long): SyncPlan {
        val remoteRecords = newestRecords(remotes)
        val localContacts = local.contacts.associateBy { it.id }
        val localDeletions = local.deletions.associate { it.id to it.deletedAt }
        val upserts = mutableListOf<SyncContact>()
        val deletions = mutableListOf<SyncDeletion>()
        val matchedTwins = mutableSetOf<String>()

        remoteRecords.forEach { (id, remoteRecord) ->
            val localContact = localContacts[id]
            val localDeletion = localDeletions[id]
            val remoteContact = remoteRecord.contact

            if (remoteContact == null) {
                val deletesContact = localContact != null && remoteRecord.timestamp >= localContact.modifiedAt
                val isNewDeletion = localContact == null &&
                    (localDeletion == null || localDeletion < remoteRecord.timestamp)
                if (deletesContact || isNewDeletion) {
                    deletions.add(SyncDeletion(id, remoteRecord.timestamp))
                }
            } else if (localContact == null && localDeletion == null) {
                // o mesmo contato pode ter sido criado separadamente nos dois aparelhos
                val sameContact = local.contacts.firstOrNull {
                    it.id !in remoteRecords && it.id !in matchedTwins && it.isSameAs(remoteContact)
                }
                if (sameContact == null) {
                    upserts.add(remoteContact)
                } else {
                    matchedTwins.add(sameContact.id)
                    // os dois aparelhos ficam com o menor ID
                    if (id < sameContact.id) {
                        upserts.add(remoteContact)
                        deletions.add(SyncDeletion(sameContact.id, now))
                    }
                }
            } else {
                val localTimestamp = maxOf(localContact?.modifiedAt ?: 0, localDeletion ?: 0)
                if (remoteRecord.timestamp > localTimestamp) {
                    upserts.add(remoteContact)
                }
            }
        }

        return SyncPlan(upserts = upserts, deletions = deletions)
    }

    /** por ID, o registro mais novo; no empate, a exclusão ganha */
    private fun newestRecords(remotes: List<SyncSnapshot>): Map<String, Record> {
        val newestById = mutableMapOf<String, Record>()
        remotes.forEach { snapshot ->
            snapshot.contacts.forEach { contact ->
                val current = newestById[contact.id]
                if (current == null || contact.modifiedAt > current.timestamp) {
                    newestById[contact.id] = Record(contact.modifiedAt, contact)
                }
            }
            snapshot.deletions.forEach { deletion ->
                val current = newestById[deletion.id]
                if (current == null || deletion.deletedAt >= current.timestamp) {
                    newestById[deletion.id] = Record(deletion.deletedAt, null)
                }
            }
        }
        return newestById
    }

    /** só une contatos com nome e dados idênticos, para nunca perder informação */
    private fun SyncContact.isSameAs(other: SyncContact): Boolean =
        firstName == other.firstName &&
            middleName == other.middleName &&
            lastName == other.lastName &&
            nickname == other.nickname &&
            namePrefix == other.namePrefix &&
            nameSuffix == other.nameSuffix &&
            notes == other.notes &&
            isBlocked == other.isBlocked &&
            imageBase64 == other.imageBase64 &&
            groups.map { it.name }.toSet() == other.groups.map { it.name }.toSet() &&
            comparableData() == other.comparableData()

    /** o mesmo telefone pode estar escrito com ou sem espaços e traços */
    private fun SyncContact.comparableData(): Set<Pair<String, String>> = data.map { entry ->
        val value = if (entry.category == ContactDataCategory.PHONE_NUMBER.name) {
            entry.valueRaw.filter { it.isDigit() || it == '+' }
        } else {
            entry.valueRaw
        }
        entry.category to value
    }.toSet()
}
