package com.quietgrid.app.platform

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.app.R
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.allStringResources
import com.quietgrid.shared.resources.daily_title
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ComposeResourcesOnAndroidTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val originalLocale: Locale = Locale.getDefault()
    private val sharedValues = File("../shared/src/commonMain/composeResources/values")

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `shared string renders the English text`() {
        composeRule.setContent { Text(stringResource(Res.string.daily_title)) }
        composeRule.onNodeWithText(context.getString(R.string.daily_title)).assertExists()
    }

    @Test
    fun `shared strings follow the default locale`() {
        RuntimeEnvironment.setQualifiers("fr")
        Locale.setDefault(Locale.FRENCH)
        val french = localized(Locale.FRENCH).getString(R.string.daily_title)
        composeRule.setContent { Text(stringResource(Res.string.daily_title)) }
        composeRule.onNodeWithText(french).assertExists()
        assertNotEquals("the French title should differ from the English one", englishText(), french)
    }

    @Test
    fun `shared getString follows the default locale`() {
        val dutch = Locale.forLanguageTag("nl")
        Locale.setDefault(dutch)
        val expected = localized(dutch).getString(R.string.daily_title)
        assertNotEquals("the Dutch title should differ from the English one", englishText(), expected)
        assertEquals(expected, runBlocking { getString(Res.string.daily_title) })
    }

    @Test
    fun `every shared string is generated`() {
        val declared = stringNames(File(sharedValues, "strings.xml")).toSet()
        assertTrue("expected over 1000 shared strings, found ${declared.size}", declared.size > 1000)
        assertEquals(declared, Res.allStringResources.keys)
    }

    @Test
    fun `bundled files read the generated theme counts from the shared resources`() = runBlocking {
        val text = AndroidBundledFiles(context).readText("theme_counts.json")
        assertTrue("theme_counts.json should hold a JSON object, starts with ${text.take(20)}", text.startsWith("{"))
    }

    @Test
    fun `generated theme counts cover both themed games`() = runBlocking {
        val counts = Json.parseToJsonElement(AndroidBundledFiles(context).readText("theme_counts.json")).jsonObject
        assertEquals(setOf("themeclear", "wordsearch"), counts.keys)
    }

    private fun englishText(): String = localized(Locale.ENGLISH).getString(R.string.daily_title)

    private fun localized(locale: Locale): Context =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(locale) })

    private fun stringNames(file: File): List<String> {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getElementsByTagName("string")
        return (0 until nodes.length).map { nodes.item(it).attributes.getNamedItem("name").nodeValue }
    }
}
