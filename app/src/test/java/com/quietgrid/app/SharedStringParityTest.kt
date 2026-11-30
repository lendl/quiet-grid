package com.quietgrid.app

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.allPluralStringResources
import com.quietgrid.shared.resources.allStringArrayResources
import com.quietgrid.shared.resources.allStringResources
import com.quietgrid.shared.resources.daily_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SharedStringParityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val placeholder = Regex("%(\\d+)\\$([sd])")
    private val tags = listOf("en", "de", "es", "fr", "it", "nl", "pl", "pt")
    private val quantities = listOf(0, 1, 2, 5, 12, 22, 1000000)
    private val originalLocale: Locale = Locale.getDefault()
    private val sharedResources = File("../shared/src/commonMain/composeResources")
    private val stringElement = Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
    private val androidCanRewrite = Regex("""[%'"\\<&]|\s\s|^\s|\s$""")

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `compose matches android for every string android can rewrite and every plural and array in every locale`() {
        val defaults = sourceTexts("en")
        val mismatches = mutableListOf<String>()
        val untranslated = mutableMapOf<String, String>()
        tags.forEach { tag ->
            val localized = localeContext(tag)
            Locale.setDefault(Locale.forLanguageTag(tag))
            val resources = localized.resources
            val own = sourceTexts(tag)
            val checked = Res.allStringResources.filterKeys { key ->
                val source = own[key] ?: defaults[key]
                source == null || androidCanRewrite.containsMatchIn(source)
            }
            var translated = 0
            runBlocking {
                checked.forEach { (key, resource) ->
                    val id = resources.getIdentifier(key, "string", context.packageName)
                    if (id == 0) {
                        mismatches += "$tag $key: missing android id | "
                        return@forEach
                    }
                    val args = argsFor(resources.getString(id), null)
                    val expected = runCatching { androidText(resources, id, args) }.getOrElse { "error ${it.message}" }
                    val actual = runCatching { getString(resource, *args) }
                        .getOrElse { "error ${it.message}" }
                    if (expected != actual) mismatches += "$tag $key: $expected | $actual"
                    if (key in own && actual != androidText(context.resources, id, args)) translated++
                }
                Res.allPluralStringResources.forEach { (key, resource) ->
                    val id = resources.getIdentifier(key, "plurals", context.packageName)
                    if (id == 0) {
                        mismatches += "$tag $key: missing android id | "
                        return@forEach
                    }
                    quantities.forEach { quantity ->
                        val args = argsFor(resources.getQuantityString(id, quantity), quantity)
                        val expected = runCatching {
                            if (args.isEmpty()) resources.getQuantityString(id, quantity)
                            else resources.getQuantityString(id, quantity, *args)
                        }.getOrElse { "error ${it.message}" }
                        val actual = runCatching { getPluralString(resource, quantity, *args) }
                            .getOrElse { "error ${it.message}" }
                        if (expected != actual) mismatches += "$tag $key[$quantity]: $expected | $actual"
                    }
                }
                Res.allStringArrayResources.forEach { (key, resource) ->
                    val id = resources.getIdentifier(key, "array", context.packageName)
                    if (id == 0) {
                        mismatches += "$tag $key: missing android id | "
                        return@forEach
                    }
                    val expected = resources.getStringArray(id).toList()
                    val actual = getStringArray(resource)
                    if (expected != actual) mismatches += "$tag $key: $expected | $actual"
                }
            }
            val ownChecked = checked.keys.count { it in own }
            if (tag != "en" && translated * 2 < ownChecked) untranslated[tag] = "$translated of $ownChecked"
        }
        assertEquals(emptyList<String>(), mismatches.take(40))
        assertEquals("locales whose checked strings mostly render in English", emptyMap<String, String>(), untranslated)
    }

    @Test
    fun `compose getString renders the german text under the german locale`() {
        Locale.setDefault(Locale.GERMANY)
        val german = "Heutige R" + Char(0xE4) + "tsel"
        assertEquals(german, runBlocking { getString(Res.string.daily_title) })
        assertEquals(german, localeContext("de").getString(R.string.daily_title))
    }

    private fun androidText(resources: Resources, id: Int, args: Array<Any>): String =
        if (args.isEmpty()) resources.getString(id) else resources.getString(id, *args)

    private fun sourceTexts(tag: String): Map<String, String> {
        val dir = if (tag == "en") "values" else "values-$tag"
        return stringElement.findAll(File(sharedResources, "$dir/strings.xml").readText())
            .associate { it.groupValues[1] to it.groupValues[2] }
    }

    private fun argsFor(template: String, quantity: Int?): Array<Any> {
        val found = placeholder.findAll(template).map { it.groupValues[1].toInt() to it.groupValues[2] }.toList()
        val count = found.maxOfOrNull { it.first } ?: 0
        return (1..count).map<Int, Any> { index ->
            when {
                found.none { it.first == index && it.second == "d" } -> "S$index"
                index == 1 && quantity != null -> quantity
                else -> 7 * index
            }
        }.toTypedArray()
    }

    private fun localeContext(tag: String): Context =
        if (tag == "en") {
            context
        } else {
            context.createConfigurationContext(
                Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
            )
        }
}
