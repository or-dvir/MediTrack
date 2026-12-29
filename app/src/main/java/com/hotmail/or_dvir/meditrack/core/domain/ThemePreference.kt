package com.hotmail.or_dvir.meditrack.core.domain

import kotlinx.coroutines.flow.Flow

/**
 * Supported app appearance modes persisted locally.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Persists and exposes the user's selected [ThemeMode].
 */
interface ThemePreferencesRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
