package com.quietgrid.app.games.matchingpairs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.matchingpairs.MatchingPairsFace
import com.quietgrid.engine.matchingpairs.MatchingPairsFlipOutcome
import com.quietgrid.engine.matchingpairs.MatchingPairsPlay
import com.quietgrid.engine.matchingpairs.closeMatchingPairsCards
import com.quietgrid.engine.matchingpairs.flipMatchingPairsCard
import com.quietgrid.engine.matchingpairs.newMatchingPairsPlay
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.matchingpairs_tryit_step_find
import com.quietgrid.shared.resources.matchingpairs_tryit_step_last
import com.quietgrid.shared.resources.matchingpairs_tryit_wrong
import kotlinx.coroutines.delay

private const val TRY_IT_ROWS = 2
private const val TRY_IT_COLS = 2

private val TRY_IT_FACES = listOf(MatchingPairsFace(icon = "🍍"), MatchingPairsFace(icon = "🚀"))

val MATCHING_PAIRS_TRY_IT_LAYOUT: List<Int> = listOf(0, 1, 1, 0)

fun matchingPairsTryItStart(): MatchingPairsPlay = newMatchingPairsPlay(MATCHING_PAIRS_TRY_IT_LAYOUT)

val MatchingPairsTryIt = TryItExample(firstLineRes = Res.string.matchingpairs_tryit_step_find) { state -> MatchingPairsTryItBoard(state) }

@Composable
private fun MatchingPairsTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var play by remember { mutableStateOf(matchingPairsTryItStart()) }
    var mismatchShown by remember { mutableIntStateOf(0) }

    LaunchedEffect(mismatchShown) {
        if (mismatchShown == 0) return@LaunchedEffect
        delay(MATCHINGPAIRS_MISMATCH_SHOW_MS)
        play = closeMatchingPairsCards(play)
    }

    Box(Modifier.fillMaxWidth().aspectRatio(TRY_IT_COLS.toFloat() / TRY_IT_ROWS)) {
        MatchingPairsGrid(
            rows = TRY_IT_ROWS,
            cols = TRY_IT_COLS,
            faces = TRY_IT_FACES,
            play = play,
            onCardTap = { position ->
                val flip = flipMatchingPairsCard(play, position)
                play = flip.play
                when (flip.outcome) {
                    MatchingPairsFlipOutcome.IGNORED -> Unit
                    MatchingPairsFlipOutcome.FIRST -> haptics.tapFeedback()
                    MatchingPairsFlipOutcome.MATCH -> {
                        haptics.correctFeedback()
                        state.lineRes = Res.string.matchingpairs_tryit_step_last
                    }
                    MatchingPairsFlipOutcome.MISMATCH, MatchingPairsFlipOutcome.MISTAKE -> {
                        haptics.incorrectFeedback()
                        state.lineRes = Res.string.matchingpairs_tryit_wrong
                        mismatchShown += 1
                    }
                    MatchingPairsFlipOutcome.SOLVED -> {
                        haptics.correctFeedback()
                        state.markSolved()
                    }
                }
            },
        )
    }
}
