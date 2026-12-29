package com.quietgrid.app.ui.play

import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.quietgrid.app.R
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.GamePlayPreferences
import com.quietgrid.app.data.ScreenRotation
import com.quietgrid.app.ui.components.LocalBoardRestingInsets
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.setContentWithGraph
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_quickstart_bullet_1
import com.quietgrid.shared.resources.minesweeper_quickstart_goal
import com.quietgrid.shared.resources.minesweeper_quickstart_hook
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
class GamePlayScaffoldTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `small phone upright keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = false)

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `normal phone upright keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = false)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `small phone sideways keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = true)

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `normal phone sideways keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `tablet landscape keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = true)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `tablet upright keeps the board still and uncovered`() = assertHintLeavesBoardAlone(hintBesideBoard = false)

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `rules button opens the picture rules and a tap closes them`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(gameId = GameId.TAKUZU, timer = null, onBack = {}, onEndPuzzle = {}, board = { Box(Modifier.fillMaxSize()) })
            }
        }
        val activity = composeRule.activity

        composeRule.onNodeWithContentDescription(activity.getString(R.string.common_rules)).performClick()

        composeRule.onNodeWithTag(PLAY_RULES_TAG).assertIsDisplayed()
        listOf(R.string.takuzu_rule_1_title, R.string.takuzu_rule_2_title, R.string.takuzu_rule_3_title)
            .forEach { composeRule.onNodeWithText(activity.getString(it)).assertIsDisplayed() }

        composeRule.onNodeWithTag(PLAY_RULES_TAG).performClick()

        composeRule.onNodeWithTag(PLAY_RULES_TAG).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `full rules opens the game's rules page`() {
        var openedRulesFor: GameId? = null
        composeRule.setContentWithGraph {
            MaterialTheme {
                CompositionLocalProvider(LocalOpenGameRules provides { gameId -> openedRulesFor = gameId }) {
                    GamePlayScaffold(gameId = GameId.TAKUZU, timer = null, onBack = {}, onEndPuzzle = {}, board = { Box(Modifier.fillMaxSize()) })
                }
            }
        }
        val activity = composeRule.activity

        composeRule.onNodeWithContentDescription(activity.getString(R.string.common_rules)).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.play_full_rules)).performClick()

        assertEquals(GameId.TAKUZU, openedRulesFor)
        composeRule.onNodeWithTag(PLAY_RULES_TAG).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `hint and rules never show at the same time`() {
        var hintActive by mutableStateOf(true)
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.TAKUZU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = hintActive, busy = false, contentDescription = "hint", onClick = { hintActive = !hintActive }),
                    hintMessage = PlayHintMessage("No three in a row", "Place a 0 in row 3."),
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        val activity = composeRule.activity
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(activity.getString(R.string.common_rules)).performClick()
        composeRule.onNodeWithTag(PLAY_RULES_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertDoesNotExist()

        composeRule.onNodeWithContentDescription("hint").performClick()
        composeRule.onNodeWithTag(PLAY_RULES_TAG).assertDoesNotExist()
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertIsDisplayed()
        assertTrue(hintActive)
    }

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `sideways game without controls stacks the strip and the hint beside the board`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.MINESWEEPER,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = true, busy = false, contentDescription = "hint", onClick = {}),
                    hintMessage = PlayHintMessage("Guaranteed safe tile", "Reveal the highlighted tile."),
                    info = listOf(InfoItem.Label("12 mines left")),
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val strip = composeRule.onNodeWithText("12 mines left").getBoundsInRoot()
        val hint = composeRule.onNodeWithTag(PLAY_HINT_TAG).getBoundsInRoot()
        assertTrue(strip.left >= board.right, "strip $strip not beside board $board")
        assertTrue(hint.top >= strip.bottom, "hint $hint not under strip $strip")
        assertEquals(strip.left.value, hint.left.value, 1f)
    }

    private fun showFillingBoard() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.MINESWEEPER,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    info = listOf(InfoItem.Label("1 cleared")),
                    boardFillsSlot = true,
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `a filling board takes the whole height below the strip`() {
        showFillingBoard()
        val root = composeRule.onRoot().getBoundsInRoot()
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()

        assertEquals((root.top + 96.dp).value, board.top.value, 1f)
        assertEquals((root.bottom - 16.dp).value, board.bottom.value, 1f)
    }

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `a filling board takes the width beside the strip`() {
        showFillingBoard()
        val root = composeRule.onRoot().getBoundsInRoot()
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val strip = composeRule.onNodeWithText("1 cleared").getBoundsInRoot()

        assertEquals((root.top + 8.dp).value, board.top.value, 1f)
        assertEquals((root.bottom - 8.dp).value, board.bottom.value, 1f)
        assertTrue(strip.left >= board.right, "strip $strip not beside board $board")
        assertTrue(board.right >= root.right - phoneLandscapePanelWidth(844.dp) - 16.dp - 1.dp, "board $board")
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `a rules override replaces the game's rules`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.TAKUZU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    rulesContent = QuickStartContent(
                        goalRes = Res.string.minesweeper_quickstart_goal,
                        bulletRes = listOf(Res.string.minesweeper_quickstart_bullet_1),
                        hookRes = Res.string.minesweeper_quickstart_hook,
                        steps = emptyList(),
                    ),
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        val activity = composeRule.activity

        composeRule.onNodeWithContentDescription(activity.getString(R.string.common_rules)).performClick()

        composeRule.onNodeWithText(activity.getString(R.string.minesweeper_quickstart_goal)).assertIsDisplayed()
        composeRule.onNodeWithText(activity.getString(R.string.takuzu_rule_1_title)).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `board without a dock sits in the middle of the page`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(gameId = GameId.TAKUZU, timer = null, onBack = {}, onEndPuzzle = {}, board = { Box(Modifier.fillMaxSize()) })
            }
        }
        val root = composeRule.onRoot().getBoundsInRoot()
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val pageMiddle = (root.top + root.bottom) / 2
        val boardMiddle = (board.top + board.bottom) / 2
        assertEquals(pageMiddle.value, boardMiddle.value, 1f)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `closing the hint card keeps the hint and the hint button brings the card back`() {
        var hintActive by mutableStateOf(true)
        var toggles = 0
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.TAKUZU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = hintActive, busy = false, contentDescription = "hint", onClick = {
                        toggles++
                        hintActive = !hintActive
                    }),
                    hintMessage = PlayHintMessage("No three in a row", "Place a 0 in row 3."),
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }

        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.common_close)).performClick()
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertDoesNotExist()
        assertEquals(0, toggles)

        composeRule.onNodeWithContentDescription("hint").performClick()
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertIsDisplayed()
        assertEquals(0, toggles)

        composeRule.onNodeWithContentDescription("hint").performClick()
        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertDoesNotExist()
        assertEquals(1, toggles)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `tight small phone shows only the hint title and expands it on tap`() {
        val title = "Hidden single: 5"
        val body = "Row 3 has only one cell left where a 5 can go, so the 5 must go in r3c7."
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.SUDOKU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = true, busy = false, contentDescription = "hint", onClick = {}),
                    hintMessage = PlayHintMessage(title, body),
                    dockHeight = { 220.dp },
                    dock = { Box(Modifier.fillMaxSize()) },
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        val collapsed = composeRule.onNodeWithTag(PLAY_HINT_TAG).getBoundsInRoot()
        val titleBounds = composeRule.onNodeWithText(title, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(titleBounds.bottom <= collapsed.bottom + 1.dp, "title $titleBounds is cut by the card $collapsed")
        assertTrue(composeRule.onAllNodesWithText(body, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(), "collapsed hint still shows the body")

        composeRule.onNodeWithTag(PLAY_HINT_TAG).performClick()

        val expanded = composeRule.onNodeWithTag(PLAY_HINT_TAG).getBoundsInRoot()
        assertTrue(expanded.bottom > collapsed.bottom, "hint did not expand: $collapsed -> $expanded")
        composeRule.onNodeWithText(body, useUnmergedTree = true).assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `tight hint keeps the whole title and cuts the description instead`() {
        val title = "Naked pair in row 3 removes 4 and 7 from every other cell in that row"
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.SUDOKU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = true, busy = false, contentDescription = "hint", onClick = {}),
                    hintMessage = PlayHintMessage(title, "Cells r3c2 and r3c8 can only hold 4 or 7, so no other cell in row 3 can hold either digit."),
                    dockHeight = { 220.dp },
                    dock = { Box(Modifier.fillMaxSize()) },
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        val card = composeRule.onNodeWithTag(PLAY_HINT_TAG).getBoundsInRoot()
        val titleNode = composeRule.onNodeWithText(title, useUnmergedTree = true)
        val titleBounds = titleNode.getUnclippedBoundsInRoot()
        assertTrue(titleBounds.bottom <= card.bottom + 1.dp, "title $titleBounds is cut by the card $card")
        val layouts = mutableListOf<TextLayoutResult>()
        titleNode.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val titleLayout = layouts.single()
        assertTrue(titleLayout.lineCount >= 2, "title did not wrap")
        assertFalse(titleLayout.isLineEllipsized(titleLayout.lineCount - 1), "title was ellipsized")
    }

    @Test
    @Config(qualifiers = "sw390dp-w390dp-h844dp-port")
    fun `portrait-only game locks a phone to portrait and restores it on leave`() {
        var showGame by mutableStateOf(true)
        composeRule.setContentWithGraph {
            MaterialTheme {
                if (showGame) {
                    GamePlayScaffold(
                        gameId = GameId.WORDGUESS,
                        timer = null,
                        onBack = {},
                        onEndPuzzle = {},
                        phonePortraitOnly = true,
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT, composeRule.activity.requestedOrientation)

        showGame = false
        composeRule.waitForIdle()

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, composeRule.activity.requestedOrientation)
    }

    @Test
    @Config(qualifiers = "sw800dp-w1280dp-h800dp-land")
    fun `portrait-only game leaves tablets free to rotate`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.WORDGUESS,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    phonePortraitOnly = true,
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, composeRule.activity.requestedOrientation)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `hidden hints and timer leave the top bar without them`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(GamePlayPreferences(showTimer = false, showHints = false)) {
                    GamePlayScaffold(
                        gameId = GameId.TAKUZU,
                        timer = PlayTimer.Elapsed(75),
                        onBack = {},
                        onEndPuzzle = {},
                        hint = PlayHintAction(active = false, busy = false, contentDescription = "hint", onClick = {}),
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("hint").assertDoesNotExist()
        composeRule.onNodeWithText("1:15").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `countdown stays visible when the timer is hidden`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(GamePlayPreferences(showTimer = false)) {
                    GamePlayScaffold(
                        gameId = GameId.SUDOKU,
                        timer = PlayTimer.Countdown(75),
                        onBack = {},
                        onEndPuzzle = {},
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
        composeRule.onNodeWithText("1:15").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "sw800dp-w1280dp-h800dp-land")
    fun `sideways preference locks the screen sideways and restores it on leave`() {
        var showGame by mutableStateOf(true)
        composeRule.setContentWithGraph {
            MaterialTheme {
                if (showGame) {
                    ProvideGamePlayPreferences(GamePlayPreferences(rotation = ScreenRotation.LANDSCAPE)) {
                        GamePlayScaffold(gameId = GameId.SUDOKU, timer = null, onBack = {}, onEndPuzzle = {}, board = { Box(Modifier.fillMaxSize()) })
                    }
                }
            }
        }
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE, composeRule.activity.requestedOrientation)

        showGame = false
        composeRule.waitForIdle()

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, composeRule.activity.requestedOrientation)
    }

    @Test
    @Config(qualifiers = "sw390dp-w390dp-h844dp-port")
    fun `portrait-only game stays upright on a phone even with a sideways preference`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(GamePlayPreferences(rotation = ScreenRotation.LANDSCAPE)) {
                    GamePlayScaffold(
                        gameId = GameId.WORDGUESS,
                        timer = null,
                        onBack = {},
                        onEndPuzzle = {},
                        phonePortraitOnly = true,
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT, composeRule.activity.requestedOrientation)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `end puzzle without confirmation ends right away`() {
        var ended = false
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(GamePlayPreferences(confirmEndPuzzle = false)) {
                    GamePlayScaffold(gameId = GameId.SUDOKU, timer = null, onBack = {}, onEndPuzzle = { ended = true }, board = { Box(Modifier.fillMaxSize()) })
                }
            }
        }
        val activity = composeRule.activity
        composeRule.onNodeWithContentDescription(activity.getString(R.string.result_more_options)).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.common_end_puzzle)).performClick()
        composeRule.waitForIdle()

        assertTrue(ended)
    }

    @Test
    @Config(qualifiers = "w844dp-h390dp-land")
    fun `left-handed sideways phone moves the rail to the right of the board`() {
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(GamePlayPreferences(leftHanded = true)) {
                    GamePlayScaffold(
                        gameId = GameId.SUDOKU,
                        timer = null,
                        onBack = {},
                        onEndPuzzle = {},
                        dockHeight = { 120.dp },
                        dock = { Box(Modifier.fillMaxWidth().height(40.dp)) },
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
        val activity = composeRule.activity
        val back = composeRule.onNodeWithContentDescription(activity.getString(R.string.common_back)).getBoundsInRoot()
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()

        assertTrue(back.left >= board.right, "back button should sit right of the board")
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `a page-filling viewport runs from the top bar to the bottom without a strip`() {
        showPageFillingBoard()
        val root = composeRule.onRoot().getBoundsInRoot()
        val viewport = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()

        assertEquals((root.top + 56.dp).value, viewport.top.value, 1f)
        assertEquals(root.bottom.value, viewport.bottom.value, 1f)
        assertEquals(root.left.value, viewport.left.value, 1f)
        composeRule.onNodeWithText("3 / 40").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `a page-filling viewport keeps the resting board where a normal board sits`() {
        showPageFillingBoard()
        val root = composeRule.onRoot().getBoundsInRoot()
        val resting = composeRule.onNodeWithTag(RESTING_BOARD_TAG).getBoundsInRoot()

        assertEquals((root.left + 16.dp).value, resting.left.value, 1f)
        assertEquals((root.right - 16.dp).value, resting.right.value, 1f)
        assertEquals(((root.top + root.bottom) / 2).value, ((resting.top + resting.bottom) / 2).value, 1f)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `a page-filling viewport on a sideways tablet has no strip and centers the resting board`() {
        showPageFillingBoard()
        val root = composeRule.onRoot().getBoundsInRoot()
        val viewport = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val resting = composeRule.onNodeWithTag(RESTING_BOARD_TAG).getBoundsInRoot()

        composeRule.onNodeWithText("3 / 40").assertDoesNotExist()
        assertEquals((root.top + 80.dp).value, viewport.top.value, 1f)
        assertEquals(root.right.value, viewport.right.value, 1f)
        assertEquals(root.bottom.value, viewport.bottom.value, 1f)
        assertEquals((root.left + 32.dp).value, resting.left.value, 1f)
        assertEquals((root.right - 32.dp).value, resting.right.value, 1f)
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `a page-filling viewport on a sideways phone has no strip and centers the resting board`() {
        showPageFillingBoard()
        val viewport = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val resting = composeRule.onNodeWithTag(RESTING_BOARD_TAG).getBoundsInRoot()

        composeRule.onNodeWithText("3 / 40").assertDoesNotExist()
        assertEquals(((viewport.left + viewport.right) / 2).value, ((resting.left + resting.right) / 2).value, 1f)
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `left-handed sideways phone runs a page-filling viewport up to the rail on the right`() {
        showPageFillingBoard(GamePlayPreferences(leftHanded = true))
        val root = composeRule.onRoot().getBoundsInRoot()
        val viewport = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()

        assertEquals((root.right - PLAY_RAIL_WIDTH).value, viewport.right.value, 1f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun `hearts sit between back and the timer when upright`() {
        showBoardWithLives()
        val back = composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.common_back)).getBoundsInRoot()
        val lives = composeRule.onNodeWithTag(PLAY_LIVES_TAG).getBoundsInRoot()
        val timer = composeRule.onNodeWithText("1:15").getBoundsInRoot()

        assertTrue(lives.left >= back.right, "lives $lives overlap back $back")
        assertTrue(lives.right <= timer.left, "lives $lives overlap timer $timer")
        assertTrue(lives.bottom <= 52.dp, "lives $lives not in the top bar")
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `the strip keeps the other items when the hearts move to the top bar`() {
        showBoardWithLives()
        val strip = composeRule.onNodeWithText("3 / 40").getBoundsInRoot()

        assertTrue(strip.top >= 56.dp && strip.bottom <= 96.dp, "strip item $strip not in the strip")
    }

    @Test
    @Config(qualifiers = "w568dp-h320dp-land")
    fun `hearts sit in the rail between the timer and the rules button on a small sideways phone`() {
        showBoardWithLives()
        val board = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val lives = composeRule.onNodeWithTag(PLAY_LIVES_TAG).getBoundsInRoot()
        val timer = composeRule.onNodeWithText("1:15").getBoundsInRoot()
        val rules = composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.common_rules)).getBoundsInRoot()

        assertTrue(lives.right <= board.left, "lives $lives not beside board $board")
        assertTrue(lives.top >= timer.bottom, "lives $lives overlap timer $timer")
        assertTrue(lives.bottom <= rules.top, "lives $lives overlap rules $rules")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `hearts sit in the top bar on a sideways tablet`() {
        showBoardWithLives()
        val lives = composeRule.onNodeWithTag(PLAY_LIVES_TAG).getBoundsInRoot()
        val timer = composeRule.onNodeWithText("1:15").getBoundsInRoot()

        assertTrue(lives.bottom <= 80.dp, "lives $lives not in the top bar")
        assertTrue(lives.right <= timer.left, "lives $lives overlap timer $timer")
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-port")
    fun `a page-filling board moves the strip items to the menu`() {
        showBoardWithLives(fillsPage = true, playContext = PlayContext(dailyKey = "2026-12-27"))
        val activity = composeRule.activity
        val label = activity.getString(R.string.daily_banner, "2026-12-27")
        composeRule.onNodeWithText(label).assertDoesNotExist()

        composeRule.onNodeWithContentDescription(activity.getString(R.string.result_more_options)).performClick()

        composeRule.onNodeWithText(label).assertIsDisplayed()
        composeRule.onNodeWithText("3 / 40").assertIsDisplayed()
    }

    private fun showBoardWithLives(fillsPage: Boolean = false, playContext: PlayContext = PlayContext()) {
        composeRule.setContentWithGraph {
            MaterialTheme {
                CompositionLocalProvider(LocalPlayContext provides playContext) {
                    GamePlayScaffold(
                        gameId = GameId.ARROWESCAPE,
                        timer = PlayTimer.Elapsed(75),
                        onBack = {},
                        onEndPuzzle = {},
                        info = listOf(InfoItem.Label("3 / 40"), InfoItem.Lives(3) { Box(Modifier.size(16.dp)) }),
                        boardViewportFillsPage = fillsPage,
                        board = { Box(Modifier.fillMaxSize()) },
                    )
                }
            }
        }
    }

    private fun showPageFillingBoard(preferences: GamePlayPreferences = GamePlayPreferences()) {
        composeRule.setContentWithGraph {
            MaterialTheme {
                ProvideGamePlayPreferences(preferences) {
                    GamePlayScaffold(
                        gameId = GameId.ARROWESCAPE,
                        timer = null,
                        onBack = {},
                        onEndPuzzle = {},
                        info = listOf(InfoItem.Label("3 / 40")),
                        boardViewportFillsPage = true,
                        board = { Box(Modifier.fillMaxSize().padding(LocalBoardRestingInsets.current).testTag(RESTING_BOARD_TAG)) },
                    )
                }
            }
        }
    }

    private fun assertHintLeavesBoardAlone(hintBesideBoard: Boolean) {
        var hintActive by mutableStateOf(false)
        composeRule.setContentWithGraph {
            MaterialTheme {
                GamePlayScaffold(
                    gameId = GameId.TAKUZU,
                    timer = null,
                    onBack = {},
                    onEndPuzzle = {},
                    hint = PlayHintAction(active = hintActive, busy = false, contentDescription = "hint", onClick = { hintActive = !hintActive }),
                    hintMessage = PlayHintMessage("No three in a row", "Place a 0 in row 3 because two 1s already sit next to each other, so the cell beside the pair must be the other digit."),
                    dockHeight = { 120.dp },
                    info = listOf(InfoItem.Label("Tier: Easy"), InfoItem.Label("Solved: 2")),
                    dock = { Box(Modifier.fillMaxWidth().height(96.dp)) },
                    board = { Box(Modifier.fillMaxSize()) },
                )
            }
        }

        val boardBefore = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        hintActive = true
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(PLAY_HINT_TAG).assertIsDisplayed()
        val boardAfter = composeRule.onNodeWithTag(PLAY_BOARD_TAG).getBoundsInRoot()
        val hint = composeRule.onNodeWithTag(PLAY_HINT_TAG).getBoundsInRoot()
        assertEquals(boardBefore, boardAfter)
        assertFalse(overlaps(boardAfter, hint), "hint $hint overlaps board $boardAfter")
        if (hintBesideBoard) {
            assertTrue(hint.left >= boardAfter.right, "hint $hint not beside board $boardAfter")
        } else {
            assertTrue(hint.bottom <= boardAfter.top, "hint $hint not above board $boardAfter")
        }
    }

    private fun overlaps(a: DpRect, b: DpRect): Boolean =
        a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom

    private companion object {
        const val RESTING_BOARD_TAG = "resting_board"
    }
}
