package com.quietgrid.app.platform

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.app.MainActivity
import com.quietgrid.app.QuietGridApplication
import com.quietgrid.app.R
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.daily_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32], application = Application::class)
class AppLocaleAndroid12Test {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val originalLocale: Locale = Locale.getDefault()
    private val dutch = Locale.forLanguageTag("nl")

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `picking the system default again shows shared strings in the system language`() {
        AppLocale.setLanguage(context, "nl")
        Robolectric.buildActivity(MainActivity::class.java)
        AppLocale.setLanguage(context, "")

        Robolectric.buildActivity(MainActivity::class.java)

        assertEquals(androidText(Locale.ENGLISH), sharedText())
    }

    @Test
    fun `a rotation after an in-app language change keeps shared strings in the app language`() {
        AppLocale.setLanguage(context, "nl")
        val activity = Robolectric.buildActivity(MainActivity::class.java).get()
        systemResetsTheDefaultLocale()

        activity.onConfigurationChanged(landscape())

        assertEquals(androidText(dutch), sharedText())
    }

    @Test
    @Config(application = QuietGridApplication::class)
    fun `a configuration change in the background keeps shared strings in the app language`() {
        AppLocale.setLanguage(context, "nl")
        Robolectric.buildActivity(MainActivity::class.java)
        systemResetsTheDefaultLocale()

        (context as Application).onConfigurationChanged(landscape())

        assertEquals(androidText(dutch), sharedText())
    }

    private fun systemResetsTheDefaultLocale() {
        LocaleList.setDefault(Resources.getSystem().configuration.locales)
    }

    private fun landscape(): Configuration =
        Configuration(context.resources.configuration).apply { orientation = Configuration.ORIENTATION_LANDSCAPE }

    private fun sharedText(): String = runBlocking { getString(Res.string.daily_title) }

    private fun androidText(locale: Locale): String =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(locale) })
            .getString(R.string.daily_title)
}
