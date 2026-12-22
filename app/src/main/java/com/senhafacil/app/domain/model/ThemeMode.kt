package com.senhafacil.app.domain.model

/**
 * User-selectable appearance mode.
 *
 * Defaults to [SYSTEM] so the app follows the device theme automatically until
 * the user explicitly overrides it.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}
