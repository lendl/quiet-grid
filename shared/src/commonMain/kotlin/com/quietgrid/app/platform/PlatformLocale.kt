package com.quietgrid.app.platform

import androidx.compose.runtime.Composable

expect fun defaultLanguage(): String

@Composable
expect fun configurationLocaleTag(): String

expect fun localeCollator(languageTag: String): Comparator<String>

expect fun formatCount(count: Int, languageTag: String): String

expect fun languageDisplayName(languageTag: String, inLanguageTag: String): String
