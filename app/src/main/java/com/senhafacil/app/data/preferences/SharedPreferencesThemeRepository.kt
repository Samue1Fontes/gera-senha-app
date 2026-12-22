package com.senhafacil.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.senhafacil.app.domain.model.ThemeMode
import com.senhafacil.app.domain.repository.ThemePreferenceRepository

/**
 * [SharedPreferences]-backed implementation of [ThemePreferenceRepository].
 *
 * Only stores the visual theme preference; never stores any generated password.
 */
class SharedPreferencesThemeRepository(
    context: Context
) : ThemePreferenceRepository {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun getThemeMode(): ThemeMode {
        val rawValue = prefs.getString(KEY_THEME_MODE, null) ?: return ThemeMode.SYSTEM
        return runCatching { ThemeMode.valueOf(rawValue) }.getOrDefault(ThemeMode.SYSTEM)
    }

    override fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "gera_senha_preferences"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
