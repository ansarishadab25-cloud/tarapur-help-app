package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.tarapurSettingsDataStore by preferencesDataStore(name = "tarapur_user_settings")

class ThemePreferences(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")

    val isDarkModeFlow: Flow<Boolean> = context.applicationContext.tarapurSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[darkModeKey] ?: false
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.applicationContext.tarapurSettingsDataStore.edit { preferences ->
            preferences[darkModeKey] = enabled
        }
    }
}
