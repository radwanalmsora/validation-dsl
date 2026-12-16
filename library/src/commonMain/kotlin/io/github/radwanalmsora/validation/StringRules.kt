package io.github.radwanalmsora.validation

private fun ValidatorBuilder<String>.skipEmpty(
    code: String,
    message: String?,
    args: Map<String, Any?> = emptyMap(),
    isValid: (String) -> Boolean,
) {
    rule { value -> if (value.isEmpty() || isValid(value)) null else ValidationError(code, args, message) }
}

/** Fails when the value is empty or only whitespace. */
public fun ValidatorBuilder<String>.required(message: String? = null) {
    rule { value -> if (value.isBlank()) ValidationError(ValidationCodes.REQUIRED, customMessage = message) else null }
}

public fun ValidatorBuilder<String>.minLength(min: Int, message: String? = null) {
    require(min >= 0) { "min must be >= 0" }
    skipEmpty(ValidationCodes.MIN_LENGTH, message, mapOf("min" to min)) { it.length >= min }
}

public fun ValidatorBuilder<String>.maxLength(max: Int, message: String? = null) {
    require(max >= 0) { "max must be >= 0" }
    skipEmpty(ValidationCodes.MAX_LENGTH, message, mapOf("max" to max)) { it.length <= max }
}

public fun ValidatorBuilder<String>.length(length: Int, message: String? = null) {
    require(length >= 0) { "length must be >= 0" }
    skipEmpty(ValidationCodes.LENGTH, message, mapOf("length" to length)) { it.length == length }
}

/** Practical email check (not a full RFC 5322 parser). */
public fun ValidatorBuilder<String>.email(message: String? = null) {
    skipEmpty(ValidationCodes.EMAIL, message) { isValidEmail(it.trim()) }
}

/**
 * International phone number: optional leading `+`, 7 to 15 digits.
 * Spaces, dashes, dots and parentheses are ignored. Arabic-Indic digits are accepted.
 */
public fun ValidatorBuilder<String>.phone(message: String? = null) {
    skipEmpty(ValidationCodes.PHONE, message) { isValidPhone(it) }
}

/** Digits only. Arabic-Indic digits (٠-٩) are accepted. */
public fun ValidatorBuilder<String>.numeric(message: String? = null) {
    skipEmpty(ValidationCodes.NUMERIC, message) { v -> v.normalizeDigits().all { it in '0'..'9' } }
}

/** Exactly [length] digits, e.g. a verification code. */
public fun ValidatorBuilder<String>.otp(length: Int = 6, message: String? = null) {
    require(length > 0) { "length must be > 0" }
    skipEmpty(ValidationCodes.OTP, message, mapOf("length" to length)) { v ->
        val d = v.normalizeDigits()
        d.length == length && d.all { it in '0'..'9' }
    }
}

/** Letters of any script (Arabic included). Spaces are allowed by default. */
public fun ValidatorBuilder<String>.lettersOnly(allowSpaces: Boolean = true, message: String? = null) {
    skipEmpty(ValidationCodes.LETTERS_ONLY, message) { v ->
        v.all { it.isLetter() || (allowSpaces && it == ' ') || isArabicMark(it) }
    }
}

public fun ValidatorBuilder<String>.pattern(regex: Regex, message: String? = null) {
    skipEmpty(ValidationCodes.PATTERN, message) { regex.matches(it) }
}

/** `http` or `https` URL with a host. */
public fun ValidatorBuilder<String>.url(message: String? = null) {
    skipEmpty(ValidationCodes.URL, message) { isValidUrl(it) }
}

/** Value must equal what [other] returns, e.g. password confirmation. */
public fun ValidatorBuilder<String>.sameAs(message: String? = null, other: () -> String?) {
    skipEmpty(ValidationCodes.SAME_AS, message) { it == other().orEmpty() }
}

/** Requires lower case, upper case, a digit and a special character. */
public fun ValidatorBuilder<String>.strongPassword(minLength: Int = 8, message: String? = null) {
    require(minLength > 0) { "minLength must be > 0" }
    skipEmpty(ValidationCodes.STRONG_PASSWORD, message, mapOf("minLength" to minLength)) { v ->
        v.length >= minLength &&
            v.any { it.isLowerCase() } &&
            v.any { it.isUpperCase() } &&
            v.any { it.isDigit() } &&
            v.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    }
}

public fun ValidatorBuilder<String>.oneOf(values: Collection<String>, message: String? = null) {
    skipEmpty(ValidationCodes.ONE_OF, message) { it in values }
}

// ---- helpers -------------------------------------------------------------------------------

private const val LOCAL_SPECIALS = "!#\$%&'*+/=?^_`{|}~.-"

private fun Char.isAsciiAlnum(): Boolean = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'

private fun isArabicMark(c: Char): Boolean = c in '\u064B'..'\u065F' || c == '\u0640' || c == '\u0670'

internal fun isValidEmail(email: String): Boolean {
    if (email.length > 254) return false
    val at = email.lastIndexOf('@')
    if (at <= 0 || at == email.lastIndex) return false
    val local = email.substring(0, at)
    val domain = email.substring(at + 1)
    if (local.length > 64 || local.startsWith('.') || local.endsWith('.') || ".." in local) return false
    if (!local.all { it.isAsciiAlnum() || it in LOCAL_SPECIALS }) return false
    val labels = domain.split('.')
    if (labels.size < 2) return false
    val labelsOk = labels.all { label ->
        label.isNotEmpty() && label.length <= 63 &&
            !label.startsWith('-') && !label.endsWith('-') &&
            label.all { it.isAsciiAlnum() || it == '-' }
    }
    val tld = labels.last()
    return labelsOk && tld.length >= 2 && !tld.all { it in '0'..'9' }
}

internal fun isValidPhone(input: String): Boolean {
    val cleaned = input.trim().normalizeDigits().filterNot { it in " -().\u00A0" }
    val digits = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
    return digits.length in 7..15 && digits.all { it in '0'..'9' }
}

internal fun isValidUrl(input: String): Boolean {
    val rest = when {
        input.startsWith("https://", ignoreCase = true) -> input.substring(8)
        input.startsWith("http://", ignoreCase = true) -> input.substring(7)
        else -> return false
    }
    if (rest.any { it.isWhitespace() }) return false
    val authority = rest.takeWhile { it != '/' && it != '?' && it != '#' }
    val host = authority.substringAfterLast('@').substringBeforeLast(':')
    if (host.isEmpty() || host.startsWith('.') || host.endsWith('.') || ".." in host) return false
    return host == "localhost" || host.contains('.')
}
