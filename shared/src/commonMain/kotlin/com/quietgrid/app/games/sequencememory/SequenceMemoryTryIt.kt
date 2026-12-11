package com.quietgrid.app.games.sequencememory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.sequencememory.SequenceMemoryTapOutcome
import com.quietgrid.engine.sequencememory.evaluateSequenceMemoryTap
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.sequencememory_tryit_step_repeat
import com.quietgrid.shared.resources.sequencememory_tryit_step_watch
import com.quietgrid.shared.resources.sequencememory_tryit_wrong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TRY_IT_PADS = 4
private const val TRY_IT_COLUMNS = 2
private const val TRY_IT_START_MS = 700L
private const val TRY_IT_FLASH_MS = 600L
private const val TRY_IT_GAP_MS = 300L
private const val TRY_IT_TAP_LIGHT_MS = 200L
private const val TRY_IT_RETRY_MS = 1200L

val SEQUENCE_MEMORY_TRY_IT_SEQUENCE: List<Int> = listOf(1, 2)

fun sequenceMemoryTryItTap(inputIndex: Int, pad: Int): SequenceMemoryTapOutcome =
    evaluateSequenceMemoryTap(SEQUENCE_MEMORY_TRY_IT_SEQUENCE, inputIndex, pad, SEQUENCE_MEMORY_TRY_IT_SEQUENCE.size)

val SequenceMemoryTryIt = TryItExample(firstLineRes = Res.string.sequencememory_tryit_step_watch) { state -> SequenceMemoryTryItBoard(state) }

@Composable
private fun SequenceMemoryTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    val scope = rememberCoroutineScope()
    var showing by remember { mutableStateOf(true) }
    var round by remember { mutableIntStateOf(0) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var litPad by remember { mutableStateOf<Int?>(null) }
    var wrongPad by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(round) {
        showing = true
        inputIndex = 0
        delay(if (round == 0) TRY_IT_START_MS else TRY_IT_RETRY_MS)
        wrongPad = null
        state.lineRes = Res.string.sequencememory_tryit_step_watch
        for (pad in SEQUENCE_MEMORY_TRY_IT_SEQUENCE) {
            litPad = pad
            delay(TRY_IT_FLASH_MS)
            litPad = null
            delay(TRY_IT_GAP_MS)
        }
        showing = false
        state.lineRes = Res.string.sequencememory_tryit_step_repeat
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        SequenceMemoryGrid(
            padCount = TRY_IT_PADS,
            columns = TRY_IT_COLUMNS,
            litPad = litPad,
            wrongPad = wrongPad,
            enabled = !showing && !state.solved,
            onPadTap = { pad ->
                when (sequenceMemoryTryItTap(inputIndex, pad)) {
                    SequenceMemoryTapOutcome.WRONG -> {
                        haptics.incorrectFeedback()
                        wrongPad = pad
                        state.lineRes = Res.string.sequencememory_tryit_wrong
                        round += 1
                    }
                    SequenceMemoryTapOutcome.CORRECT, SequenceMemoryTapOutcome.ROUND_COMPLETE -> {
                        haptics.tapFeedback()
                        inputIndex += 1
                        scope.launch {
                            litPad = pad
                            delay(TRY_IT_TAP_LIGHT_MS)
                            litPad = null
                        }
                    }
                    SequenceMemoryTapOutcome.SEQUENCE_COMPLETE -> {
                        haptics.correctFeedback()
                        litPad = null
                        state.markSolved()
                    }
                }
            },
        )
    }
}
