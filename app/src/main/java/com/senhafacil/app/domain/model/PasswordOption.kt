package com.senhafacil.app.domain.model

/**
 * Character sets available for password generation.
 *
 * Each option defines an explicit allowed [charset] and its logical [requiredGroups]
 * so mixed modes always include at least one character from each category while
 * guaranteeing every generated character belongs strictly to [charset].
 */
enum class PasswordOption(
    val charset: String,
    val requiredGroups: List<String>
) {
    NUMBERS_ONLY(
        charset = CharacterSets.DIGITS,
        requiredGroups = listOf(CharacterSets.DIGITS)
    ),
    LETTERS_ONLY(
        charset = CharacterSets.LOWERCASE + CharacterSets.UPPERCASE,
        requiredGroups = listOf(CharacterSets.LOWERCASE, CharacterSets.UPPERCASE)
    ),
    ALPHANUMERIC(
        charset = CharacterSets.LOWERCASE + CharacterSets.UPPERCASE + CharacterSets.DIGITS,
        requiredGroups = listOf(
            CharacterSets.LOWERCASE,
            CharacterSets.UPPERCASE,
            CharacterSets.DIGITS
        )
    ),
    SPECIAL_ONLY(
        charset = CharacterSets.SPECIAL,
        requiredGroups = listOf(CharacterSets.SPECIAL)
    ),
    COMPLETE(
        charset = CharacterSets.LOWERCASE +
            CharacterSets.UPPERCASE +
            CharacterSets.DIGITS +
            CharacterSets.SPECIAL,
        requiredGroups = listOf(
            CharacterSets.LOWERCASE,
            CharacterSets.UPPERCASE,
            CharacterSets.DIGITS,
            CharacterSets.SPECIAL
        )
    )
}

/**
 * Centralized definitions of supported character groups.
 */
object CharacterSets {
    const val DIGITS = "0123456789"
    const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    const val SPECIAL = "!@#$%^&*()-_=+[]{}|;:,.<>?/"
}
