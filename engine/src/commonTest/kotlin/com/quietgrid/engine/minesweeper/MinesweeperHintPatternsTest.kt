package com.quietgrid.engine.minesweeper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val H = MINESWEEPER_HIDDEN

class MinesweeperHintPatternsTest {

    @Test
    fun `a board with no clues has no pattern`() {
        assertNull(findMinesweeperPatternStep(2, 2, intArrayOf(H, H, H, H)))
    }

    @Test
    fun `a clue already explained by its forced mine has no pattern`() {
        assertNull(findMinesweeperPatternStep(1, 2, intArrayOf(1, H)))
    }

    @Test
    fun `a clue whose cells sit inside another one-mine clue clears the extra cell`() {
        val view = intArrayOf(
            H, H, H, H,
            1, 1, 1, 1,
            0, 0, 0, 0,
        )

        val step = assertNotNull(findMinesweeperPatternStep(3, 4, view))

        assertEquals(MinesweeperHintPattern.ONLY_ONE_POSSIBLE_MINE, step.pattern)
        assertEquals(listOf(2), step.targets)
        assertEquals(5, step.primaryClue)
        assertEquals(4, step.secondaryClue)
        assertEquals(listOf(0, 1, 2, 4, 5), step.evidence)
    }

    @Test
    fun `a cell that would overfill a clue already holding a forced mine is safe`() {
        val view = intArrayOf(
            1, H, 0,
            H, 0, 1,
        )

        val step = assertNotNull(findMinesweeperPatternStep(2, 3, view))

        assertEquals(MinesweeperHintPattern.GUARANTEED_SAFE_TILE, step.pattern)
        assertEquals(listOf(3), step.targets)
        assertEquals(0, step.primaryClue)
        assertEquals(listOf(0, 3), step.evidence)
    }
}
