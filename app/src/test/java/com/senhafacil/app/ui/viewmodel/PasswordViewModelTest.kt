package com.senhafacil.app.ui.viewmodel

import com.senhafacil.app.domain.generator.PasswordGenerator
import com.senhafacil.app.domain.model.PasswordConfig
import com.senhafacil.app.domain.model.PasswordOption
import com.senhafacil.app.domain.model.ThemeMode
import com.senhafacil.app.domain.repository.ThemePreferenceRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordViewModelTest {

    private class FakePasswordGenerator : PasswordGenerator {
        var callCount = 0
        override fun generate(config: PasswordConfig): String {
            callCount++
            return "${config.option.name.first()}_${config.length}_$callCount"
        }
    }

    private class FakeThemeRepository(
        var savedMode: ThemeMode = ThemeMode.SYSTEM
    ) : ThemePreferenceRepository {
        override fun getThemeMode(): ThemeMode = savedMode
        override fun setThemeMode(mode: ThemeMode) {
            savedMode = mode
        }
    }

    @Test
    fun `initial state uses default config persisted theme and generates password immediately`() {
        val fakeGenerator = FakePasswordGenerator()
        val fakeThemeRepo = FakeThemeRepository(savedMode = ThemeMode.DARK)
        val viewModel = PasswordViewModel(
            passwordGenerator = fakeGenerator,
            themeRepository = fakeThemeRepo
        )
        val state = viewModel.uiState.value

        assertEquals(PasswordConfig.DEFAULT_OPTION, state.selectedOption)
        assertEquals(PasswordConfig.DEFAULT_LENGTH, state.length)
        assertEquals("C_8_1", state.generatedPassword)
        assertEquals(ThemeMode.DARK, state.themeMode)
        assertFalse(state.isCopied)
    }

    @Test
    fun `selecting a new option updates mode regenerates password and resets copied flag`() {
        val viewModel = PasswordViewModel(passwordGenerator = FakePasswordGenerator())
        viewModel.markCopied()

        viewModel.selectOption(PasswordOption.NUMBERS_ONLY)
        val state = viewModel.uiState.value

        assertEquals(PasswordOption.NUMBERS_ONLY, state.selectedOption)
        assertEquals("N_8_2", state.generatedPassword)
        assertFalse(state.isCopied)
    }

    @Test
    fun `updating length clamps within allowed bounds and regenerates password`() {
        val viewModel = PasswordViewModel(passwordGenerator = FakePasswordGenerator())

        viewModel.updateLength(25)
        assertEquals(PasswordConfig.MAX_LENGTH, viewModel.uiState.value.length)
        assertEquals("C_16_2", viewModel.uiState.value.generatedPassword)

        viewModel.updateLength(1)
        assertEquals(PasswordConfig.MIN_LENGTH, viewModel.uiState.value.length)
        assertEquals("C_4_3", viewModel.uiState.value.generatedPassword)
    }

    @Test
    fun `generatePassword creates a fresh password and clears copied feedback`() {
        val viewModel = PasswordViewModel(passwordGenerator = FakePasswordGenerator())
        viewModel.markCopied()
        assertTrue(viewModel.uiState.value.isCopied)

        viewModel.generatePassword()
        assertEquals("C_8_2", viewModel.uiState.value.generatedPassword)
        assertFalse(viewModel.uiState.value.isCopied)
    }

    @Test
    fun `clearCopiedFeedback resets copied state`() {
        val viewModel = PasswordViewModel(passwordGenerator = FakePasswordGenerator())
        viewModel.markCopied()
        assertTrue(viewModel.uiState.value.isCopied)

        viewModel.clearCopiedFeedback()
        assertFalse(viewModel.uiState.value.isCopied)
    }

    @Test
    fun `toggleTheme switches opposite to currently visible theme and persists choice`() {
        val fakeThemeRepo = FakeThemeRepository(savedMode = ThemeMode.SYSTEM)
        val viewModel = PasswordViewModel(
            passwordGenerator = FakePasswordGenerator(),
            themeRepository = fakeThemeRepo
        )

        viewModel.toggleTheme(currentlyDark = false)
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertEquals(ThemeMode.DARK, fakeThemeRepo.savedMode)

        viewModel.toggleTheme(currentlyDark = true)
        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)
        assertEquals(ThemeMode.LIGHT, fakeThemeRepo.savedMode)
    }

    @Test
    fun `followSystemTheme restores SYSTEM mode and persists it`() {
        val fakeThemeRepo = FakeThemeRepository(savedMode = ThemeMode.DARK)
        val viewModel = PasswordViewModel(
            passwordGenerator = FakePasswordGenerator(),
            themeRepository = fakeThemeRepo
        )

        viewModel.followSystemTheme()
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
        assertEquals(ThemeMode.SYSTEM, fakeThemeRepo.savedMode)
    }
}
