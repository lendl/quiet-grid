package com.quietgrid.app.games.chimptest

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
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.components.GlyphText
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.challenger_result_lives_exhausted_title
import com.quietgrid.shared.resources.chimp_challenger_description
import com.quietgrid.shared.resources.chimp_challenger_result_lives_exhausted_body
import com.quietgrid.shared.resources.chimp_loss_abandoned_body
import com.quietgrid.shared.resources.chimp_loss_abandoned_title
import com.quietgrid.shared.resources.chimp_loss_rule_failure_body
import com.quietgrid.shared.resources.chimp_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.chimp_loss_rule_failure_title
import com.quietgrid.shared.resources.loss_abandoned_eyebrow
import org.jetbrains.compose.resources.StringResource

object ChimpTestDefinition : GameDefinition {
    override val id = GameId.CHIMPTEST
    override val capabilities = GameCapabilities()
    override val challenger = ChallengerSpec(
        config = CHIMPTEST_CHALLENGER_CONFIG,
        descriptionRes = Res.string.chimp_challenger_description,
        endCopy = mapOf(
            "lives_exhausted" to ChallengerEndCopy(Res.string.challenger_result_lives_exhausted_title, Res.string.chimp_challenger_result_lives_exhausted_body),
        ),
        playScreen = { onFinished -> ChimpTestChallengerPlayScreen(onFinished = onFinished) },
    )
    override val abandonedCopy = LossCopy(Res.string.loss_abandoned_eyebrow, Res.string.chimp_loss_abandoned_title, Res.string.chimp_loss_abandoned_body)
    override val ruleFailureCopy = LossCopy(Res.string.chimp_loss_rule_failure_eyebrow, Res.string.chimp_loss_rule_failure_title, Res.string.chimp_loss_rule_failure_body)
    override val quickStart = ChimpTestQuickStart
    override val iconHue = Color(0xFFB24F7C)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(2f, 2.5f, 7.5f, 7.5f, 1.8f, GlyphPaint.ACCENT),
        GlyphText(5.75f, 6.3f, "1", 5.2f, GlyphPaint.CUTOUT),
        GlyphRect(14.5f, 4.5f, 7.5f, 7.5f, 1.8f, GlyphPaint.NEUTRAL),
        GlyphRect(8.5f, 14.5f, 7.5f, 7.5f, 1.8f, GlyphPaint.NEUTRAL),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = chimpDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        ChimpTestHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        ChimpTestPlayScreen(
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
