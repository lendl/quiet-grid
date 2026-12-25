package com.quietgrid.app.games.arrowescape

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.LocalBoardCoveredArea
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

    private var coveredArea by mutableStateOf<Rect?>(null)
    private val panRequests = mutableListOf<Offset?>()

    private fun showBoard() {
        composeRule.setContent {
            MaterialTheme {
                Box(Modifier.size(400.dp, 200.dp)) {
                    CompositionLocalProvider(LocalBoardCoveredArea provides coveredArea) {
                        ArrowEscapeGrid(
                            puzzle = puzzle,
                            removedIndices = emptySet(),
                            wrongIndices = emptySet(),
                            selectedIndex = null,
                            lastTap = null,
                            visibleBounds = Rect(0f, 0f, 10_000f, 10_000f),
                            onRequestPan = { panRequests += it },
                            onPieceTap = {},
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun coverBoard(topFraction: Float) {
        val board = composeRule.onNodeWithTag(ARROW_ESCAPE_BOARD_TAG).getBoundsInRoot()
        coveredArea = with(composeRule.density) {
            val top = board.top.toPx()
            Rect(board.left.toPx(), top, board.right.toPx(), top + (board.bottom.toPx() - top) * topFraction)
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `arrows hidden under a floating strip count as out of view`() {
        showBoard()

        coverBoard(topFraction = 1f)

        assertNotNull(panRequests.last())
    }

    @Test
    fun `an arrow left uncovered by the strip keeps the board still`() {
        showBoard()

        coverBoard(topFraction = 0.5f)

        assertNull(panRequests.last())
    }
}
