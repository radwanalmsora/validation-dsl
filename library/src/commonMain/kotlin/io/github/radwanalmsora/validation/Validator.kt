package io.github.radwanalmsora.validation

/** Prevents accidentally calling an outer builder from inside a nested one. */
@DslMarker
public annotation class ValidationDsl

/** One check. Return `null` when [value] passes, or a [ValidationError] when it fails. */
public fun interface Rule<T> {
    public fun check(value: T): ValidationError?
}

/** How a [Validator] reports failures. */
public enum class Mode {
    /** Run every rule and report all failures. */
    CollectAll,

    /** Stop at the first failing rule. */
    StopAtFirst,
}

/** An immutable, thread-safe list of rules. Create one with [validator] or [stringValidator]. */
public class Validator<T> internal constructor(
    private val rules: List<Rule<T>>,
    private val mode: Mode,
) {
    public fun validate(value: T): ValidationResult {
        val errors = ArrayList<ValidationError>()
        for (rule in rules) {
            val error = rule.check(value) ?: continue
            errors += error
            if (mode == Mode.StopAtFirst) break
        }
        return if (errors.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(errors)
    }

    public fun isValid(value: T): Boolean = validate(value).isValid

    /** Convenience for showing a single message under a field. */
    public fun firstMessage(value: T, language: Language = ValidationConfig.language): String? =
        validate(value).firstMessage(language)
}

@ValidationDsl
public class ValidatorBuilder<T> internal constructor() {
    private val rules = mutableListOf<Rule<T>>()

    /** Adds a ready-made [Rule]. */
    public fun rule(rule: Rule<T>) {
        rules += rule
    }

    /** Adds your own check. [isValid] returns `true` when the value is acceptable. */
    public fun custom(
        code: String = ValidationCodes.CUSTOM,
        message: String? = null,
        args: Map<String, Any?> = emptyMap(),
        isValid: (T) -> Boolean,
    ) {
        rule { value -> if (isValid(value)) null else ValidationError(code, args, message) }
    }

    internal fun build(): List<Rule<T>> = rules.toList()
}

/** Builds a validator for any type. */
public fun <T> validator(
    mode: Mode = Mode.CollectAll,
    block: ValidatorBuilder<T>.() -> Unit,
): Validator<T> = Validator(ValidatorBuilder<T>().apply(block).build(), mode)

/**
 * Builds a validator for text fields. `null` is treated as an empty string.
 * Every rule except [required] passes on empty input, so optional fields work naturally.
 */
public fun stringValidator(
    mode: Mode = Mode.CollectAll,
    block: ValidatorBuilder<String>.() -> Unit,
): Validator<String?> {
    val rules = ValidatorBuilder<String>().apply(block).build()
    val nullable = rules.map { r -> Rule<String?> { value -> r.check(value.orEmpty()) } }
    return Validator(nullable, mode)
}
