package com.quietgrid.app.games.game2048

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
import com.quietgrid.app.ui.components.GlyphText
import com.quietgrid.app.ui.screens.CompletionExtras
import com.quietgrid.app.ui.screens.CompletionHighlight
import com.quietgrid.app.ui.screens.EndlessModeCopy
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.completion_best_tile
import com.quietgrid.shared.resources.game2048_endless_best_value
import com.quietgrid.shared.resources.game2048_endless_description
import com.quietgrid.shared.resources.game2048_endless_label
import com.quietgrid.shared.resources.game2048_endless_stats_best_score
import com.quietgrid.shared.resources.game2048_endless_stats_title
import com.quietgrid.shared.resources.game2048_loss_rule_failure_body
import com.quietgrid.shared.resources.game2048_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.game2048_loss_rule_failure_title
import org.jetbrains.compose.resources.StringResource

object Game2048Definition : GameDefinition {
    override val id = GameId.GAME_2048
    override val capabilities = GameCapabilities(
        scoreOnLossTracked = true,
    )
    override val abandonedCopy = LossCopy(Res.string.game2048_loss_rule_failure_eyebrow, Res.string.game2048_loss_rule_failure_title, Res.string.game2048_loss_rule_failure_body)
    override val quickStart = Game2048QuickStart
    override val endlessCopy = EndlessModeCopy(
        label = Res.string.game2048_endless_label,
        description = Res.string.game2048_endless_description,
        bestValue = Res.string.game2048_endless_best_value,
        statsTitle = Res.string.game2048_endless_stats_title,
        statsBestScore = Res.string.game2048_endless_stats_best_score,
        statsBestLevel = Res.string.completion_best_tile,
        bestLevelFormat = null,
    )
    override val iconHue = Color(0xFFB9822B)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(1.5f, 1.5f, 9.5f, 9.5f, 2f, GlyphPaint.NEUTRAL),
        GlyphText(6.25f, 6.4f, "2", 6f, GlyphPaint.MARK),
        GlyphRect(13f, 1.5f, 9.5f, 9.5f, 2f, GlyphPaint.NEUTRAL),
        GlyphText(17.75f, 6.4f, "2", 6f, GlyphPaint.MARK),
        GlyphRect(1.5f, 13f, 21f, 9.5f, 2f, GlyphPaint.ACCENT),
        GlyphText(12f, 17.9f, "4", 6.5f, GlyphPaint.CUTOUT),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = game2048DifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        Game2048HowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        Game2048PlayScreen(
            difficulty = request.difficulty,
            resume = request.resume,
            onBack = request.onBack,
            onFinished = { result ->
                CompletionExtras.set(CompletionHighlight.BestTile(result.bestTile))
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
