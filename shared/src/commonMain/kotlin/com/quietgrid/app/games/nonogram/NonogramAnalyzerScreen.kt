package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.quietgrid.app.appViewModel
import com.quietgrid.app.ui.analyzer.AnalyzerScreenFrame

@Composable
fun NonogramAnalyzerScreen(snapshot: String?) {
    val viewModel = appViewModel { NonogramAnalyzerViewModel(snapshot) }

    AnalyzerScreenFrame(
        viewModel = viewModel,
        hintText = { hint, frame ->
            val message = if (frame == null) nonogramHintMessage(hint) else nonogramWhatIfFrameMessage(hint, frame)
            message.title to message.body
        },
        board = { puzzle, board, hint, frame ->
            val highlight = hint?.let { if (frame == null) nonogramHintHighlight(it) else nonogramWhatIfFrameHighlight(puzzle, it, frame) }
            val clueProgress = remember(puzzle, board) { updateNonogramClueProgress(null, puzzle, board) }
            NonogramBoard(
                puzzle = puzzle,
                board = board,
                inputMode = NonogramInputMode.FILL,
                onTap = { _, _ -> },
                onDragPaint = {},
                modifier = Modifier.padding(NONOGRAM_BOARD_PADDING),
                clueProgress = clueProgress,
                zoomable = puzzle.cols > NONOGRAM_ZOOM_MIN_COLS,
                hintEvidenceCells = highlight?.evidenceCells.orEmpty(),
                hintTargetCells = highlight?.targetCells.orEmpty(),
                hintGhostCells = highlight?.ghostCells.orEmpty(),
            )
        },
    )
}
