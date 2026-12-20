/* Preferências da sincronização deste aparelho (ligada, última vez, identificador). */
package ch.abwesend.privatecontacts.infrastructure.sync

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import ch.abwesend.privatecontacts.domain.repository.ISyncPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

class SyncPreferences(context: Context) : ISyncPreferences {
    private val preferences = context.getSharedPreferences("contact_sync", Context.MODE_PRIVATE)

    override var enabled: Boolean
        get() = preferences.getBoolean("enabled", false)
        set(value) = preferences.edit { putBoolean("enabled", value) }

    override var lastSyncAt: Long
        get() = preferences.getLong("lastSyncAt", 0)
        set(value) = preferences.edit { putLong("lastSyncAt", value) }

    override var lastSyncFailed: Boolean
        get() = preferences.getBoolean("lastSyncFailed", false)
        set(value) = preferences.edit { putBoolean("lastSyncFailed", value) }

    override fun observeChanges(): Flow<Unit> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(Unit) }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    override val deviceId: String
        get() = preferences.getString("deviceId", null)
            ?: UUID.randomUUID().toString().also { preferences.edit { putString("deviceId", it) } }
}
