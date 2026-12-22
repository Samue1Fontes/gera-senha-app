package com.senhafacil.app.ui.state

import com.senhafacil.app.domain.model.PasswordConfig
import com.senhafacil.app.domain.model.PasswordOption
import com.senhafacil.app.domain.model.ThemeMode

/**
 * Immutable UI state for the single password generator screen.
 */
data class PasswordUiState(
    val selectedOption: PasswordOption = PasswordConfig.DEFAULT_OPTION,
    val length: Int = PasswordConfig.DEFAULT_LENGTH,
    val generatedPassword: String = "",
    val isCopied: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    fun toConfig(): PasswordConfig = PasswordConfig(
        option = selectedOption,
        length = length
    )
}
