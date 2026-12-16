package io.github.radwanalmsora.validation

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ValidationTest {

    @AfterTest
    fun reset() {
        ValidationConfig.language = Language.English
        ValidationConfig.messages = DefaultMessages
    }

    private fun codes(r: ValidationResult) = r.errors.map { it.code }

    @Test
    fun requiredRejectsNullEmptyAndBlank() {
        val v = stringValidator { required() }
        assertFalse(v.isValid(null))
        assertFalse(v.isValid(""))
        assertFalse(v.isValid("   "))
        assertTrue(v.isValid("x"))
    }

    @Test
    fun optionalFieldsPassWhenEmpty() {
        val v = stringValidator { email(); minLength(8); phone() }
        assertTrue(v.isValid(null))
        assertTrue(v.isValid(""))
    }

    @Test
    fun emptyRequiredFieldReportsOnlyRequired() {
        val v = stringValidator { required(); email(); minLength(8) }
        assertEquals(listOf("required"), codes(v.validate("")))
    }

    @Test
    fun collectAllReportsEveryFailureAndStopAtFirstReportsOne() {
        val all = stringValidator { minLength(8); numeric() }
        assertEquals(listOf("min_length", "numeric"), codes(all.validate("ab")))
        val first = stringValidator(Mode.StopAtFirst) { minLength(8); numeric() }
        assertEquals(listOf("min_length"), codes(first.validate("ab")))
    }

    @Test
    fun lengthRules() {
        val v = stringValidator { minLength(3); maxLength(5) }
        assertFalse(v.isValid("ab"))
        assertTrue(v.isValid("abc"))
        assertTrue(v.isValid("abcde"))
        assertFalse(v.isValid("abcdef"))
        assertTrue(stringValidator { length(4) }.isValid("abcd"))
        assertFalse(stringValidator { length(4) }.isValid("abc"))
    }

    @Test
    fun emailCases() {
        val v = stringValidator { email() }
        listOf("a@b.co", "first.last+tag@sub.example.com", "user_1@my-site.org").forEach { assertTrue(v.isValid(it), it) }
        listOf("plain", "@x.com", "a@", "a@b", "a@b.c", "a..b@x.com", ".a@x.com", "a b@x.com", "a@-x.com", "a@x..com", "a@1.23")
            .forEach { assertFalse(v.isValid(it), it) }
    }

    @Test
    fun phoneCases() {
        val v = stringValidator { phone() }
        listOf("+966501234567", "0501234567", "+1 (415) 555-2671", "٠٥٠١٢٣٤٥٦٧", "+٩٦٦٥٠١٢٣٤٥٦٧").forEach { assertTrue(v.isValid(it), it) }
        listOf("12345", "+", "abc1234567", "1234567890123456", "+96650-12a4567", "++966501234567").forEach { assertFalse(v.isValid(it), it) }
    }

    @Test
    fun numericAndOtpAcceptArabicDigits() {
        assertTrue(stringValidator { numeric() }.isValid("١٢٣٤"))
        assertFalse(stringValidator { numeric() }.isValid("12a"))
        val otp = stringValidator { otp(6) }
        assertTrue(otp.isValid("123456"))
        assertTrue(otp.isValid("١٢٣٤٥٦"))
        assertFalse(otp.isValid("12345"))
        assertFalse(otp.isValid("12345a"))
    }

    @Test
    fun lettersOnlySupportsArabic() {
        val v = stringValidator { lettersOnly() }
        assertTrue(v.isValid("محمد علي"))
        assertTrue(v.isValid("مُحَمَّد"))
        assertTrue(v.isValid("John Smith"))
        assertFalse(v.isValid("John1"))
        assertFalse(stringValidator { lettersOnly(allowSpaces = false) }.isValid("a b"))
    }

    @Test
    fun urlCases() {
        val v = stringValidator { url() }
        listOf("https://example.com", "http://localhost:8080/x", "https://a.b/c?d=1#e").forEach { assertTrue(v.isValid(it), it) }
        listOf("example.com", "ftp://a.com", "https://", "https://nodot", "https://a .com").forEach { assertFalse(v.isValid(it), it) }
    }

    @Test
    fun strongPassword() {
        val v = stringValidator { strongPassword() }
        assertTrue(v.isValid("Abcdef1!"))
        listOf("abcdef1!", "ABCDEF1!", "Abcdefg!", "Abcdefg1", "Ab1!").forEach { assertFalse(v.isValid(it), it) }
    }

    @Test
    fun patternAndOneOfAndSameAs() {
        assertTrue(stringValidator { pattern(Regex("[A-Z]{3}")) }.isValid("ABC"))
        assertFalse(stringValidator { pattern(Regex("[A-Z]{3}")) }.isValid("AB"))
        assertTrue(stringValidator { oneOf(listOf("a", "b")) }.isValid("a"))
        assertFalse(stringValidator { oneOf(listOf("a", "b")) }.isValid("c"))
        val pw = "secret"
        val v = stringValidator { sameAs { pw } }
        assertTrue(v.isValid("secret"))
        assertFalse(v.isValid("other"))
    }

    @Test
    fun comparableRules() {
        val age = validator<Int> { atLeast(18); atMost(120) }
        assertFalse(age.isValid(17))
        assertTrue(age.isValid(18))
        assertFalse(age.isValid(121))
        val price = validator<Double> { between(0.5, 10.0) }
        assertTrue(price.isValid(5.0))
        assertFalse(price.isValid(11.0))
    }

    @Test
    fun customRule() {
        val v = stringValidator { custom("no_admin", "Reserved name") { it != "admin" } }
        val r = v.validate("admin")
        assertEquals("no_admin", r.errors.single().code)
        assertEquals("Reserved name", r.firstMessage())
    }

    @Test
    fun englishMessages() {
        val r = stringValidator { minLength(8) }.validate("abc")
        assertEquals("Must be at least 8 characters", r.firstMessage(Language.English))
    }

    @Test
    fun arabicMessagesAndPlurals() {
        fun msg(n: Int) = stringValidator { minLength(n) }.validate("ا").firstMessage(Language.Arabic)
        assertEquals("يجب ألا يقل الطول عن 8 أحرف", msg(8))
        assertEquals("يجب ألا يقل الطول عن حرفين", msg(2))
        assertEquals("يجب ألا يقل الطول عن 12 حرفًا", msg(12))
        assertEquals("هذا الحقل مطلوب", stringValidator { required() }.validate("").firstMessage(Language.Arabic))
        assertEquals("أدخل رمزًا مكوّنًا من 6 أرقام", stringValidator { otp(6) }.validate("1").firstMessage(Language.Arabic))
    }

    @Test
    fun globalLanguageAndCustomProvider() {
        ValidationConfig.language = Language.Arabic
        assertEquals("هذا الحقل مطلوب", stringValidator { required() }.firstMessage(""))

        ValidationConfig.messages = MessageProvider { code, args, lang ->
            if (code == ValidationCodes.REQUIRED) "Custom!" else DefaultMessages.message(code, args, lang)
        }
        assertEquals("Custom!", stringValidator { required() }.firstMessage(""))
        assertEquals("قيمة غير صالحة", ValidationError("custom").message())
    }

    @Test
    fun perRuleMessageWinsOverDefaults() {
        val v = stringValidator { required("Name please") }
        assertEquals("Name please", v.firstMessage("", Language.Arabic))
    }

    @Test
    fun formValidation() {
        val form = form {
            field("email") { required(); email() }
            field("password") { required(); minLength(8) }
            field("confirm") { required() }
            sameAs("confirm", "password")
        }
        val bad = form.validate(mapOf("email" to "nope", "password" to "short", "confirm" to "different"))
        assertFalse(bad.isValid)
        assertEquals(setOf("email", "password", "confirm"), bad.errors.keys)
        assertEquals(listOf("same_as"), bad.errorsFor("confirm").map { it.code })
        assertEquals("Enter a valid email address", bad.firstMessageFor("email", Language.English))
        assertEquals("هذا الحقل مطلوب", form.validate(emptyMap()).firstMessageFor("email", Language.Arabic))

        val good = form.validate(mapOf("email" to "a@b.com", "password" to "longenough", "confirm" to "longenough"))
        assertTrue(good.isValid)
        assertTrue(good.errors.isEmpty())
        assertNull(good.firstMessageFor("email"))
    }

    @Test
    fun formValidateField() {
        val form = form { field("email") { email() } }
        assertTrue(form.validateField("email", "a@b.com").isValid)
        assertFalse(form.validateField("email", "x").isValid)
    }

    @Test
    fun normalizeDigits() {
        assertEquals("0123456789", "٠١٢٣٤٥٦٧٨٩".normalizeDigits())
        assertEquals("0123456789", "۰۱۲۳۴۵۶۷۸۹".normalizeDigits())
        assertEquals("ab12", "ab١٢".normalizeDigits())
    }
}
