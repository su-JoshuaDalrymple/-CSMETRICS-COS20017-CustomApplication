package com.example.csmetrics.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_cache_preferences")

class LocalDataStore( private val context: Context ) {

    companion object {
        private val LAST_LOGGED_USER = stringPreferencesKey("last_logged_user")
    }

    val cachedLastUser: Flow<String> = context.dataStore.data
        .map { lPreferences ->
            lPreferences[LAST_LOGGED_USER] ?: ""
        }

    suspend fun setLastUser( aSteamID: String ) {
        if ( aSteamID.isBlank() ) return

        context.dataStore.edit { lPreferences ->
            lPreferences[LAST_LOGGED_USER] = aSteamID.trim()
        }
    }

    suspend fun getLastUser(): String = cachedLastUser.first()

    suspend fun deleteLastUser() {
        context.dataStore.edit { lPreferences ->
            lPreferences[LAST_LOGGED_USER] = ""
        }
    }
}