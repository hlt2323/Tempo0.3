package com.tempo.app.data.session

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

private val Context.sessionStore by preferencesDataStore("tempo_session")

class SessionManager(private val context: Context) {
    private val userIdKey = longPreferencesKey("user_id")
    val userId = context.sessionStore.data.map { it[userIdKey] }
    suspend fun save(userId: Long) { context.sessionStore.edit { it[userIdKey] = userId } }
    suspend fun clear() { context.sessionStore.edit { it.remove(userIdKey) } }
    suspend fun current(): Long? = userId.first()
}
