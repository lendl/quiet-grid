package com.quietgrid.app.games.hexminesweeper

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameCapabilities
import com.quietgrid.app.games.GameDefinition
import com.quietgrid.app.games.GameFinish
import com.quietgrid.app.games.LossCopy
import com.quietgrid.app.games.PlayRequest
import com.quietgrid.app.games.minesweeper.MinesweeperHowToPlay
import com.quietgrid.app.ui.components.GlyphPaint
import com.quietgrid.app.ui.components.GlyphPath
import com.quietgrid.app.ui.components.GlyphRect
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.components.GlyphText
import com.quietgrid.app.ui.minesweeper.MINESWEEPER_START_INPUT_MODES
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.hexminesweeper_rule_2_body
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_body
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_eyebrow
import com.quietgrid.shared.resources.minesweeper_loss_rule_failure_title
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.StringResource

private const val ICON_HEX_RADIUS = 3.3f

private fun iconHex(cx: Float, cy: Float, paint: GlyphPaint): GlyphPath {
    val path = (0 until 6).joinToString(" ", postfix = " Z") { i ->
        val angle = PI / 180.0 * (60 * i + 30)
        val x = cx + ICON_HEX_RADIUS * cos(angle).toFloat()
        val y = cy + ICON_HEX_RADIUS * sin(angle).toFloat()
        "${if (i == 0) "M" else "L"}$x $y"
    }
    return GlyphPath(path, paint)
}

object HexMinesweeperDefinition : GameDefinition {
    override val id = GameId.HEXMINESWEEPER
    override val capabilities = GameCapabilities(
        hints = true,
        pinchZoom = true,
    )
    override val ruleFailureCopy = LossCopy(
        Res.string.minesweeper_loss_rule_failure_eyebrow,
        Res.string.minesweeper_loss_rule_failure_title,
        Res.string.minesweeper_loss_rule_failure_body,
    )
    override val quickStart = HexMinesweeperQuickStart
    override val startInputModes = MINESWEEPER_START_INPUT_MODES
    override val iconHue = Color(0xFF5F8288)
    override val iconGlyph: List<GlyphShape> = listOf(
        iconHex(8.88f, 6.6f, GlyphPaint.EMPTY),
        iconHex(15.12f, 6.6f, GlyphPaint.NEUTRAL),
        iconHex(5.76f, 12f, GlyphPaint.EMPTY),
        GlyphText(5.76f, 12.2f, "1", 4.6f, GlyphPaint.MARK),
        iconHex(12f, 12f, GlyphPaint.EMPTY),
        GlyphText(12f, 12.2f, "2", 4.6f, GlyphPaint.MARK),
        iconHex(18.24f, 12f, GlyphPaint.NEUTRAL),
        iconHex(8.88f, 17.4f, GlyphPaint.NEUTRAL),
        iconHex(15.12f, 17.4f, GlyphPaint.ACCENT),
        GlyphRect(13.72f, 15.6f, 0.9f, 3.9f, 0f, GlyphPaint.CUTOUT),
        GlyphPath("M14.62 15.6 L17.22 16.8 L14.62 18 Z", GlyphPaint.CUTOUT),
    )

    override fun difficultyDescriptionRes(difficulty: Difficulty): StringResource = hexMinesweeperDifficultyDescriptionRes(difficulty)

    @Composable
    override fun HowToPlay() {
        MinesweeperHowToPlay(numbersBodyRes = Res.string.hexminesweeper_rule_2_body)
    }

    @Composable
    override fun PlayScreen(request: PlayRequest) {
        HexMinesweeperPlayScreen(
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
