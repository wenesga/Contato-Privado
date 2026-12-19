/* Testes das regras de juntar as mudanças da sincronização. */
package ch.abwesend.privatecontacts.domain.service.sync

import ch.abwesend.privatecontacts.domain.model.sync.SyncContact
import ch.abwesend.privatecontacts.domain.model.sync.SyncData
import ch.abwesend.privatecontacts.domain.model.sync.SyncDeletion
import ch.abwesend.privatecontacts.domain.model.sync.SyncPlan
import ch.abwesend.privatecontacts.domain.model.sync.SyncSnapshot
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ContactSyncMergerTest {
    private fun contact(id: String, modifiedAt: Long, name: String = id) = SyncContact(
        id = id,
        modifiedAt = modifiedAt,
        importId = null,
        firstName = name,
        lastName = "",
        nickname = "",
        middleName = "",
        namePrefix = "",
        nameSuffix = "",
        notes = "",
        isBlocked = false,
        fullTextSearch = "",
    )

    private fun merge(local: SyncSnapshot, vararg remotes: SyncSnapshot): SyncPlan =
        ContactSyncMerger.merge(local, remotes.toList(), now = 1000)

    private fun contacts(vararg contacts: SyncContact) = SyncSnapshot(contacts = contacts.toList())
    private fun deletions(vararg deletions: SyncDeletion) = SyncSnapshot(deletions = deletions.toList())

    @Test
    fun `a contact from the other phone should be added`() {
        val result = merge(SyncSnapshot(), contacts(contact("a", 10)))

        assertThat(result.upserts).containsExactly(contact("a", 10))
        assertThat(result.deletions).isEmpty()
    }

    @Test
    fun `the newest change should win`() {
        val newer = merge(contacts(contact("a", 10)), contacts(contact("a", 20, "new")))
        val older = merge(contacts(contact("a", 30)), contacts(contact("a", 20, "old")))

        assertThat(newer.upserts).containsExactly(contact("a", 20, "new"))
        assertThat(older.upserts).isEmpty()
    }

    @Test
    fun `a deletion on the other phone should delete here`() {
        val result = merge(contacts(contact("a", 10)), deletions(SyncDeletion("a", 20)))

        assertThat(result.deletions).containsExactly(SyncDeletion("a", 20))
    }

    @Test
    fun `an edit newer than the deletion should keep the contact`() {
        val result = merge(contacts(contact("a", 30)), deletions(SyncDeletion("a", 20)))

        assertThat(result.deletions).isEmpty()
    }

    @Test
    fun `a contact deleted here should not come back`() {
        val result = merge(deletions(SyncDeletion("a", 20)), contacts(contact("a", 10)))

        assertThat(result.upserts).isEmpty()
    }

    @Test
    fun `identical contacts with different IDs should become the one with the smaller ID`() {
        val onPhoneWithBiggerId = merge(contacts(contact("b", 10, "x")), contacts(contact("a", 10, "x")))
        val onPhoneWithSmallerId = merge(contacts(contact("a", 10, "x")), contacts(contact("b", 10, "x")))

        assertThat(onPhoneWithBiggerId.upserts).containsExactly(contact("a", 10, "x"))
        assertThat(onPhoneWithBiggerId.deletions).containsExactly(SyncDeletion("b", 1000))
        assertThat(onPhoneWithSmallerId.upserts).isEmpty()
        assertThat(onPhoneWithSmallerId.deletions).isEmpty()
    }

    @Test
    fun `contacts which only differ in the photo should both be kept`() {
        val withPhoto = contact("b", 10, "x").copy(imageBase64 = "photo")

        val result = merge(contacts(withPhoto), contacts(contact("a", 10, "x")))

        assertThat(result.upserts).containsExactly(contact("a", 10, "x"))
        assertThat(result.deletions).isEmpty()
    }

    @Test
    fun `a phone number written differently should still be the same contact`() {
        fun withPhone(id: String, number: String) = contact(id, 10, "x").copy(data = listOf(phone(number)))

        val result = merge(contacts(withPhone("b", "+5563999990000")), contacts(withPhone("a", "+55 63 99999-0000")))

        assertThat(result.upserts).containsExactly(withPhone("a", "+55 63 99999-0000"))
        assertThat(result.deletions).containsExactly(SyncDeletion("b", 1000))
    }

    private fun phone(number: String) = SyncData(
        id = "phone",
        category = "PHONE_NUMBER",
        typeKey = "MOBILE",
        typeCustomValue = null,
        isMain = false,
        valueRaw = number,
        valueFormatted = number,
        valueForMatching = "",
        sortOrder = 0,
    )

    @Test
    fun `different contacts should both be kept`() {
        val result = merge(contacts(contact("b", 10, "x")), contacts(contact("a", 10, "y")))

        assertThat(result.upserts).containsExactly(contact("a", 10, "y"))
        assertThat(result.deletions).isEmpty()
    }
}
