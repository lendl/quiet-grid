package com.quietgrid.app.platform

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

private const val PREFS_NAME = "app_locale"
private const val KEY_LANGUAGE_TAG = "language_tag"

object AppLocale {
    @Volatile
    private var defaultOverridden = false

    fun currentTag(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
            if (locales != null && !locales.isEmpty) return locales[0]?.language ?: ""
        }
        return storedTag(context)
    }

    fun setLanguage(context: Context, tag: String) {
        prefs(context).edit().putString(KEY_LANGUAGE_TAG, tag).apply()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)?.applicationLocales =
                if (tag.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        }
    }

    fun wrap(context: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return context
        val tag = storedTag(context)
        if (tag.isEmpty()) {
            if (defaultOverridden) Locale.setDefault(systemLocale(context))
            return context
        }
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        defaultOverridden = true
        val config = context.resources.configuration
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun reapplyDefault(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && defaultOverridden) {
            val tag = storedTag(context)
            Locale.setDefault(if (tag.isEmpty()) systemLocale(context) else Locale.forLanguageTag(tag))
        }
        putResolvedLocaleFirst()
    }

    private fun putResolvedLocaleFirst() {
        val locales = LocaleList.getDefault()
        if (locales.isEmpty || locales[0] == Locale.getDefault()) return
        LocaleList.setDefault(LocaleList.getAdjustedDefault())
    }

    private fun systemLocale(context: Context): Locale =
        context.createConfigurationContext(Configuration(Resources.getSystem().configuration))
            .resources.configuration.locales[0]

    private fun storedTag(context: Context): String = prefs(context).getString(KEY_LANGUAGE_TAG, "") ?: ""

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
