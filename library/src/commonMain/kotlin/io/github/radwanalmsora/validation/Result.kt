package io.github.radwanalmsora.validation

/** Stable identifiers of the built-in rules, useful for custom messages and analytics. */
public object ValidationCodes {
    public const val REQUIRED: String = "required"
    public const val EMAIL: String = "email"
    public const val PHONE: String = "phone"
    public const val MIN_LENGTH: String = "min_length"
    public const val MAX_LENGTH: String = "max_length"
    public const val LENGTH: String = "length"
    public const val NUMERIC: String = "numeric"
    public const val OTP: String = "otp"
    public const val LETTERS_ONLY: String = "letters_only"
    public const val PATTERN: String = "pattern"
    public const val URL: String = "url"
    public const val SAME_AS: String = "same_as"
    public const val STRONG_PASSWORD: String = "strong_password"
    public const val ONE_OF: String = "one_of"
    public const val AT_LEAST: String = "at_least"
    public const val AT_MOST: String = "at_most"
    public const val BETWEEN: String = "between"
    public const val CUSTOM: String = "custom"
}

/**
 * A single failed rule. [code] identifies the rule, [args] holds its parameters
 * (e.g. `min`), and [customMessage] overrides the built-in text when set.
 */
public data class ValidationError(
    public val code: String,
    public val args: Map<String, Any?> = emptyMap(),
    public val customMessage: String? = null,
) {
    /** Human readable text in [language]. Falls back to [code] if no message exists. */
    public fun message(language: Language = ValidationConfig.language): String =
        customMessage ?: ValidationConfig.messages.message(code, args, language) ?: code
}

/** Outcome of validating one value. */
public sealed class ValidationResult {
    public abstract val errors: List<ValidationError>

    public val isValid: Boolean get() = errors.isEmpty()

    public fun messages(language: Language = ValidationConfig.language): List<String> =
        errors.map { it.message(language) }

    public fun firstMessage(language: Language = ValidationConfig.language): String? =
        errors.firstOrNull()?.message(language)

    public data object Valid : ValidationResult() {
        override val errors: List<ValidationError> = emptyList()
    }

    public data class Invalid(override val errors: List<ValidationError>) : ValidationResult()
}
