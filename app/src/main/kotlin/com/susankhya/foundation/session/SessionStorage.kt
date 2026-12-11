package com.susankhya.foundation.session

import android.content.Context
import com.susankhya.foundation.session.internal.AndroidKeyStoreCipher

interface SessionStorage {
    suspend fun save(session: StoredSession)
    suspend fun read(): StoredSession?
    suspend fun clear()
}

data class StoredSession(
    val id: String,
    val payload: String,
    val expiresAtEpochMillis: Long? = null
)

class InMemorySessionStorage : SessionStorage {
    private val sessions = linkedMapOf<String, StoredSession>()

    override suspend fun save(session: StoredSession) {
        sessions[session.id] = session
    }

    override suspend fun read(): StoredSession? = sessions.values.lastOrNull()

    override suspend fun clear() {
        sessions.clear()
    }
}

class AndroidKeystoreSessionStorage(
    context: Context,
    prefsName: String = "susankhya_secure_session",
    keyAlias: String = "susankhya_session_key"
) : SessionStorage {
    private val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val cipher = AndroidKeyStoreCipher(keyAlias)

    override suspend fun save(session: StoredSession) {
        prefs.edit().putString(session.id, cipher.encrypt(session.payload)).commit()
    }

    override suspend fun read(): StoredSession? {
        val storedId = prefs.all.keys.firstOrNull() ?: return null
        val storedPayload = prefs.getString(storedId, null) ?: return null
        return try {
            StoredSession(id = storedId, payload = cipher.decrypt(storedPayload))
        } catch (_: Exception) {
            clear()
            null
        }
    }

    override suspend fun clear() {
        prefs.edit().clear().commit()
    }
}
