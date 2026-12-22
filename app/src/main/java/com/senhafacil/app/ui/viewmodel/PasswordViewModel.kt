package com.senhafacil.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.senhafacil.app.domain.generator.PasswordGenerator
import com.senhafacil.app.domain.generator.SecurePasswordGenerator
import com.senhafacil.app.domain.model.PasswordConfig
import com.senhafacil.app.domain.model.PasswordOption
import com.senhafacil.app.domain.model.ThemeMode
import com.senhafacil.app.domain.repository.ThemePreferenceRepository
import com.senhafacil.app.ui.state.PasswordUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Coordinates password generation and theme preference state without exposing
 * implementation details to Compose UI components.
 */
class PasswordViewModel(
    private val passwordGenerator: PasswordGenerator = SecurePasswordGenerator(),
    private val themeRepository: ThemePreferenceRepository = InMemoryThemeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<PasswordUiState> = _uiState.asStateFlow()

    private fun createInitialState(): PasswordUiState {
        val defaultConfig = PasswordConfig()
        return PasswordUiState(
            selectedOption = defaultConfig.option,
            length = defaultConfig.length,
            generatedPassword = passwordGenerator.generate(defaultConfig),
            isCopied = false,
            themeMode = themeRepository.getThemeMode()
        )
    }

    fun selectOption(option: PasswordOption) {
        if (option == _uiState.value.selectedOption) return
        _uiState.update { current ->
            val updatedConfig = PasswordConfig(option = option, length = current.length)
            current.copy(
                selectedOption = option,
                generatedPassword = passwordGenerator.generate(updatedConfig),
                isCopied = false
            )
        }
    }

    fun updateLength(newLength: Int) {
        val clamped = newLength.coerceIn(PasswordConfig.MIN_LENGTH, PasswordConfig.MAX_LENGTH)
        if (clamped == _uiState.value.length) return
        _uiState.update { current ->
            val updatedConfig = PasswordConfig(option = current.selectedOption, length = clamped)
            current.copy(
                length = clamped,
                generatedPassword = passwordGenerator.generate(updatedConfig),
                isCopied = false
            )
        }
    }

    fun generatePassword() {
        _uiState.update { current ->
            current.copy(
                generatedPassword = passwordGenerator.generate(current.toConfig()),
                isCopied = false
            )
        }
    }

    fun markCopied() {
        _uiState.update { it.copy(isCopied = true) }
    }

    fun clearCopiedFeedback() {
        _uiState.update { it.copy(isCopied = false) }
    }

    /**
     * Toggles immediately away from the currently visible theme so the first tap
     * always produces visible feedback, persisting the user's explicit choice.
     */
    fun toggleTheme(currentlyDark: Boolean) {
        val targetMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        themeRepository.setThemeMode(targetMode)
        _uiState.update { it.copy(themeMode = targetMode) }
    }

    /**
     * Restores automatic following of the device's system dark/light theme.
     */
    fun followSystemTheme() {
        themeRepository.setThemeMode(ThemeMode.SYSTEM)
        _uiState.update { it.copy(themeMode = ThemeMode.SYSTEM) }
    }

    private class InMemoryThemeRepository : ThemePreferenceRepository {
        private var mode: ThemeMode = ThemeMode.SYSTEM
        override fun getThemeMode(): ThemeMode = mode
        override fun setThemeMode(mode: ThemeMode) {
            this.mode = mode
        }
    }

    companion object {
        fun provideFactory(
            themeRepository: ThemePreferenceRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PasswordViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return PasswordViewModel(
                    passwordGenerator = SecurePasswordGenerator(),
                    themeRepository = themeRepository
                ) as T
            }
        }
    }
}
