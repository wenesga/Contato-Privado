/* Lê e grava no banco os contatos secretos no formato da sincronização. */
package ch.abwesend.privatecontacts.infrastructure.sync

import android.util.Base64
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contactdata.ContactDataCategory
import ch.abwesend.privatecontacts.domain.model.contactdata.ContactDataType
import ch.abwesend.privatecontacts.domain.model.sync.SyncContact
import ch.abwesend.privatecontacts.domain.model.sync.SyncData
import ch.abwesend.privatecontacts.domain.model.sync.SyncDeletion
import ch.abwesend.privatecontacts.domain.model.sync.SyncGroup
import ch.abwesend.privatecontacts.domain.model.sync.SyncPlan
import ch.abwesend.privatecontacts.domain.model.sync.SyncSnapshot
import ch.abwesend.privatecontacts.domain.repository.IContactSyncRepository
import ch.abwesend.privatecontacts.infrastructure.repository.RepositoryBase
import ch.abwesend.privatecontacts.infrastructure.room.contact.ContactDeletionEntity
import ch.abwesend.privatecontacts.infrastructure.room.contact.ContactEntity
import ch.abwesend.privatecontacts.infrastructure.room.contactdata.ContactDataEntity
import ch.abwesend.privatecontacts.infrastructure.room.contactdata.ContactDataTypeEntity
import ch.abwesend.privatecontacts.infrastructure.room.contactgroup.ContactGroupEntity
import ch.abwesend.privatecontacts.infrastructure.room.contactgrouprelation.ContactGroupRelationEntity
import ch.abwesend.privatecontacts.infrastructure.room.contactimage.ContactImageEntity
import ch.abwesend.privatecontacts.infrastructure.room.database.AppDatabase
import java.util.UUID

class ContactSyncRepository : RepositoryBase(), IContactSyncRepository {
    override suspend fun loadSnapshot(): SyncSnapshot = withDatabaseTransaction { database ->
        val contacts = database.contactDao().getAll()
            .filter { it.type == ContactType.SECRET }
            .map { database.toSyncContact(it) }
        val aliveIds = contacts.map { it.id }.toSet()
        val deletions = database.contactDeletionDao().getAll()
            .map { SyncDeletion(it.contactId.toString(), it.deletedAt) }
            .filterNot { it.id in aliveIds }

        SyncSnapshot(contacts = contacts, deletions = deletions)
    }

    override suspend fun apply(syncPlan: SyncPlan) {
        syncPlan.upserts.forEach { contact -> withDatabaseTransaction { it.upsert(contact) } }
        syncPlan.deletions.forEach { deletion -> withDatabaseTransaction { it.remove(deletion) } }
    }

    private suspend fun AppDatabase.toSyncContact(entity: ContactEntity): SyncContact {
        val data = contactDataDao().getDataForContact(entity.rawId).map {
            SyncData(
                id = it.id.toString(),
                category = it.category.name,
                typeKey = it.type.key.name,
                typeCustomValue = it.type.customValue,
                isMain = it.isMain,
                valueRaw = it.valueRaw,
                valueFormatted = it.valueFormatted,
                valueForMatching = it.valueForMatching,
                sortOrder = it.sortOrder,
            )
        }
        val groupNames = contactGroupRelationDao().getRelationsForContact(entity.rawId).map { it.contactGroupName }
        val groups = contactGroupDao().getGroups(groupNames).map { SyncGroup(it.name, it.notes) }
        val image = contactImageDao().getImage(entity.rawId)

        return SyncContact(
            id = entity.rawId.toString(),
            modifiedAt = entity.modifiedAt,
            importId = entity.importId?.toString(),
            firstName = entity.firstName,
            lastName = entity.lastName,
            nickname = entity.nickname,
            middleName = entity.middleName,
            namePrefix = entity.namePrefix,
            nameSuffix = entity.nameSuffix,
            notes = entity.notes,
            isBlocked = entity.isBlocked,
            fullTextSearch = entity.fullTextSearch,
            data = data,
            groups = groups,
            thumbnailUri = image?.thumbnailUri,
            imageBase64 = image?.fullImage?.let { Base64.encodeToString(it, Base64.NO_WRAP) },
        )
    }

    /** grava com a data do outro aparelho, para a mesma mudança não voltar */
    private suspend fun AppDatabase.upsert(contact: SyncContact) {
        val contactId = UUID.fromString(contact.id)
        val localContact = contactDao().findById(contactId)

        if (localContact == null || localContact.modifiedAt < contact.modifiedAt) {
            // dados, grupos e foto são apagados junto (cascade)
            contactDao().delete(contactId)
            contactDao().insert(contact.toEntity(contactId))
            contactDataDao().insertAll(contact.data.map { it.toEntity(contactId) })
            contactGroupDao().insertMissing(contact.groups.map { ContactGroupEntity(it.name, it.notes) })
            contactGroupRelationDao().insertAll(
                contact.groups.map { ContactGroupRelationEntity(contactGroupName = it.name, contactId = contactId) }
            )
            if (contact.thumbnailUri != null || contact.imageBase64 != null) {
                val fullImage = contact.imageBase64?.let { Base64.decode(it, Base64.NO_WRAP) }
                contactImageDao().insert(ContactImageEntity(contactId, contact.thumbnailUri, fullImage))
            }
            contactDeletionDao().delete(contactId)
        }
    }

    private suspend fun AppDatabase.remove(deletion: SyncDeletion) {
        val contactId = UUID.fromString(deletion.id)
        val localContact = contactDao().findById(contactId)

        if (localContact == null || localContact.modifiedAt <= deletion.deletedAt) {
            contactDao().delete(contactId)
            contactDeletionDao().insertAll(listOf(ContactDeletionEntity(contactId, deletion.deletedAt)))
        }
    }

    private fun SyncContact.toEntity(contactId: UUID) = ContactEntity(
        rawId = contactId,
        externalContactNo = null,
        importId = importId?.let { UUID.fromString(it) },
        firstName = firstName,
        lastName = lastName,
        nickname = nickname,
        middleName = middleName,
        namePrefix = namePrefix,
        nameSuffix = nameSuffix,
        type = ContactType.SECRET,
        notes = notes,
        isBlocked = isBlocked,
        fullTextSearch = fullTextSearch,
        modifiedAt = modifiedAt,
    )

    private fun SyncData.toEntity(contactId: UUID) = ContactDataEntity(
        id = UUID.fromString(id),
        contactId = contactId,
        category = ContactDataCategory.valueOf(category),
        type = ContactDataTypeEntity(ContactDataType.Key.valueOf(typeKey), typeCustomValue),
        isMain = isMain,
        valueRaw = valueRaw,
        valueFormatted = valueFormatted,
        valueForMatching = valueForMatching,
        sortOrder = sortOrder,
    )
}
