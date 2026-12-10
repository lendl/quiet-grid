package com.quietgrid.app.games.game2048

import androidx.compose.runtime.Composable
import com.quietgrid.app.appViewModel
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game2048_endless_best_value
import com.quietgrid.shared.resources.game2048_score_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun Game2048EndlessPlayScreen(
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (Game2048EndlessResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        Game2048EndlessViewModel(graph.sessionRepository, graph.statsRepository, resume)
    }
    CollectPuzzleResult(viewModel.result, onFinished)

    val session = viewModel.session

    Game2048PlayLayout(
        board = session?.board,
        lastMove = viewModel.lastMove,
        playFresh = !resume,
        timer = null,
        onBack = onBack,
        onEndPuzzle = { viewModel.endRun() },
        onSwipe = viewModel::onSwipe,
        rulesContent = Game2048EndlessQuickStart,
        info = if (session == null) {
            emptyList()
        } else {
            val score = session.board.score
            buildList {
                add(InfoItem.Label(stringResource(Res.string.game2048_score_value, score), emphasized = true))
                if (session.bestAtStart > 0) {
                    add(InfoItem.Label(stringResource(Res.string.game2048_endless_best_value, maxOf(score, session.bestAtStart))))
                }
            }
        },
    )
}
