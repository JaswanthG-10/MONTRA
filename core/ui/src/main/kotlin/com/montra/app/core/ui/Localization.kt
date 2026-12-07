package com.montra.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.montra.app.core.domain.i18n.EnglishStrings
import com.montra.app.core.domain.i18n.MontraI18n
import com.montra.app.core.domain.i18n.MontraLanguage
import com.montra.app.core.domain.i18n.MontraStrings

val LocalStrings = staticCompositionLocalOf<MontraStrings> { EnglishStrings }

@Composable
fun MontraLocalizedStrings(
    languageTag: String,
    content: @Composable () -> Unit
) {
    val language = remember(languageTag) { MontraLanguage.fromTag(languageTag) }
    val strings = remember(language) { MontraI18n.forLanguage(language) }
    CompositionLocalProvider(LocalStrings provides strings) {
        content()
    }
}
