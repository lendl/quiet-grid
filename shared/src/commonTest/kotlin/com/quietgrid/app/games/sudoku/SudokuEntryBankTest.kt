package com.quietgrid.app.games.sudoku

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.Source
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SudokuEntryBankTest {
    private class InlineFiles(private val text: String) : BundledFiles {
        override fun open(path: String): Source = Buffer().writeUtf8(text)
    }

    private val files = InlineFiles(
        """
        [{"id":"a","difficulty":"easy","givens":[[null,2],[3,null]],"solution":[[1,2],[3,4]]},
         {"id":"b","difficulty":"hard","givens":[[1]],"solution":[[1]]}]
        """.trimIndent(),
    )

    @Test
    fun `puzzleById finds an entry of the requested difficulty`() = runTest {
        val entry = SudokuEntryBank("inline.json").puzzleById(files, Difficulty.EASY, "a")

        assertEquals("a", entry?.id, "entry id")
    }

    @Test
    fun `puzzleById skips an entry of another difficulty`() = runTest {
        val entry = SudokuEntryBank("inline.json").puzzleById(files, Difficulty.EASY, "b")

        assertNull(entry, "entry b is hard, so an easy lookup should not find it")
    }
}
