package com.quietgrid.app.games.minesweeper

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameCapabilities
import com.quietgrid.app.games.GameDefinition
import com.quietgrid.app.games.GameFinish
import com.quietgrid.app.games.LossCopy
import com.quietgrid.app.games.PlayRequest
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphPath
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.components.GlyphText
import com.quietgrid.app.ui.minesweeper.MINESWEEPER_START_INPUT_MODES
import com.quietgrid.app.ui.screens.EndlessModeCopy
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_endless_best_value
import com.quietgrid.shared.resources.minesweeper_endless_description
import com.quietgrid.shared.resources.minesweeper_endless_label
import com.quietgrid.shared.resources.minesweeper_endless_stats_best_ring
import com.quietgrid.shared.resources.minesweeper_endless_stats_best_score
import com.quietgrid.shared.resources.minesweeper_endless_stats_title
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_body
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_title
import org.jetbrains.compose.resources.StringResource

object MinesweeperDefinition : GameDefinition {
    override val id = GameId.MINESWEEPER
    override val capabilities = GameCapabilities(
        hints = true,
        pinchZoom = true,
    )
    override val abandonedCopy = LossCopy(Res.string.minesweeper_loss_rule_failure_eyebrow, Res.string.minesweeper_loss_rule_failure_title, Res.string.minesweeper_loss_rule_failure_body)
    override val quickStart = MinesweeperQuickStart
    override val startInputModes = MINESWEEPER_START_INPUT_MODES
    override val endlessCopy = EndlessModeCopy(
        label = Res.string.minesweeper_endless_label,
        description = Res.string.minesweeper_endless_description,
        bestValue = Res.string.minesweeper_endless_best_value,
        statsTitle = Res.string.minesweeper_endless_stats_title,
        statsBestScore = Res.string.minesweeper_endless_stats_best_score,
        statsBestLevel = Res.string.minesweeper_endless_stats_best_ring,
        bestLevelFormat = null,
    )
    override val iconHue = Color(0xFF697789)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(1.5f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphRect(9f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphRect(16.5f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(1.5f, 9f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphText(4.5f, 12.2f, "1", 4.6f, GlyphPaint.MARK),
        GlyphRect(9f, 9f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphText(12f, 12.2f, "2", 4.6f, GlyphPaint.MARK),
        GlyphRect(16.5f, 9f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(1.5f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(9f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(16.5f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.ACCENT),
        GlyphRect(18.1f, 17.7f, 0.9f, 3.9f, 0f, GlyphPaint.CUTOUT),
        GlyphPath("M19 17.7 L21.6 18.9 L19 20.1 Z", GlyphPaint.CUTOUT),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = minesweeperDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        MinesweeperHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        MinesweeperPlayScreen(
            difficulty = request.difficulty,
            resume = request.resume,
            onBack = request.onBack,
            onFinished = { result ->
                request.onFinished(
                    GameFinish(
                        difficulty = result.difficulty,
                        solved = result.solved,
                        score = result.score,
                        accuracyPct = 100,
                        elapsedSeconds = result.elapsedSeconds,
                        isFirstSolve = result.isFirstSolve,
                        isNewHighScore = result.isNewHighScore,
                        lossReason = result.lossReason,
                    ),
                )
            },
        )
    }
}
