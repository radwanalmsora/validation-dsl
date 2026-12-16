package io.github.radwanalmsora.validation

/** Works for any [Comparable]: `Int`, `Long`, `Double`, `String`... */
public fun <T : Comparable<T>> ValidatorBuilder<T>.atLeast(min: T, message: String? = null) {
    custom(ValidationCodes.AT_LEAST, message, mapOf("min" to min)) { it >= min }
}

public fun <T : Comparable<T>> ValidatorBuilder<T>.atMost(max: T, message: String? = null) {
    custom(ValidationCodes.AT_MOST, message, mapOf("max" to max)) { it <= max }
}

public fun <T : Comparable<T>> ValidatorBuilder<T>.between(min: T, max: T, message: String? = null) {
    require(min <= max) { "min must be <= max" }
    custom(ValidationCodes.BETWEEN, message, mapOf("min" to min, "max" to max)) { it >= min && it <= max }
}
