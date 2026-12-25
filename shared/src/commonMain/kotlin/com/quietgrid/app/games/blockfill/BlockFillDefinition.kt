package com.quietgrid.app.games.blockfill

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
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.screens.EndlessModeCopy
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_endless_best_value
import com.quietgrid.shared.resources.blockfill_endless_description
import com.quietgrid.shared.resources.blockfill_endless_label
import com.quietgrid.shared.resources.blockfill_endless_stats_best_level
import com.quietgrid.shared.resources.blockfill_endless_stats_best_score
import com.quietgrid.shared.resources.blockfill_endless_stats_title
import com.quietgrid.shared.resources.blockfill_loss_rule_failure_body
import com.quietgrid.shared.resources.blockfill_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.blockfill_loss_rule_failure_title
import com.quietgrid.shared.resources.blockfill_multiplier_value
import org.jetbrains.compose.resources.StringResource

object BlockFillDefinition : GameDefinition {
    override val id = GameId.BLOCKFILL
    override val capabilities = GameCapabilities()
    override val abandonedCopy = LossCopy(Res.string.blockfill_loss_rule_failure_eyebrow, Res.string.blockfill_loss_rule_failure_title, Res.string.blockfill_loss_rule_failure_body)
    override val quickStart = BlockFillQuickStart
    override val endlessCopy = EndlessModeCopy(
        label = Res.string.blockfill_endless_label,
        description = Res.string.blockfill_endless_description,
        bestValue = Res.string.blockfill_endless_best_value,
        statsTitle = Res.string.blockfill_endless_stats_title,
        statsBestScore = Res.string.blockfill_endless_stats_best_score,
        statsBestLevel = Res.string.blockfill_endless_stats_best_level,
        bestLevelFormat = Res.string.blockfill_multiplier_value,
    )
    override val iconHue = Color(0xFF2E8C80)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(1.5f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphRect(9f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.EMPTY),
        GlyphRect(16.5f, 1.5f, 6f, 6f, 1.5f, GlyphPaint.ACCENT),
        GlyphRect(1.5f, 9f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(9f, 9f, 6f, 6f, 1.5f, GlyphPaint.ACCENT),
        GlyphRect(16.5f, 9f, 6f, 6f, 1.5f, GlyphPaint.ACCENT),
        GlyphRect(1.5f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(9f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
        GlyphRect(16.5f, 16.5f, 6f, 6f, 1.5f, GlyphPaint.NEUTRAL),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = blockFillDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        BlockFillHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        BlockFillPlayScreen(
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
