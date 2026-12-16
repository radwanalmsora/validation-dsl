package io.github.radwanalmsora.validation

/** Languages for which built-in error messages are provided. */
public enum class Language { English, Arabic }

/** Global defaults. Override per call by passing a [Language] to `message(...)`. */
public object ValidationConfig {
    /** Language used when none is passed explicitly. */
    public var language: Language = Language.English

    /** Source of error messages. Wrap [DefaultMessages] to override only some codes. */
    public var messages: MessageProvider = DefaultMessages
}
