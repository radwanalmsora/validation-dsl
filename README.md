# Validation DSL

Kotlin Multiplatform form validation with a readable DSL and **ready-made Arabic and English error messages**.

Targets: JVM (Android + Desktop), iOS, macOS, JS (Node).

```kotlin
// build.gradle.kts (commonMain)
implementation("io.github.radwanalmsora:validation-dsl:1.0.0")
```

## Quick start

```kotlin
val email = stringValidator {
    required()
    email()
}

val result = email.validate("not-an-email")
result.isValid                       // false
result.firstMessage(Language.Arabic) // "أدخل بريدًا إلكترونيًا صالحًا"
```

### Whole forms

```kotlin
val signUp = form {
    field("email")    { required(); email() }
    field("phone")    { phone() }                       // optional field
    field("password") { required(); minLength(8); strongPassword() }
    field("confirm")  { required() }
    sameAs("confirm", "password")
}

val result = signUp.validate(mapOf("email" to "a@b.com", "password" to "123", "confirm" to "12"))
result.isValid                               // false
result.firstMessageFor("password")           // show under the field
result.messages(Language.Arabic)             // Map<String, List<String>>
signUp.validateField("email", typedText)     // validate while typing
```

### Numbers and other comparables

```kotlin
val age = validator<Int> { atLeast(18); atMost(120) }
```

### Custom rules

```kotlin
stringValidator { custom("reserved", "Name is reserved") { it != "admin" } }
```

## Rules

| Rule | Checks |
|---|---|
| `required()` | not null / empty / blank |
| `minLength(n)`, `maxLength(n)`, `length(n)` | text length |
| `email()` | practical email format |
| `phone()` | `+` optional, 7–15 digits, separators ignored |
| `numeric()`, `otp(n)` | digits only / exactly n digits |
| `lettersOnly()` | letters of any script, Arabic included |
| `strongPassword()` | upper, lower, digit, symbol, min length |
| `url()`, `pattern(regex)`, `oneOf(list)`, `sameAs { }` | misc |
| `atLeast`, `atMost`, `between` | any `Comparable` |

* Every rule except `required()` **passes on empty input**, so optional fields just work.
* Arabic-Indic digits (٠١٢٣) are accepted by `phone()`, `numeric()` and `otp()`.
  Use `"٣٤".normalizeDigits()` to convert any string yourself.
* Pass `Mode.StopAtFirst` to `stringValidator(...)` / `field(...)` to get one error at a time.

## Languages and custom messages

```kotlin
ValidationConfig.language = Language.Arabic          // default for the whole app

required("Please enter your name")                   // override one rule

ValidationConfig.messages = MessageProvider { code, args, lang ->   // override by code
    if (code == ValidationCodes.REQUIRED) "Missing!" else DefaultMessages.message(code, args, lang)
}
```

## Publishing (maintainers)

1. Verify the `io.github.radwanalmsora` namespace on https://central.sonatype.com (done).
2. Generate a **user token** on Central Portal and a GPG key (`gpg --full-gen-key`, then publish the public key to `keyserver.ubuntu.com`).
3. Add these GitHub repository secrets:
   `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD` (token pair), `SIGNING_KEY` (output of `gpg --armor --export-secret-keys KEYID`), `SIGNING_KEY_ID` (last 8 chars of the key id), `SIGNING_KEY_PASSWORD`.
4. Create a GitHub Release with tag `v1.0.0`. The *Publish* workflow uploads everything; then open **Deployments** on Central Portal and press **Publish**.

## License

Apache-2.0
