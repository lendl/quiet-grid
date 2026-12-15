package com.quietgrid.app.games.starbattle

import androidx.compose.runtime.Composable
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattleUnit
import com.quietgrid.engine.starbattle.StarBattleUnitKind
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.starbattle_hint_column
import com.quietgrid.shared.resources.starbattle_hint_columns
import com.quietgrid.shared.resources.starbattle_hint_highlighted_region
import com.quietgrid.shared.resources.starbattle_hint_highlighted_regions
import com.quietgrid.shared.resources.starbattle_hint_list_and
import com.quietgrid.shared.resources.starbattle_hint_row
import com.quietgrid.shared.resources.starbattle_hint_rows
import org.jetbrains.compose.resources.stringResource

@Composable
private fun unitsLabel(units: List<StarBattleUnit>): String {
    val kind = units.firstOrNull()?.kind ?: return ""
    if (kind == StarBattleUnitKind.REGION) {
        return if (units.size == 1) {
            stringResource(Res.string.starbattle_hint_highlighted_region)
        } else {
            stringResource(Res.string.starbattle_hint_highlighted_regions, units.size)
        }
    }
    val numbers = units.map { (it.index + 1).toString() }
    if (numbers.size == 1) {
        return stringResource(if (kind == StarBattleUnitKind.ROW) Res.string.starbattle_hint_row else Res.string.starbattle_hint_column, units.first().index + 1)
    }
    val joined = stringResource(Res.string.starbattle_hint_list_and, numbers.dropLast(1).joinToString(", "), numbers.last())
    return stringResource(if (kind == StarBattleUnitKind.ROW) Res.string.starbattle_hint_rows else Res.string.starbattle_hint_columns, joined)
}

@Composable
private fun resolveStarBattleHintCopy(copy: StarBattleHintCopy): PlayHintMessage {
    val args = copy.unitArgs.map { unitsLabel(it) }
    return PlayHintMessage(stringResource(copy.titleRes), stringResource(copy.bodyRes, *args.toTypedArray()))
}

@Composable
fun starBattleHintMessage(hint: StarBattleHint): PlayHintMessage = resolveStarBattleHintCopy(starBattleHintCopy(hint))

@Composable
fun starBattleDetailFrameMessage(hint: StarBattleHint, frame: Int): PlayHintMessage =
    resolveStarBattleHintCopy(starBattleDetailFrameCopy(hint, frame))
