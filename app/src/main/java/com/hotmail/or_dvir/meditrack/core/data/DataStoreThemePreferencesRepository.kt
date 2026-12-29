package com.hotmail.or_dvir.meditrack.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hotmail.or_dvir.meditrack.core.domain.ThemeMode
import com.hotmail.or_dvir.meditrack.core.domain.ThemePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "meditrack_settings",
)

/**
 * Jetpack DataStore implementation of [ThemePreferencesRepository].
 */
class DataStoreThemePreferencesRepository(
    private val context: Context,
) : ThemePreferencesRepository {

    override val themeMode: Flow<ThemeMode> = context.settingsDataStore.data.map { preferences ->
        val stored = preferences[THEME_MODE_KEY]
        ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode.name
        }
    }

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    }
}
