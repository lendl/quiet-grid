package com.quietgrid.app.games.cryptarithm

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.ChallengerEndCopy
import com.quietgrid.app.games.ChallengerSpec
import com.quietgrid.app.games.GameCapabilities
import com.quietgrid.app.games.GameDefinition
import com.quietgrid.app.games.GameFinish
import com.quietgrid.app.games.PlayRequest
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphPath
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.components.GlyphText
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_challenger_result_hearts_exhausted_body
import com.quietgrid.shared.resources.cryptarithm_challenger_result_hearts_exhausted_title
import org.jetbrains.compose.resources.StringResource

object CryptarithmDefinition : GameDefinition {
    override val id = GameId.CRYPTARITHM
    override val capabilities = GameCapabilities(
        hints = true,
        pinchZoom = true,
        mistakeCheck = true,
    )
    override val challenger = ChallengerSpec(
        config = CRYPTARITHM_CHALLENGER_CONFIG,
        endCopy = mapOf(
            "hearts_exhausted" to ChallengerEndCopy(
                Res.string.cryptarithm_challenger_result_hearts_exhausted_title,
                Res.string.cryptarithm_challenger_result_hearts_exhausted_body,
            ),
        ),
        playScreen = { onFinished -> CryptarithmChallengerPlayScreen(onFinished = onFinished) },
    )
    override val quickStart = CryptarithmQuickStart
    override val iconHue = Color(0xFF6E5A8C)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphText(12f, 10f, "AB", 9f, GlyphPaint.ACCENT),
        GlyphPath("M5 16 H19 M5 20 H19", GlyphPaint.LINE, strokeWidth = 1.6f),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = cryptarithmDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        CryptarithmHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        CryptarithmPlayScreen(
            difficulty = request.difficulty,
            resume = request.resume,
            journey = request.journey,
            onRestarted = request.onRestarted,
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
                        journeySignals = result.journeySignals,
                    ),
                )
            },
        )
    }
}
