/* Registro de contatos apagados, para a exclusão chegar aos outros aparelhos. */
package ch.abwesend.privatecontacts.infrastructure.room.contact

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import java.util.UUID

@Entity
data class ContactDeletionEntity(
    @PrimaryKey val contactId: UUID,
    val deletedAt: Long,
)

@Dao
interface ContactDeletionDao {
    @Query("SELECT * FROM ContactDeletionEntity")
    suspend fun getAll(): List<ContactDeletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(deletions: List<ContactDeletionEntity>)

    @Query("DELETE FROM ContactDeletionEntity WHERE contactId = :contactId")
    suspend fun delete(contactId: UUID)
}
