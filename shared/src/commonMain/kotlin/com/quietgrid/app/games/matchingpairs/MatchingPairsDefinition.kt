package com.quietgrid.app.games.matchingpairs

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.ChallengerSpec
import com.quietgrid.app.games.GameCapabilities
import com.quietgrid.app.games.GameDefinition
import com.quietgrid.app.games.GameFinish
import com.quietgrid.app.games.PlayRequest
import com.quietgrid.app.ui.components.GlyphOval
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import org.jetbrains.compose.resources.StringResource

object MatchingPairsDefinition : GameDefinition {
    override val id = GameId.MATCHINGPAIRS
    override val capabilities = GameCapabilities(
        flawlessEligible = true,
        accuracyTracked = true,
    )
    override val challenger = ChallengerSpec(
        config = MATCHINGPAIRS_CHALLENGER_CONFIG,
        playScreen = { onFinished -> MatchingPairsChallengerPlayScreen(onFinished = onFinished) },
    )
    override val quickStart = MatchingPairsQuickStart
    override val iconHue = Color(0xFF8A5CC2)
    override val iconGlyph: List<GlyphShape> = listOf(
        GlyphRect(2f, 2f, 9f, 9f, 2f, GlyphPaint.ACCENT),
        GlyphOval(6.5f, 6.5f, 2.2f, 2.2f, GlyphPaint.CUTOUT),
        GlyphRect(13f, 2f, 9f, 9f, 2f, GlyphPaint.NEUTRAL),
        GlyphRect(2f, 13f, 9f, 9f, 2f, GlyphPaint.NEUTRAL),
        GlyphRect(13f, 13f, 9f, 9f, 2f, GlyphPaint.ACCENT),
        GlyphOval(17.5f, 17.5f, 2.2f, 2.2f, GlyphPaint.CUTOUT),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = matchingPairsDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        MatchingPairsHowToPlay()
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        MatchingPairsPlayScreen(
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
                        accuracyPct = result.accuracyPct,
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
