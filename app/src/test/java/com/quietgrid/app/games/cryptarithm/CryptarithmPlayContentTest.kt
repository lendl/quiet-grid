package com.quietgrid.app.games.cryptarithm

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.play.PLAY_BOARD_TAG
import com.quietgrid.app.ui.setContentWithGraph
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_hint_broken_body
import com.quietgrid.shared.resources.cryptarithm_hint_broken_title
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class CryptarithmPlayContentTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val baseState = CryptarithmPlayUiState(
        session = createCryptarithmSession(CRYPTARITHM_MEDIUM_ENTRY),
        difficulty = Difficulty.MEDIUM,
        elapsedSeconds = 0,
        grid = cryptarithmGlyphGrid(CRYPTARITHM_MEDIUM_ENTRY),
        lineEvents = emptyList(),
        flash = null,
        hintCopy = null,
        highlight = null,
        notice = false,
        finishing = null,
        inJourney = false,
        resume = true,
    )

    private val actions = CryptarithmPlayActions(
        onBack = {},
        onEndPuzzle = {},
        onRestart = {},
        onLetter = {},
        onDigit = {},
        onToggleNotes = {},
        onClear = {},
        onUndo = {},
        onHint = {},
        onDismissHint = {},
    )

    private fun withHint(state: CryptarithmPlayUiState) = state.copy(
        hintCopy = CryptarithmHintCopy(Res.string.cryptarithm_hint_broken_title, Res.string.cryptarithm_hint_broken_body, emptyList()),
        highlight = CryptarithmHighlight(setOf(0), emptySet()),
    )

    private fun withNotice(state: CryptarithmPlayUiState) = state.copy(notice = true)

    private fun withFlash(state: CryptarithmPlayUiState) = state.copy(flash = CryptarithmFlash(1, 'D'))

    private fun assertBoardStill(change: (CryptarithmPlayUiState) -> CryptarithmPlayUiState) {
        var state by mutableStateOf(baseState)
        composeRule.setContentWithGraph {
            MaterialTheme { CryptarithmPlayContent(state, actions) }
        }
        val before = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()

        state = change(state)
        composeRule.waitForIdle()

        assertEquals(before, composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot())
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `small phone upright keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `normal phone upright keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `small phone sideways keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `normal phone sideways keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `tablet landscape keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `tablet upright keeps the board still when the hint opens`() = assertBoardStill(::withHint)

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `small phone upright keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `normal phone upright keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `small phone sideways keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `normal phone sideways keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `tablet landscape keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `tablet upright keeps the board still when the notice shows`() = assertBoardStill(::withNotice)

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `small phone upright keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `normal phone upright keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `small phone sideways keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `normal phone sideways keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `tablet landscape keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `tablet upright keeps the board still when a letter flashes`() = assertBoardStill(::withFlash)
}
