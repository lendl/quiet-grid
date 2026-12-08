package com.quietgrid.app.games.sudoku

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.app.ui.components.BoardCellText
import com.quietgrid.app.ui.components.FeedbackText
import com.quietgrid.app.ui.components.boardTextSize
import com.quietgrid.engine.sudoku.SudokuGrid
import com.quietgrid.engine.sudoku.SudokuLayout

private fun Modifier.sudokuBoxLines(
    cellSizePx: Float,
    cellLineColor: Color,
    houseLineColor: Color,
    layout: SudokuLayout,
): Modifier = drawWithContent {
    drawContent()
    val thin = 1.dp.toPx()
    val thick = 2.5.dp.toPx()
    for (i in 0..layout.size) {
        val offset = cellSizePx * i
        if (i % layout.boxCols != 0) drawLine(cellLineColor, Offset(offset, 0f), Offset(offset, size.height), thin)
        if (i % layout.boxRows != 0) drawLine(cellLineColor, Offset(0f, offset), Offset(size.width, offset), thin)
    }
    for (i in 0..layout.size) {
        val offset = cellSizePx * i
        if (i % layout.boxCols == 0) drawLine(houseLineColor, Offset(offset, 0f), Offset(offset, size.height), thick, StrokeCap.Square)
        if (i % layout.boxRows == 0) drawLine(houseLineColor, Offset(0f, offset), Offset(size.width, offset), thick, StrokeCap.Square)
    }
}

@Composable
private fun SudokuCandidates(candidates: Set<Int>, cellSize: Dp, fontSize: TextUnit, layout: SudokuLayout) {
    val slotWidth = cellSize / layout.boxCols
    val slotHeight = cellSize / layout.boxRows
    val style = TextStyle(
        fontSize = fontSize,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
    Box(Modifier.size(cellSize)) {
        for (digit in candidates) {
            val slot = digit - 1
            Box(
                modifier = Modifier
                    .offset(x = slotWidth * (slot % layout.boxCols), y = slotHeight * (slot / layout.boxCols))
                    .size(slotWidth, slotHeight),
                contentAlignment = Alignment.Center,
            ) {
                BoardCellText(
                    text = digit.toString(),
                    style = style,
                    modifier = Modifier.wrapContentSize(unbounded = true),
                )
            }
        }
    }
}

@Composable
fun SudokuGrid(
    board: SudokuGrid,
    givens: List<List<Int?>>,
    notes: List<List<Set<Int>>>,
    finishedCells: List<List<Boolean>>,
    selectedCell: Pair<Int, Int>?,
    feedbackCorrectRows: Set<Int>,
    feedbackCorrectCols: Set<Int>,
    feedbackCorrectBoxes: Set<Int>,
    feedbackIncorrectRows: Set<Int>,
    feedbackIncorrectCols: Set<Int>,
    feedbackIncorrectBoxes: Set<Int>,
    onCellPress: (row: Int, col: Int) -> Unit,
    hintEvidenceCells: Set<Pair<Int, Int>> = emptySet(),
    hintTargetCells: Set<Pair<Int, Int>> = emptySet(),
    hintPlacementTarget: Triple<Int, Int, Int>? = null,
    hintHighlightRows: Set<Int> = emptySet(),
    hintHighlightCols: Set<Int> = emptySet(),
    hintHighlightBoxes: Set<Int> = emptySet(),
) {
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val layout = SudokuLayout.forSize(board.size)
        val cellSize = min(maxWidth / layout.size, maxHeight / layout.size)
        val fontSize = boardTextSize(cellSize, 0.5f)
        val density = LocalDensity.current
        val noteFontSize = with(density) { (cellSize * 0.3f).toSp() }

        val cellSizePx = with(density) { cellSize.toPx() }
        val selectedRow = selectedCell?.first
        val selectedCol = selectedCell?.second
        val selectedBox = if (selectedRow != null && selectedCol != null) sudokuBoxIndex(selectedRow, selectedCol, layout) else null
        Box(
            Modifier
                .size(cellSize * layout.size, cellSize * layout.size)
                .sudokuBoxLines(
                    cellSizePx = cellSizePx,
                    cellLineColor = MaterialTheme.colorScheme.outlineVariant,
                    houseLineColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    layout = layout,
                ),
        ) {
        for (row in 0 until layout.size) {
            for (col in 0 until layout.size) {
                val value = board[row][col]
                val given = givens[row][col] != null
                val locked = given || finishedCells[row][col]
                val box = sudokuBoxIndex(row, col, layout)
                val isSelected = selectedCell == row to col
                val isPeerHighlight = !isSelected && selectedBox != null &&
                    (row == selectedRow || col == selectedCol || box == selectedBox)
                val isCorrect = row in feedbackCorrectRows || col in feedbackCorrectCols || box in feedbackCorrectBoxes
                val isIncorrect = row in feedbackIncorrectRows || col in feedbackIncorrectCols || box in feedbackIncorrectBoxes
                val cellKey = row to col
                val isHintTarget = cellKey in hintTargetCells
                val isHintEvidence = cellKey in hintEvidenceCells
                val isHintHighlight = !isHintTarget && !isHintEvidence &&
                    (row in hintHighlightRows || col in hintHighlightCols || box in hintHighlightBoxes)
                val hintDigit = hintPlacementTarget?.takeIf { it.first == row && it.second == col }?.third

                val backgroundColor = when {
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    isHintTarget -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f)
                    isHintEvidence -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    isHintHighlight -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.06f)
                    isPeerHighlight -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    value != null -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface
                }
                val emphasisColor = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isHintTarget || isHintEvidence -> MaterialTheme.colorScheme.tertiary
                    else -> null
                }

                Box(
                    modifier = Modifier
                        .offset(x = cellSize * col, y = cellSize * row)
                        .size(cellSize)
                        .clickable(enabled = !locked) { onCellPress(row, col) }
                        .background(backgroundColor)
                        .then(if (emphasisColor != null) Modifier.border(2.dp, emphasisColor) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        value != null -> FeedbackText(
                            text = value.toString(),
                            style = TextStyle(
                                fontSize = fontSize,
                                fontWeight = if (given) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (given) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            ),
                            isCorrect = isCorrect,
                            isIncorrect = isIncorrect,
                            boardCell = true,
                        )
                        hintDigit != null -> BoardCellText(
                            text = hintDigit.toString(),
                            style = TextStyle(
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                textAlign = TextAlign.Center,
                            ),
                        )
                        notes[row][col].isNotEmpty() -> SudokuCandidates(
                            candidates = notes[row][col],
                            cellSize = cellSize,
                            fontSize = noteFontSize,
                            layout = layout,
                        )
                        else -> Unit
                    }
                }
            }
        }
        }
    }
}
