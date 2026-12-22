package com.senhafacil.app.domain.generator

import com.senhafacil.app.domain.model.PasswordConfig
import com.senhafacil.app.domain.model.PasswordOption
import java.security.SecureRandom

/**
 * Contract for password generation, allowing easy substitution in unit tests.
 */
fun interface PasswordGenerator {
    fun generate(config: PasswordConfig): String
}

/**
 * Cryptographically strong password generator backed by [SecureRandom].
 *
 * Guarantees:
 * - Output length matches [PasswordConfig.length] exactly.
 * - Every character belongs strictly to [PasswordOption.charset].
 * - Mixed modes include at least one character from each category, shuffled
 *   uniformly with Fisher-Yates using [SecureRandom].
 */
class SecurePasswordGenerator(
    private val secureRandom: SecureRandom = SecureRandom()
) : PasswordGenerator {

    override fun generate(config: PasswordConfig): String {
        val option = config.option
        val targetLength = config.length
        val characters = CharArray(targetLength)
        var index = 0

        // Ensure every category of the selected mode is represented at least once.
        option.requiredGroups.forEach { group ->
            if (index < targetLength) {
                characters[index++] = group.randomChar()
            }
        }

        // Fill remaining positions uniformly from the full allowed charset.
        while (index < targetLength) {
            characters[index++] = option.charset.randomChar()
        }

        // Fisher-Yates shuffle to avoid predictable category positions.
        shuffleSecurely(characters)

        return String(characters)
    }

    private fun String.randomChar(): Char = this[secureRandom.nextInt(length)]

    private fun shuffleSecurely(chars: CharArray) {
        for (i in chars.lastIndex downTo 1) {
            val swapIndex = secureRandom.nextInt(i + 1)
            val temp = chars[i]
            chars[i] = chars[swapIndex]
            chars[swapIndex] = temp
        }
    }
}
