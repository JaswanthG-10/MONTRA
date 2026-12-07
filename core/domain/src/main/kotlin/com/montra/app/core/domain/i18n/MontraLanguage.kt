package com.montra.app.core.domain.i18n

import java.util.Locale

/**
 * Montra supports strictly English (default), Tamil, and Hindi.
 */
enum class MontraLanguage(
    val tag: String,
    val nativeLabel: String,
    val displayLabel: String
) {
    ENGLISH("en", "English", "English"),
    TAMIL("ta", "தமிழ்", "தமிழ் (Tamil)"),
    HINDI("hi", "हिन्दी", "हिन्दी (Hindi)");

    fun toLocale(): Locale = Locale.forLanguageTag(tag)

    companion object {
        fun fromTag(tag: String?): MontraLanguage =
            entries.firstOrNull { it.tag.equals(tag?.trim(), ignoreCase = true) } ?: ENGLISH
    }
}
