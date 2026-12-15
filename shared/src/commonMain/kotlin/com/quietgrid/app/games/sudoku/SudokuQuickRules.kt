package com.quietgrid.app.games.sudoku

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SUDOKU_MINI_CELL_SIZE = 12.dp
val SUDOKU_MINI_CELL_GAP = 2.dp
private val MINI_CELL_SHAPE = RoundedCornerShape(3.dp)
private val SUDOKU_UNITS_PICTURE_SIZE = 40.dp

@Composable
fun SudokuRowRulePicture(first: Int, middle: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(SUDOKU_MINI_CELL_GAP)) {
        SudokuMiniCell(first)
        SudokuMiniCell(middle)
        SudokuMiniCell(first, conflict = true)
    }
}

@Composable
fun SudokuColumnRulePicture(first: Int, middle: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(SUDOKU_MINI_CELL_GAP)) {
        SudokuMiniCell(first)
        SudokuMiniCell(middle)
        SudokuMiniCell(first, conflict = true)
    }
}

@Composable
fun SudokuBoxRulePicture(boxRows: Int, boxCols: Int, digit: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(SUDOKU_MINI_CELL_GAP)) {
        for (row in 0 until boxRows) {
            Row(horizontalArrangement = Arrangement.spacedBy(SUDOKU_MINI_CELL_GAP)) {
                for (col in 0 until boxCols) {
                    when {
                        row == 0 && col == 0 -> SudokuMiniCell(digit)
                        row == boxRows - 1 && col == boxCols - 1 -> SudokuMiniCell(digit, conflict = true)
                        else -> SudokuMiniCell(null)
                    }
                }
            }
        }
    }
}

@Composable
fun SudokuUnitsPicture(gridSize: Int, boxRows: Int, boxCols: Int) {
    val surface = MaterialTheme.colorScheme.surface
    val peerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    val selectedColor = MaterialTheme.colorScheme.primaryContainer
    val selectedBorder = MaterialTheme.colorScheme.primary
    val cellLine = MaterialTheme.colorScheme.outlineVariant
    val houseLine = MaterialTheme.colorScheme.onSurfaceVariant
    val selectedRow = boxRows + boxRows / 2
    val selectedCol = boxCols + boxCols / 2
    Canvas(Modifier.size(SUDOKU_UNITS_PICTURE_SIZE)) {
        val cell = size.width / gridSize
        drawRect(surface)
        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val sameBox = row / boxRows == selectedRow / boxRows && col / boxCols == selectedCol / boxCols
                val color = when {
                    row == selectedRow && col == selectedCol -> selectedColor
                    row == selectedRow || col == selectedCol || sameBox -> peerColor
                    else -> null
                }
                if (color != null) drawRect(color, Offset(col * cell, row * cell), Size(cell, cell))
            }
        }
        val thin = 0.5.dp.toPx()
        val thick = 1.2.dp.toPx()
        for (i in 1 until gridSize) {
            val offset = i * cell
            if (i % boxCols != 0) drawLine(cellLine, Offset(offset, 0f), Offset(offset, size.height), thin)
            if (i % boxRows != 0) drawLine(cellLine, Offset(0f, offset), Offset(size.width, offset), thin)
        }
        for (i in 0..gridSize) {
            val offset = (i * cell).coerceIn(thick / 2, size.width - thick / 2)
            if (i % boxCols == 0) drawLine(houseLine, Offset(offset, 0f), Offset(offset, size.height), thick, StrokeCap.Square)
            if (i % boxRows == 0) drawLine(houseLine, Offset(0f, offset), Offset(size.width, offset), thick, StrokeCap.Square)
        }
        drawRect(
            selectedBorder,
            Offset(selectedCol * cell, selectedRow * cell),
            Size(cell, cell),
            style = Stroke(width = thick),
        )
    }
}

@Composable
fun SudokuMiniCell(value: Int?, conflict: Boolean = false, size: Dp = SUDOKU_MINI_CELL_SIZE) {
    val error = MaterialTheme.colorScheme.error
    Box(
        Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.surface, MINI_CELL_SHAPE)
            .border(if (conflict) 1.5.dp else 1.dp, if (conflict) error else MaterialTheme.colorScheme.outlineVariant, MINI_CELL_SHAPE),
        contentAlignment = Alignment.Center,
    ) {
        if (value != null) {
            val textSize = (size.value * 0.62f).sp
            Text(
                value.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = textSize, lineHeight = textSize, fontWeight = FontWeight.Bold),
                color = if (conflict) error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
