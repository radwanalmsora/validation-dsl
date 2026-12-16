package io.github.radwanalmsora.validation

/**
 * Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to ASCII digits.
 * Other characters are left untouched.
 */
public fun String.normalizeDigits(): String {
    if (isEmpty()) return this
    val out = StringBuilder(length)
    for (c in this) {
        out.append(
            when (c) {
                in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
                in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
                else -> c
            },
        )
    }
    return out.toString()
}
