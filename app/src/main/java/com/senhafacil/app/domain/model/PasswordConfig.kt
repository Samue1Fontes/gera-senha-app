package com.senhafacil.app.domain.model

/**
 * Immutable configuration representing the parameters for generating a password.
 */
data class PasswordConfig(
    val option: PasswordOption = DEFAULT_OPTION,
    val length: Int = DEFAULT_LENGTH
) {
    init {
        require(length in MIN_LENGTH..MAX_LENGTH) {
            "Password length must be between $MIN_LENGTH and $MAX_LENGTH, but was $length."
        }
    }

    companion object {
        const val MIN_LENGTH = 4
        const val MAX_LENGTH = 16
        const val DEFAULT_LENGTH = 8
        val DEFAULT_OPTION = PasswordOption.COMPLETE
    }
}
