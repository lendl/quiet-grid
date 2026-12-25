package com.quietgrid.app.games.animaldoku

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.ChallengerEndCopy
import com.quietgrid.app.games.ChallengerSpec
import com.quietgrid.app.games.GameCapabilities
import com.quietgrid.app.games.GameDefinition
import com.quietgrid.app.games.GameFinish
import com.quietgrid.app.games.LossCopy
import com.quietgrid.app.games.PlayRequest
import com.quietgrid.app.ui.components.GlyphOval
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.screens.AnalyzerHandoff
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.animaldoku_challenger_result_lives_exhausted_body
import com.quietgrid.shared.resources.animaldoku_loss_rule_failure_body
import com.quietgrid.shared.resources.animaldoku_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.animaldoku_loss_rule_failure_title
import com.quietgrid.shared.resources.challenger_result_lives_exhausted_title
import org.jetbrains.compose.resources.StringResource

object AnimalDokuDefinition : GameDefinition {
    override val id = GameId.ANIMALDOKU
    override val capabilities = GameCapabilities(
        hints = true,
    )
    override val challenger = ChallengerSpec(
        config = ANIMALDOKU_CHALLENGER_CONFIG,
        endCopy = mapOf(
            "lives_exhausted" to ChallengerEndCopy(Res.string.challenger_result_lives_exhausted_title, Res.string.animaldoku_challenger_result_lives_exhausted_body),
        ),
        playScreen = { onFinished -> AnimalDokuChallengerPlayScreen(onFinished = onFinished) },
    )
    override val abandonedCopy = LossCopy(Res.string.animaldoku_loss_rule_failure_eyebrow, Res.string.animaldoku_loss_rule_failure_title, Res.string.animaldoku_loss_rule_failure_body)
    override val analyzerScreen: @Composable (String?) -> Unit = { snapshot -> AnimalDokuAnalyzerScreen(snapshot = snapshot) }
    override val quickStart = AnimalDokuQuickStart
    override val iconHue = Color(0xFFC25E3C)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(1.5f, 1.5f, 9.5f, 9.5f, 2f, GlyphPaint.ACCENT),
        GlyphOval(6.25f, 7.6f, 2.1f, 1.7f, GlyphPaint.CUTOUT),
        GlyphOval(3.9f, 4.6f, 1f, 1f, GlyphPaint.CUTOUT),
        GlyphOval(6.25f, 3.8f, 1f, 1f, GlyphPaint.CUTOUT),
        GlyphOval(8.6f, 4.6f, 1f, 1f, GlyphPaint.CUTOUT),
        GlyphRect(13f, 1.5f, 9.5f, 9.5f, 2f, GlyphPaint.NEUTRAL),
        GlyphRect(1.5f, 13f, 9.5f, 9.5f, 2f, GlyphPaint.NEUTRAL),
        GlyphRect(13f, 13f, 9.5f, 9.5f, 2f, GlyphPaint.EMPTY),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = animalDokuDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        AnimalDokuHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        AnimalDokuPlayScreen(
            difficulty = request.difficulty,
            resume = request.resume,
            dailyDate = request.dailyDate,
            journey = request.journey,
            onRestarted = request.onRestarted,
            onBack = request.onBack,
            onFinished = { result ->
                if (!result.solved) AnalyzerHandoff.set(result.analyzerSnapshot)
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
                        journeySignals = result.journeySignals,
                    ),
                )
            },
        )
    }
}
