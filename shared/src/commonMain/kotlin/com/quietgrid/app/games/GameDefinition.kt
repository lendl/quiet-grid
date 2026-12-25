package com.quietgrid.app.games

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.session.ChallengerConfig
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.ui.components.GlyphShape
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.screens.EndlessModeCopy
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.challenger_description
import com.quietgrid.shared.resources.challenger_result_puzzles_solved
import com.quietgrid.shared.resources.loss_abandoned_body
import com.quietgrid.shared.resources.loss_abandoned_eyebrow
import com.quietgrid.shared.resources.loss_abandoned_title
import org.jetbrains.compose.resources.StringResource

data class GameCapabilities(
    val hints: Boolean = false,
    val pinchZoom: Boolean = false,
    val mistakeCheck: Boolean = false,
    val phonePortraitOnly: Boolean = false,
    val flawlessEligible: Boolean = false,
    val accuracyTracked: Boolean = false,
    val scoreOnLossTracked: Boolean = false,
    val themed: Boolean = false,
    val alwaysKeepScreenOn: Boolean = false,
)

data class LossCopy(val eyebrowRes: StringResource, val titleRes: StringResource, val bodyRes: StringResource)

private val SHARED_ABANDONED_COPY = LossCopy(
    Res.string.loss_abandoned_eyebrow,
    Res.string.loss_abandoned_title,
    Res.string.loss_abandoned_body,
)

data class InputModeOption(val key: String, val labelRes: StringResource)

data class ChallengerEndCopy(val titleRes: StringResource, val bodyRes: StringResource)

class ChallengerSpec(
    val config: ChallengerConfig,
    val descriptionRes: StringResource = Res.string.challenger_description,
    val puzzlesSolvedLabelRes: StringResource = Res.string.challenger_result_puzzles_solved,
    val endCopy: Map<String, ChallengerEndCopy> = emptyMap(),
    val playScreen: @Composable (onFinished: (ChallengerResult) -> Unit) -> Unit,
)

interface GameDefinition {
    val id: GameId
    val capabilities: GameCapabilities
    val quickStart: QuickStartContent
    val iconHue: Color
    val iconGlyph: List<GlyphShape>
    val challenger: ChallengerSpec?
        get() = null
    val endlessCopy: EndlessModeCopy?
        get() = null
    val abandonedCopy: LossCopy
        get() = SHARED_ABANDONED_COPY
    val ruleFailureCopy: LossCopy?
        get() = null
    val analyzerScreen: (@Composable (snapshot: String?) -> Unit)?
        get() = null
    val startInputModes: List<InputModeOption>
        get() = emptyList()

    fun lossCopy(reason: LossReason): LossCopy =
        if (reason == LossReason.ABANDONED) abandonedCopy else ruleFailureCopy ?: abandonedCopy

    fun difficultyLabelRes(difficulty: Difficulty): StringResource = standardDifficultyLabelRes(difficulty)

    fun difficultyDescriptionRes(difficulty: Difficulty): StringResource

    @Composable
    fun HowToPlay()

    fun journeyLocale(puzzleLanguage: String): String = ""

    fun journeyLocaleOfStop(stopId: String): String? = null

    @Composable
    fun PlayScreen(request: PlayRequest)
}
