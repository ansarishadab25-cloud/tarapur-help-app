package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.tarapurSettingsDataStore by preferencesDataStore(name = "tarapur_user_settings")

enum class AppThemeMode(val storageKey: String) {
    LIGHT("LIGHT"),
    DARK("DARK"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromKey(key: String?): AppThemeMode {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: LIGHT
        }
    }
}

class ThemePreferences(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val themeModeKey = stringPreferencesKey("app_theme_mode")
    private val dynamicColorKey = booleanPreferencesKey("dynamic_color_enabled")

    val themeModeFlow: Flow<AppThemeMode> = context.applicationContext.tarapurSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val explicit = preferences[themeModeKey]
            if (explicit != null) {
                AppThemeMode.fromKey(explicit)
            } else if (preferences[darkModeKey] == true) {
                AppThemeMode.DARK
            } else {
                AppThemeMode.LIGHT
            }
        }

    val isDarkModeFlow: Flow<Boolean> = themeModeFlow.map { it == AppThemeMode.DARK }

    val dynamicColorFlow: Flow<Boolean> = context.applicationContext.tarapurSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[dynamicColorKey] ?: false
        }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.applicationContext.tarapurSettingsDataStore.edit { preferences ->
            preferences[themeModeKey] = mode.storageKey
            preferences[darkModeKey] = (mode == AppThemeMode.DARK)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        setThemeMode(if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT)
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.applicationContext.tarapurSettingsDataStore.edit { preferences ->
            preferences[dynamicColorKey] = enabled
        }
    }
}
