package com.quietgrid.app.ui.yearreview

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.quietgrid.app.ui.setContentWithGraph
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class YearBookTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val paper = BookPaper(Color.White, Color.White, Color.Black, Color.Black, 0f)

    private fun pageAfter(startPage: Int, touch: TouchInjectionScope.() -> Unit): Int {
        val state = YearBookState(pageCount = 3, startPage = startPage)
        composeRule.setContentWithGraph {
            YearBook(state, paperOf = { paper }, Modifier.fillMaxSize().testTag("book")) { page, _ -> Text("$page") }
        }
        composeRule.onNodeWithTag("book").performTouchInput(touch)
        composeRule.waitForIdle()
        return state.page
    }

    private fun TouchInjectionScope.slowDrag(from: Float, to: Float) {
        down(Offset(width * from, centerY))
        repeat(20) { step -> moveTo(Offset(width * (from + (to - from) * (step + 1) / 20), centerY), delayMillis = 50) }
        advanceEventTime(500)
        up()
    }

    @Test
    fun aLongDragToTheLeftTurnsToTheNextPage() {
        assertEquals(1, pageAfter(0) { slowDrag(0.9f, 0.3f) })
    }

    @Test
    fun aShortDragFallsBackToTheSamePage() {
        assertEquals(0, pageAfter(0) { slowDrag(0.9f, 0.78f) })
    }

    @Test
    fun aLongDragToTheRightTurnsBack() {
        assertEquals(1, pageAfter(2) { slowDrag(0.2f, 0.8f) })
    }

    @Test
    fun aTapOnTheLeftSideTurnsBack() {
        assertEquals(0, pageAfter(1) { down(Offset(width * 0.1f, centerY)); up() })
    }

    @Test
    fun aTapOnTheLastPageStaysThere() {
        assertEquals(2, pageAfter(2) { down(Offset(width * 0.8f, centerY)); up() })
    }
}
