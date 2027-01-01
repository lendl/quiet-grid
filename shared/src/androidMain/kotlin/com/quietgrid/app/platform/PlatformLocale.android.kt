package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.text.Collator
import java.text.NumberFormat
import java.util.Locale

actual fun defaultLanguage(): String = Locale.getDefault().language

@Composable
actual fun configurationLocaleTag(): String = LocalConfiguration.current.locales[0].toLanguageTag()

actual fun localeCollator(languageTag: String): Comparator<String> {
    val collator = Collator.getInstance(Locale.forLanguageTag(languageTag))
    return Comparator { first, second -> collator.compare(first, second) }
}

actual fun formatCount(count: Int, languageTag: String): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag(languageTag)).format(count)

actual fun languageDisplayName(languageTag: String, inLanguageTag: String): String =
    Locale.forLanguageTag(languageTag).getDisplayLanguage(Locale.forLanguageTag(inLanguageTag))
