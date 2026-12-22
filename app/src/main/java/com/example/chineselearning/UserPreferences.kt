package com.example.chineselearning

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "user_preferences"
)

class UserPreferences(private val context: Context) {

    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val RUSSIAN_LEVEL = stringPreferencesKey("russian_level")
    }

    val isLoggedIn: Flow<Boolean> =
        context.dataStore.data.map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }

    val userEmail: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[USER_EMAIL] ?: ""
        }

    val russianLevel: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[RUSSIAN_LEVEL] ?: "A1"
        }

    suspend fun saveLogin(email: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_EMAIL] = email
        }
    }

    suspend fun saveRussianLevel(level: String) {
        context.dataStore.edit { preferences ->
            preferences[RUSSIAN_LEVEL] = level
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences.remove(USER_EMAIL)
        }
    }
}