package com.quietgrid.app.games.nback

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.ChunkyPressButton
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.nback_match_button
import com.quietgrid.shared.resources.nback_tryit_step_match
import com.quietgrid.shared.resources.nback_tryit_step_moved
import com.quietgrid.shared.resources.nback_tryit_step_watch
import com.quietgrid.shared.resources.nback_tryit_wrong
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val TRY_IT_STEP_MS = 2200L
private const val TRY_IT_BLANK_MS = 400L

data class NBackTryItStep(val position: Int, val lineRes: StringResource)

val NBACK_TRY_IT_STEPS: List<NBackTryItStep> = listOf(
    NBackTryItStep(position = 0, lineRes = Res.string.nback_tryit_step_watch),
    NBackTryItStep(position = 5, lineRes = Res.string.nback_tryit_step_moved),
    NBackTryItStep(position = 5, lineRes = Res.string.nback_tryit_step_match),
)

fun nbackTryItIsMatch(index: Int): Boolean =
    index > 0 && NBACK_TRY_IT_STEPS[index].position == NBACK_TRY_IT_STEPS[index - 1].position

val NBackTryIt = TryItExample(firstLineRes = NBACK_TRY_IT_STEPS.first().lineRes) { state -> NBackTryItBoard(state) }

@Composable
private fun NBackTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var index by remember { mutableIntStateOf(0) }
    var lit by remember { mutableStateOf(false) }

    LaunchedEffect(index) {
        lit = false
        delay(TRY_IT_BLANK_MS)
        lit = true
        state.lineRes = NBACK_TRY_IT_STEPS[index].lineRes
        if (!nbackTryItIsMatch(index)) {
            delay(TRY_IT_STEP_MS)
            index = (index + 1).coerceAtMost(NBACK_TRY_IT_STEPS.lastIndex)
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            NBackGrid(litPosition = NBACK_TRY_IT_STEPS[index].position.takeIf { lit })
        }
        ChunkyPressButton(
            onClick = {
                if (nbackTryItIsMatch(index)) {
                    haptics.correctFeedback()
                    state.markSolved()
                } else {
                    haptics.incorrectFeedback()
                    state.lineRes = Res.string.nback_tryit_wrong
                }
            },
            enabled = !state.solved,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Text(stringResource(Res.string.nback_match_button))
        }
    }
}
