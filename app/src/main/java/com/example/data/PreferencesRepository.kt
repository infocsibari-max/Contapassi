package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.atelierDataStore: DataStore<Preferences> by preferencesDataStore(name = "atelier_preferences")

data class AppPreferences(
    val soundEnabled: Boolean = true,
    val shimmerEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM
)

class PreferencesRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHIMMER_ENABLED = booleanPreferencesKey("shimmer_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("app_language")
    }

    val preferencesFlow: Flow<AppPreferences> = appContext.atelierDataStore.data.map { prefs ->
        AppPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            shimmerEnabled = prefs[Keys.SHIMMER_ENABLED] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        appContext.atelierDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setShimmerEnabled(enabled: Boolean) {
        appContext.atelierDataStore.edit { it[Keys.SHIMMER_ENABLED] = enabled }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        appContext.atelierDataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.atelierDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }
}
