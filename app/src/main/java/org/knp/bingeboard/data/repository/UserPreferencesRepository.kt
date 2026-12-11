package org.knp.bingeboard.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode {
    SYSTEM_DEFAULT,
    LIGHT,
    DARK
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "binge_board_preferences")

// The TVDB API key lives in its own store so backup rules can exclude it
// (res/xml/data_extraction_rules.xml) while ordinary preferences still back up.
private val Context.credentialsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tvdb_credentials")

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val context: Context
) {
    private object PreferencesKeys {
        val THEME_MODE = intPreferencesKey("theme_mode")
        val REGION = stringPreferencesKey("region")
        val LANGUAGE = stringPreferencesKey("language")
        val TIMEZONE = stringPreferencesKey("timezone")
        val TVDB_API_KEY = stringPreferencesKey("tvdb_api_key")
        val USE_TVDB = androidx.datastore.preferences.core.booleanPreferencesKey("use_tvdb")
        val NOTIFICATIONS_ENABLED = androidx.datastore.preferences.core.booleanPreferencesKey("notifications_enabled")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            when (preferences[PreferencesKeys.THEME_MODE]) {
                ThemeMode.LIGHT.ordinal -> ThemeMode.LIGHT
                ThemeMode.DARK.ordinal -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM_DEFAULT
            }
        }

    val region: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.REGION] ?: "IN"
        }

    val language: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.LANGUAGE] ?: "en-US"
        }

    val timezone: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.TIMEZONE] ?: "Asia/Kolkata"
        }

    val tvdbApiKey: Flow<String> = context.credentialsDataStore.data
        .onStart { migrateLegacyTvdbApiKey() }
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.TVDB_API_KEY] ?: ""
        }

    /** Moves a key saved by older versions out of the backed-up preferences store. */
    private suspend fun migrateLegacyTvdbApiKey() {
        val legacy = try {
            context.dataStore.data.first()[PreferencesKeys.TVDB_API_KEY]
        } catch (e: IOException) {
            null
        } ?: return
        context.credentialsDataStore.edit { creds ->
            if (creds[PreferencesKeys.TVDB_API_KEY].isNullOrEmpty()) {
                creds[PreferencesKeys.TVDB_API_KEY] = legacy
            }
        }
        context.dataStore.edit { it.remove(PreferencesKeys.TVDB_API_KEY) }
    }

    val useTvdb: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.USE_TVDB] ?: false
        }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode.ordinal
        }
    }

    suspend fun updateRegion(region: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REGION] = region
        }
    }

    suspend fun updateLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }

    suspend fun updateTimezone(timezone: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TIMEZONE] = timezone
        }
    }

    suspend fun updateTvdbApiKey(apiKey: String) {
        context.credentialsDataStore.edit { preferences ->
            preferences[PreferencesKeys.TVDB_API_KEY] = apiKey.trim()
        }
    }

    suspend fun updateUseTvdb(useTvdb: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_TVDB] = useTvdb
        }
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
        }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
