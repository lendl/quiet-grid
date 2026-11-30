package com.quietgrid.app.platform

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.app.R
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.allPluralStringResources
import com.quietgrid.shared.resources.allStringResources
import com.quietgrid.shared.resources.daily_title
import com.quietgrid.shared.resources.journey_hints
import com.quietgrid.shared.resources.links_filled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AndroidStringsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `shared string resolves to the same Android text`() {
        assertEquals(context.getString(R.string.daily_title), context.getString(Res.string.daily_title))
        assertEquals(context.getString(R.string.links_filled, 40), context.getString(Res.string.links_filled, 40))
        assertEquals(
            context.resources.getQuantityString(R.plurals.journey_hints, 3, 3),
            context.getQuantityString(Res.plurals.journey_hints, 3, 3),
        )
    }

    @Test
    fun `every shared string key has an Android string`() {
        val stringKeys = Res.allStringResources.keys
        assertTrue("expected over 1000 shared string keys, found ${stringKeys.size}", stringKeys.size > 1000)
        val missingStrings = stringKeys.filter { context.resources.getIdentifier(it, "string", context.packageName) == 0 }
        assertEquals(emptyList<String>(), missingStrings)
        val missingPlurals = Res.allPluralStringResources.keys.filter { context.resources.getIdentifier(it, "plurals", context.packageName) == 0 }
        assertEquals(emptyList<String>(), missingPlurals)
    }
}
