package com.quietgrid.app.games.starbattle

import androidx.compose.runtime.Composable
import com.quietgrid.app.appViewModel
import com.quietgrid.app.ui.analyzer.AnalyzerScreenFrame

@Composable
fun StarBattleAnalyzerScreen(snapshot: String?) {
    val viewModel = appViewModel { StarBattleAnalyzerViewModel(snapshot) }

    AnalyzerScreenFrame(
        viewModel = viewModel,
        hintText = { hint, frame ->
            val message = if (frame == null) starBattleHintMessage(hint) else starBattleDetailFrameMessage(hint, frame)
            message.title to message.body
        },
        board = { puzzle, cells, hint, frame ->
            StarBattleGrid(
                size = puzzle.size,
                regions = puzzle.regions,
                cells = cells,
                hintHighlight = hint?.let {
                    if (frame == null) starBattleHintHighlight(it, puzzle.regions) else starBattleDetailFrameHighlight(it, puzzle.regions, frame)
                },
                onCellTap = { _, _ -> },
                onCellDrag = { _, _ -> },
                onCellDoubleTap = { _, _ -> },
            )
        },
    )
}
