package com.quietgrid.app.platform

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.app.R
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.daily_title
import org.jetbrains.compose.resources.stringResource
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class DeviceLanguageFallbackTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val originalLocales: LocaleList = LocaleList.getDefault()
    private val dutch = Locale.forLanguageTag("nl")

    @After
    fun restoreLocales() {
        LocaleList.setDefault(originalLocales)
    }

    @Test
    fun `shared strings on screen use the second device language when the first has no translation`() {
        val expected = dutchText()
        assertNotEquals("the Dutch title should differ from the English one", context.getString(R.string.daily_title), expected)
        systemResolvesResourcesTo(LocaleList(Locale.forLanguageTag("fy"), dutch), resolvedIndex = 1)

        AppLocale.reapplyDefault(context)

        composeRule.setContent { Text(stringResource(Res.string.daily_title)) }
        composeRule.onNodeWithText(expected).assertExists()
    }

    private fun systemResolvesResourcesTo(deviceLocales: LocaleList, resolvedIndex: Int) {
        ReflectionHelpers.callStaticMethod<Unit>(
            LocaleList::class.java,
            "setDefault",
            ClassParameter.from(LocaleList::class.java, deviceLocales),
            ClassParameter.from(Int::class.javaPrimitiveType, resolvedIndex),
        )
    }

    private fun dutchText(): String =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(dutch) })
            .getString(R.string.daily_title)
}
