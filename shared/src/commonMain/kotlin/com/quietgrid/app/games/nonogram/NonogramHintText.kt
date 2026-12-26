package com.quietgrid.app.games.nonogram

import androidx.compose.runtime.Composable
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nonogram_hint_complete_line_body_one
import com.quietgrid.shared.resources.nonogram_hint_complete_line_body_other
import com.quietgrid.shared.resources.nonogram_hint_complete_line_title
import com.quietgrid.shared.resources.nonogram_hint_contradiction_empty_body
import com.quietgrid.shared.resources.nonogram_hint_contradiction_fill_body
import com.quietgrid.shared.resources.nonogram_hint_contradiction_title
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_body_one
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_body_other
import com.quietgrid.shared.resources.nonogram_hint_forced_empty_title
import com.quietgrid.shared.resources.nonogram_hint_invalid_body
import com.quietgrid.shared.resources.nonogram_hint_invalid_title
import com.quietgrid.shared.resources.nonogram_hint_line_col
import com.quietgrid.shared.resources.nonogram_hint_line_row
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_body_one
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_body_other
import com.quietgrid.shared.resources.nonogram_hint_overlap_fill_title
import com.quietgrid.shared.resources.nonogram_hint_reveal_empty_body
import com.quietgrid.shared.resources.nonogram_hint_reveal_fill_body
import com.quietgrid.shared.resources.nonogram_hint_reveal_title
import com.quietgrid.shared.resources.nonogram_whatif_conclusion_empty_body
import com.quietgrid.shared.resources.nonogram_whatif_conclusion_fill_body
import com.quietgrid.shared.resources.nonogram_whatif_conclusion_title
import com.quietgrid.shared.resources.nonogram_whatif_forced_again_title
import com.quietgrid.shared.resources.nonogram_whatif_forced_body_one
import com.quietgrid.shared.resources.nonogram_whatif_forced_body_other
import com.quietgrid.shared.resources.nonogram_whatif_forced_title
import com.quietgrid.shared.resources.nonogram_whatif_stuck_body
import com.quietgrid.shared.resources.nonogram_whatif_stuck_title
import com.quietgrid.shared.resources.nonogram_whatif_suppose_body
import com.quietgrid.shared.resources.nonogram_whatif_suppose_empty_title
import com.quietgrid.shared.resources.nonogram_whatif_suppose_fill_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun nonogramLineLabel(orientation: String, index: Int): String = stringResource(
    if (orientation == "row") Res.string.nonogram_hint_line_row else Res.string.nonogram_hint_line_col,
    index + 1,
)

@Composable
fun nonogramLineLabel(line: NonogramLine): String = nonogramLineLabel(if (line.isRow) "row" else "col", line.index)

@Composable
private fun countedBody(count: Int, one: StringResource, other: StringResource, label: String): String =
    if (count == 1) stringResource(one, label) else stringResource(other, label, count)

@Composable
fun nonogramHintMessage(hint: NonogramNextMoveHint): PlayHintMessage {
    val label = nonogramLineLabel(hint.lineOrientation, hint.lineIndex)
    return when (hint) {
        is NonogramInvalidBoardHint -> PlayHintMessage(
            stringResource(Res.string.nonogram_hint_invalid_title),
            stringResource(Res.string.nonogram_hint_invalid_body, label),
        )

        is NonogramProgressHint -> when (hint.kind) {
            NonogramHintKind.OVERLAP_FILL -> PlayHintMessage(
                stringResource(Res.string.nonogram_hint_overlap_fill_title),
                countedBody(hint.targetCount, Res.string.nonogram_hint_overlap_fill_body_one, Res.string.nonogram_hint_overlap_fill_body_other, label),
            )
            NonogramHintKind.FORCED_EMPTY -> PlayHintMessage(
                stringResource(Res.string.nonogram_hint_forced_empty_title),
                countedBody(hint.targetCount, Res.string.nonogram_hint_forced_empty_body_one, Res.string.nonogram_hint_forced_empty_body_other, label),
            )
            NonogramHintKind.COMPLETE_LINE -> PlayHintMessage(
                stringResource(Res.string.nonogram_hint_complete_line_title),
                countedBody(hint.targetCount, Res.string.nonogram_hint_complete_line_body_one, Res.string.nonogram_hint_complete_line_body_other, label),
            )
        }

        is NonogramContradictionHint -> PlayHintMessage(
            stringResource(Res.string.nonogram_hint_contradiction_title),
            stringResource(
                if (hint.value == 1) Res.string.nonogram_hint_contradiction_fill_body else Res.string.nonogram_hint_contradiction_empty_body,
                label,
            ),
        )

        is NonogramRevealFromSolution -> PlayHintMessage(
            stringResource(Res.string.nonogram_hint_reveal_title),
            stringResource(if (hint.value == 1) Res.string.nonogram_hint_reveal_fill_body else Res.string.nonogram_hint_reveal_empty_body),
        )
    }
}

@Composable
fun nonogramWhatIfFrameMessage(hint: NonogramNextMoveHint, frame: Int): PlayHintMessage =
    when (val shown = nonogramWhatIfFrame(hint, frame)) {
        is NonogramWhatIfFrame.Suppose -> PlayHintMessage(
            stringResource(if (shown.tried.value == 1) Res.string.nonogram_whatif_suppose_fill_title else Res.string.nonogram_whatif_suppose_empty_title),
            stringResource(Res.string.nonogram_whatif_suppose_body),
        )
        is NonogramWhatIfFrame.Forced -> PlayHintMessage(
            stringResource(if (shown.isFirst) Res.string.nonogram_whatif_forced_title else Res.string.nonogram_whatif_forced_again_title),
            countedBody(
                shown.link.cells.size,
                Res.string.nonogram_whatif_forced_body_one,
                Res.string.nonogram_whatif_forced_body_other,
                nonogramLineLabel(shown.link.line),
            ),
        )
        is NonogramWhatIfFrame.Stuck -> PlayHintMessage(
            stringResource(Res.string.nonogram_whatif_stuck_title),
            stringResource(Res.string.nonogram_whatif_stuck_body, nonogramLineLabel(shown.broken)),
        )
        is NonogramWhatIfFrame.Conclusion -> PlayHintMessage(
            stringResource(Res.string.nonogram_whatif_conclusion_title),
            stringResource(if (shown.target.value == 1) Res.string.nonogram_whatif_conclusion_fill_body else Res.string.nonogram_whatif_conclusion_empty_body),
        )
        null -> nonogramHintMessage(hint)
    }
