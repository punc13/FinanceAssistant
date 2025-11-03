package com.finance.android.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    companion object {
        val API_URL = stringPreferencesKey("api_url")
        val USER_ID = stringPreferencesKey("user_id")
    }

    val apiUrl: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[API_URL] ?: "http://10.0.2.2:8080"
        }

    val userId: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[USER_ID] ?: "1"
        }

    suspend fun saveApiUrl(apiUrl: String) {
        dataStore.edit { preferences ->
            preferences[API_URL] = apiUrl
        }
    }

    suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[USER_ID] = userId
        }
    }
}