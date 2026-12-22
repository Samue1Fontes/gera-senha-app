package com.senhafacil.app.domain.generator

import com.senhafacil.app.domain.model.CharacterSets
import com.senhafacil.app.domain.model.PasswordConfig
import com.senhafacil.app.domain.model.PasswordOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurePasswordGeneratorTest {

    private val generator = SecurePasswordGenerator()

    @Test
    fun `generates numeric-only passwords matching requested lengths`() {
        verifyModeAcrossAllLengths(PasswordOption.NUMBERS_ONLY)
    }

    @Test
    fun `generates letters-only passwords matching requested lengths`() {
        verifyModeAcrossAllLengths(PasswordOption.LETTERS_ONLY)
    }

    @Test
    fun `generates alphanumeric passwords matching requested lengths`() {
        verifyModeAcrossAllLengths(PasswordOption.ALPHANUMERIC)
    }

    @Test
    fun `generates special-characters-only passwords matching requested lengths`() {
        verifyModeAcrossAllLengths(PasswordOption.SPECIAL_ONLY)
    }

    @Test
    fun `generates complete passwords matching requested lengths`() {
        verifyModeAcrossAllLengths(PasswordOption.COMPLETE)
    }

    @Test
    fun `letters-only mode contains both uppercase and lowercase letters`() {
        repeat(50) {
            val password = generator.generate(
                PasswordConfig(option = PasswordOption.LETTERS_ONLY, length = 8)
            )
            assertTrue("Missing lowercase in $password", password.any { it in CharacterSets.LOWERCASE })
            assertTrue("Missing uppercase in $password", password.any { it in CharacterSets.UPPERCASE })
            assertTrue("Unexpected character in $password", password.all { it in PasswordOption.LETTERS_ONLY.charset })
        }
    }

    @Test
    fun `alphanumeric mode contains letters and digits without special characters`() {
        repeat(50) {
            val password = generator.generate(
                PasswordConfig(option = PasswordOption.ALPHANUMERIC, length = 8)
            )
            assertTrue("Missing lowercase in $password", password.any { it in CharacterSets.LOWERCASE })
            assertTrue("Missing uppercase in $password", password.any { it in CharacterSets.UPPERCASE })
            assertTrue("Missing digit in $password", password.any { it in CharacterSets.DIGITS })
            assertFalse("Unexpected special char in $password", password.any { it in CharacterSets.SPECIAL })
        }
    }

    @Test
    fun `complete mode contains all character categories even at minimum length`() {
        repeat(50) {
            val password = generator.generate(
                PasswordConfig(
                    option = PasswordOption.COMPLETE,
                    length = PasswordConfig.MIN_LENGTH
                )
            )
            assertEquals(PasswordConfig.MIN_LENGTH, password.length)
            assertTrue("Missing lowercase in $password", password.any { it in CharacterSets.LOWERCASE })
            assertTrue("Missing uppercase in $password", password.any { it in CharacterSets.UPPERCASE })
            assertTrue("Missing digit in $password", password.any { it in CharacterSets.DIGITS })
            assertTrue("Missing special char in $password", password.any { it in CharacterSets.SPECIAL })
        }
    }

    @Test
    fun `consecutive generated passwords are not identical across large sample`() {
        val samples = (1..100).map {
            generator.generate(
                PasswordConfig(
                    option = PasswordOption.COMPLETE,
                    length = PasswordConfig.DEFAULT_LENGTH
                )
            )
        }.toSet()

        assertTrue("Expected high uniqueness across 100 generated passwords, got ${samples.size}", samples.size >= 99)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `config rejects length below minimum`() {
        PasswordConfig(length = PasswordConfig.MIN_LENGTH - 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `config rejects length above maximum`() {
        PasswordConfig(length = PasswordConfig.MAX_LENGTH + 1)
    }

    private fun verifyModeAcrossAllLengths(option: PasswordOption) {
        val allowedChars = option.charset.toSet()

        for (length in PasswordConfig.MIN_LENGTH..PasswordConfig.MAX_LENGTH) {
            repeat(30) {
                val config = PasswordConfig(option = option, length = length)
                val password = generator.generate(config)

                assertEquals(
                    "Unexpected length for $option",
                    length,
                    password.length
                )
                assertTrue(
                    "Password '$password' contains character outside allowed set for $option",
                    password.all { it in allowedChars }
                )
            }
        }
    }
}
