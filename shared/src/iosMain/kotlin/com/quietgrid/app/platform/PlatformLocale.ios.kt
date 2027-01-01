package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleIdentifier
import platform.Foundation.NSMakeRange
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSString
import platform.Foundation.compare
import platform.Foundation.create
import platform.Foundation.numberWithInt
import platform.Foundation.preferredLanguages

private const val FALLBACK_LANGUAGE = "en"

actual fun defaultLanguage(): String =
    (NSBundle.preferredLocalizationsFromArray(NSBundle.mainBundle.localizations, NSLocale.preferredLanguages).firstOrNull() as? String)
        ?.substringBefore('-') ?: FALLBACK_LANGUAGE

@Composable
actual fun configurationLocaleTag(): String =
    (NSLocale.preferredLanguages.firstOrNull() as? String) ?: FALLBACK_LANGUAGE

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual fun localeCollator(languageTag: String): Comparator<String> {
    val locale = NSLocale(languageTag)
    return Comparator { first, second ->
        NSString.create(string = first).compare(second, 0u, NSMakeRange(0u, first.length.toULong()), locale).toInt()
    }
}

actual fun formatCount(count: Int, languageTag: String): String {
    val formatter = NSNumberFormatter()
    formatter.numberStyle = NSNumberFormatterDecimalStyle
    formatter.locale = NSLocale(languageTag)
    return formatter.stringFromNumber(NSNumber.numberWithInt(count)) ?: count.toString()
}

actual fun languageDisplayName(languageTag: String, inLanguageTag: String): String =
    NSLocale(inLanguageTag).displayNameForKey(NSLocaleIdentifier, languageTag.substringBefore('-')) ?: languageTag
