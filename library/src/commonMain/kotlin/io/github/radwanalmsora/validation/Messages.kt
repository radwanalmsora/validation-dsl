package io.github.radwanalmsora.validation

/** Supplies error texts. Return `null` to let the next fallback handle the code. */
public fun interface MessageProvider {
    public fun message(code: String, args: Map<String, Any?>, language: Language): String?
}

/** Built-in English and Arabic messages. */
public object DefaultMessages : MessageProvider {

    override fun message(code: String, args: Map<String, Any?>, language: Language): String? {
        val table = if (language == Language.Arabic) arabic else english
        return table[code]?.invoke(args)
    }

    private val english: Map<String, (Map<String, Any?>) -> String> = mapOf(
        ValidationCodes.REQUIRED to { _ -> "This field is required" },
        ValidationCodes.EMAIL to { _ -> "Enter a valid email address" },
        ValidationCodes.PHONE to { _ -> "Enter a valid phone number" },
        ValidationCodes.MIN_LENGTH to { a -> "Must be at least ${a["min"]} characters" },
        ValidationCodes.MAX_LENGTH to { a -> "Must be at most ${a["max"]} characters" },
        ValidationCodes.LENGTH to { a -> "Must be exactly ${a["length"]} characters" },
        ValidationCodes.NUMERIC to { _ -> "Only digits are allowed" },
        ValidationCodes.OTP to { a -> "Enter the ${a["length"]}-digit code" },
        ValidationCodes.LETTERS_ONLY to { _ -> "Only letters are allowed" },
        ValidationCodes.PATTERN to { _ -> "Invalid format" },
        ValidationCodes.URL to { _ -> "Enter a valid URL" },
        ValidationCodes.SAME_AS to { _ -> "Values do not match" },
        ValidationCodes.STRONG_PASSWORD to { a ->
            "Password must be at least ${a["minLength"]} characters and include " +
                "upper and lower case letters, a digit and a special character"
        },
        ValidationCodes.ONE_OF to { _ -> "Invalid selection" },
        ValidationCodes.AT_LEAST to { a -> "Must be at least ${a["min"]}" },
        ValidationCodes.AT_MOST to { a -> "Must be at most ${a["max"]}" },
        ValidationCodes.BETWEEN to { a -> "Must be between ${a["min"]} and ${a["max"]}" },
        ValidationCodes.CUSTOM to { _ -> "Invalid value" },
    )

    private val arabic: Map<String, (Map<String, Any?>) -> String> = mapOf(
        ValidationCodes.REQUIRED to { _ -> "هذا الحقل مطلوب" },
        ValidationCodes.EMAIL to { _ -> "أدخل بريدًا إلكترونيًا صالحًا" },
        ValidationCodes.PHONE to { _ -> "أدخل رقم هاتف صالحًا" },
        ValidationCodes.MIN_LENGTH to { a -> "يجب ألا يقل الطول عن ${chars(a.int("min"))}" },
        ValidationCodes.MAX_LENGTH to { a -> "يجب ألا يزيد الطول عن ${chars(a.int("max"))}" },
        ValidationCodes.LENGTH to { a -> "يجب أن يتكوّن من ${chars(a.int("length"))} بالضبط" },
        ValidationCodes.NUMERIC to { _ -> "يُسمح بالأرقام فقط" },
        ValidationCodes.OTP to { a -> "أدخل رمزًا مكوّنًا من ${digits(a.int("length"))}" },
        ValidationCodes.LETTERS_ONLY to { _ -> "يُسمح بالأحرف فقط" },
        ValidationCodes.PATTERN to { _ -> "الصيغة غير صحيحة" },
        ValidationCodes.URL to { _ -> "أدخل رابطًا صالحًا" },
        ValidationCodes.SAME_AS to { _ -> "القيمتان غير متطابقتين" },
        ValidationCodes.STRONG_PASSWORD to { a ->
            "يجب ألا تقل كلمة المرور عن ${chars(a.int("minLength"))} " +
                "وأن تحتوي على حرف كبير وحرف صغير ورقم ورمز خاص"
        },
        ValidationCodes.ONE_OF to { _ -> "اختيار غير صالح" },
        ValidationCodes.AT_LEAST to { a -> "يجب ألا تقل القيمة عن ${a["min"]}" },
        ValidationCodes.AT_MOST to { a -> "يجب ألا تزيد القيمة عن ${a["max"]}" },
        ValidationCodes.BETWEEN to { a -> "يجب أن تكون القيمة بين ${a["min"]} و${a["max"]}" },
        ValidationCodes.CUSTOM to { _ -> "قيمة غير صالحة" },
    )

    private fun Map<String, Any?>.int(key: String): Int = (this[key] as? Number)?.toInt() ?: 0

    // Arabic number agreement: 1 -> singular, 2 -> dual, 3..10 -> plural, 11+ -> singular accusative.
    private fun chars(n: Int): String = agree(n, "حرف واحد", "حرفين", "أحرف", "حرفًا")

    private fun digits(n: Int): String = agree(n, "رقم واحد", "رقمين", "أرقام", "رقمًا")

    private fun agree(n: Int, one: String, two: String, few: String, many: String): String = when {
        n == 1 -> one
        n == 2 -> two
        n in 3..10 -> "$n $few"
        else -> "$n $many"
    }
}
