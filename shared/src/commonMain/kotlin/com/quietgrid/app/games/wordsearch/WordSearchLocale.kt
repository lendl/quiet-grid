package com.quietgrid.app.games.wordsearch

import com.quietgrid.app.platform.defaultLanguage

val WORDSEARCH_SUPPORTED_LOCALES = setOf("en", "nl", "de", "es", "fr", "it", "pl", "pt")

fun currentWordSearchLocale(puzzleLanguageOverride: String): String {
    val candidate = puzzleLanguageOverride.ifEmpty { defaultLanguage() }
    return if (candidate in WORDSEARCH_SUPPORTED_LOCALES) candidate else "en"
}
