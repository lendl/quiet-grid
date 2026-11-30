package com.quietgrid.app.games.wordguess

import com.quietgrid.app.platform.defaultLanguage

val WORDGUESS_SUPPORTED_LOCALES = setOf("en", "de", "es", "fr", "it", "nl", "pl", "pt")

fun currentWordGuessLocale(puzzleLanguageOverride: String): String {
    val candidate = puzzleLanguageOverride.ifEmpty { defaultLanguage() }
    return if (candidate in WORDGUESS_SUPPORTED_LOCALES) candidate else "en"
}
