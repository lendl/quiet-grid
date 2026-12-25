package com.quietgrid.app.games.arrowescape

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.engine.arrowescape.ArrowEscapePieceData
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h844dp-port")
class ArrowEscapeGridTapTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val puzzle = ArrowEscapePuzzleEntry(
        id = "edge",
        difficulty = "easy",
        rows = 2,
        cols = 2,
        pieces = listOf(
            ArrowEscapePieceData(cells = listOf(listOf(0, 0), listOf(0, 1)), headDirection = "right"),
            ArrowEscapePieceData(cells = listOf(listOf(1, 0), listOf(1, 1)), headDirection = "right"),
        ),
    )

    private fun showBoard(onPieceTap: (Int) -> Unit = {}) {
        composeRule.setContent {
            MaterialTheme {
                Box(Modifier.size(400.dp, 200.dp)) {
                    PuzzleBoardContainer(visible = true, playFresh = false, zoomable = true, showFrame = false) {
                        ArrowEscapeGrid(
                            puzzle = puzzle,
                            removedIndices = emptySet(),
                            wrongIndices = emptySet(),
                            selectedIndex = null,
                            lastTap = null,
                            visibleBounds = null,
                            onRequestPan = {},
                            onPieceTap = onPieceTap,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `the board takes its whole space with no room kept for edge taps`() {
        showBoard()

        val board = composeRule.onNodeWithTag(ARROW_ESCAPE_BOARD_TAG).getBoundsInRoot()

        assertEquals(192f, (board.bottom - board.top).value, 1f)
    }

    @Test
    fun `a tap just outside the board edge picks the arrow at that edge`() {
        val tapped = mutableListOf<Int>()
        showBoard { tapped += it }

        composeRule.onNodeWithTag(ARROW_ESCAPE_BOARD_TAG).performTouchInput {
            click(Offset(-6.dp.toPx(), height / 4f))
        }
        composeRule.waitForIdle()

        assertEquals(listOf(0), tapped)
    }
}
