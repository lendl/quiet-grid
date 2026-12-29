package com.quietgrid.app.games.arrowescape

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.quietgrid.engine.arrowescape.ArrowEscapePieceData
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h844dp-port")
class ArrowEscapeAutoPanTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val puzzle = ArrowEscapePuzzleEntry(
        id = "cover",
        difficulty = "easy",
        rows = 2,
        cols = 2,
        pieces = listOf(
            ArrowEscapePieceData(cells = listOf(listOf(0, 0), listOf(0, 1)), headDirection = "right"),
            ArrowEscapePieceData(cells = listOf(listOf(1, 0), listOf(1, 1)), headDirection = "right"),
        ),
    )

    private val panRequests = mutableListOf<Offset?>()

    private fun showBoard(visibleBounds: Rect) {
        composeRule.setContent {
            MaterialTheme {
                Box(Modifier.size(400.dp, 200.dp)) {
                    ArrowEscapeGrid(
                        puzzle = puzzle,
                        removedIndices = emptySet(),
                        wrongIndices = emptySet(),
                        selectedIndex = null,
                        lastTap = null,
                        visibleBounds = visibleBounds,
                        onRequestPan = { panRequests += it },
                        onPieceTap = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `a view without any arrow asks to pan to one`() {
        showBoard(visibleBounds = Rect(5_000f, 5_000f, 10_000f, 10_000f))

        assertNotNull(panRequests.last())
    }

    @Test
    fun `an arrow in view keeps the board still`() {
        showBoard(visibleBounds = Rect(0f, 0f, 10_000f, 10_000f))

        assertNull(panRequests.last())
    }
}
