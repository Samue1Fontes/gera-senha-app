package com.senhafacil.app.domain.repository

import com.senhafacil.app.domain.model.ThemeMode

/**
 * Minimal persistence contract for storing the user's preferred [ThemeMode].
 */
interface ThemePreferenceRepository {
    fun getThemeMode(): ThemeMode
    fun setThemeMode(mode: ThemeMode)
}
