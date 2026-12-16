package io.github.radwanalmsora.validation

/** Result of validating a whole form. */
public class FormResult internal constructor(
    /** Result for every declared field, in declaration order. */
    public val results: Map<String, ValidationResult>,
) {
    public val isValid: Boolean get() = results.values.all { it.isValid }

    /** Only the fields that failed. */
    public val errors: Map<String, List<ValidationError>>
        get() = results.filterValues { !it.isValid }.mapValues { it.value.errors }

    public fun errorsFor(field: String): List<ValidationError> = results[field]?.errors.orEmpty()

    public fun firstMessageFor(field: String, language: Language = ValidationConfig.language): String? =
        results[field]?.firstMessage(language)

    /** Messages of every failed field, ready to bind to your UI. */
    public fun messages(language: Language = ValidationConfig.language): Map<String, List<String>> =
        errors.mapValues { (_, list) -> list.map { it.message(language) } }
}

/** Validates several named text fields at once. Create one with [form]. */
public class FormValidator internal constructor(
    private val fields: Map<String, Validator<String?>>,
    private val sameAsRules: List<SameAsRule>,
) {
    internal class SameAsRule(val field: String, val other: String, val message: String?)

    public fun validate(values: Map<String, String?>): FormResult {
        val results = LinkedHashMap<String, ValidationResult>()
        for ((name, validator) in fields) results[name] = validator.validate(values[name])

        for (rule in sameAsRules) {
            val value = values[rule.field].orEmpty()
            if (value.isNotEmpty() && value != values[rule.other].orEmpty()) {
                val error = ValidationError(ValidationCodes.SAME_AS, customMessage = rule.message)
                val existing = results[rule.field]?.errors.orEmpty()
                results[rule.field] = ValidationResult.Invalid(existing + error)
            }
        }
        return FormResult(results)
    }

    /** Validates a single field, e.g. while the user is typing. */
    public fun validateField(name: String, value: String?): ValidationResult =
        fields[name]?.validate(value) ?: error("Unknown field: $name")
}

@ValidationDsl
public class FormBuilder internal constructor() {
    private val fields = LinkedHashMap<String, Validator<String?>>()
    private val sameAsRules = mutableListOf<FormValidator.SameAsRule>()

    /** Declares a field and its rules. */
    public fun field(
        name: String,
        mode: Mode = Mode.CollectAll,
        block: ValidatorBuilder<String>.() -> Unit,
    ) {
        require(name !in fields) { "Field already declared: $name" }
        fields[name] = stringValidator(mode, block)
    }

    /** [field] must equal [other] (when [field] is not empty). */
    public fun sameAs(field: String, other: String, message: String? = null) {
        sameAsRules += FormValidator.SameAsRule(field, other, message)
    }

    internal fun build(): FormValidator = FormValidator(fields.toMap(), sameAsRules.toList())
}

public fun form(block: FormBuilder.() -> Unit): FormValidator = FormBuilder().apply(block).build()
