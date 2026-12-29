package com.example.labpdm.core

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

// small values kept on the phone with DataStore: the login token and the time of the last sync
class AppPreferences(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    val token: Flow<String?> = dataStore.data.map { it[TOKEN] }
    val lastSync: Flow<Long?> = dataStore.data.map { it[LAST_SYNC] }

    suspend fun setToken(value: String?) = set(TOKEN, value)

    suspend fun setLastSync(value: Long?) = set(LAST_SYNC, value)

    private suspend fun <T> set(key: Preferences.Key<T>, value: T?) {
        dataStore.edit { if (value == null) it.remove(key) else it[key] = value }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val LAST_SYNC = longPreferencesKey("last_sync")
    }
}
