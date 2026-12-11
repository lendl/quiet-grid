package com.quietgrid.app.games.nonogram

import com.quietgrid.engine.nonogram.NonogramCellValue
import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramLineConflict
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import kotlinx.serialization.Serializable

data class NonogramPuzzle(
    val id: String,
    val difficulty: String,
    val rows: Int,
    val cols: Int,
    val rowClues: List<List<Int>>,
    val colClues: List<List<Int>>,
)

data class NonogramSession(
    val puzzle: NonogramPuzzle,
    val board: NonogramGrid,
    val solution: List<List<Boolean>>,
    val hintsUsed: Int = 0,
    val inputMode: NonogramInputMode = NonogramInputMode.FILL,
)

@Serializable
data class NonogramPersistedSession(
    val entry: NonogramPuzzleEntry,
    val board: List<Int?>,
    val hintsUsed: Int = 0,
    val inputMode: NonogramInputMode = NonogramInputMode.FILL,
)

enum class NonogramInputMode { FILL, CROSS }

class NonogramClueProgress(
    val puzzle: NonogramPuzzle,
    val board: NonogramGrid,
    val rows: List<List<Boolean>?>,
    val cols: List<List<Boolean>?>,
) {
    val wrongLines: Set<NonogramLine> =
        rows.indices.filter { rows[it] == null }.map { NonogramLine(true, it) }.toSet() +
            cols.indices.filter { cols[it] == null }.map { NonogramLine(false, it) }
}

data class NonogramMistakeNotice(val line: NonogramLine, val conflict: NonogramLineConflict)
