/* Preferências da sincronização deste aparelho (ligada, última vez, identificador). */
package ch.abwesend.privatecontacts.infrastructure.sync

import android.content.Context
import androidx.core.content.edit
import ch.abwesend.privatecontacts.domain.repository.ISyncPreferences
import java.util.UUID

class SyncPreferences(context: Context) : ISyncPreferences {
    private val preferences = context.getSharedPreferences("contact_sync", Context.MODE_PRIVATE)

    override var enabled: Boolean
        get() = preferences.getBoolean("enabled", false)
        set(value) = preferences.edit { putBoolean("enabled", value) }

    override var lastSyncAt: Long
        get() = preferences.getLong("lastSyncAt", 0)
        set(value) = preferences.edit { putLong("lastSyncAt", value) }

    override val deviceId: String
        get() = preferences.getString("deviceId", null)
            ?: UUID.randomUUID().toString().also { preferences.edit { putString("deviceId", it) } }
}
