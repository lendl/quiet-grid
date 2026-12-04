package com.quietgrid.engine.nonogram

import com.quietgrid.engine.core.Difficulty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class NonogramDifficultyTest {
    private fun cluesOf(solution: List<List<Boolean>>): Pair<List<List<Int>>, List<List<Int>>> =
        solution.map(::buildNonogramClues) to solution[0].indices.map { c -> buildNonogramClues(solution.map { it[c] }) }

    private fun metricsWith(
        hardest: NonogramTechnique,
        repeats: Int = 1,
        warmupRatio: Double = 0.0,
        freebieFillRatio: Double = 0.0,
        multiSegmentLineCount: Int = 10,
        emptyLineCount: Int = 0,
    ) = NonogramDifficultyMetrics(
        steps = repeats,
        techniqueSteps = mapOf(hardest to repeats),
        hardestTechnique = hardest,
        openingTechnique = NonogramTechnique.OVERLAP,
        warmupRatio = warmupRatio,
        freebieFillRatio = freebieFillRatio,
        multiSegmentLineCount = multiSegmentLineCount,
        emptyLineCount = emptyLineCount,
    )

    private val probingSolution = listOf(
        listOf(false, false, true, true, false),
        listOf(false, false, true, true, false),
        listOf(true, true, false, false, false),
        listOf(true, true, false, false, true),
        listOf(true, false, true, false, false),
        listOf(true, true, false, false, false),
        listOf(false, true, false, true, true),
        listOf(false, true, false, false, true),
        listOf(false, false, false, true, true),
        listOf(true, false, true, false, false),
    )

    @Test
    fun `buildNonogramClues finds run-lengths defaulting to zero for a blank line`() {
        assertEquals(listOf(2, 1), buildNonogramClues(listOf(true, true, false, true)))
        assertEquals(listOf(0), buildNonogramClues(listOf(false, false, false)))
    }

    @Test
    fun `a striped picture is solved by freebies alone and counts its empty lines`() {
        val full = List(5) { true }
        val blank = List(5) { false }
        val solution = listOf(full, blank, full, blank, full)
        val (rowClues, colClues) = cluesOf(solution)
        val metrics = assertNotNull(analyzeNonogramDifficulty(rowClues, colClues, solution))
        assertEquals(NonogramTechnique.FREEBIE, metrics.hardestTechnique)
        assertEquals(2, metrics.emptyLineCount)
    }

    @Test
    fun `a puzzle that line logic cannot finish is solved with a contradiction step`() {
        val (rowClues, colClues) = cluesOf(probingSolution)
        val metrics = assertNotNull(analyzeNonogramDifficulty(rowClues, colClues, probingSolution))
        assertEquals(NonogramTechnique.CONTRADICTION, metrics.hardestTechnique)
    }

    @Test
    fun `a picture its clues allow two ways is not solved`() {
        val solution = listOf(listOf(true, false), listOf(false, true))
        val (rowClues, colClues) = cluesOf(solution)
        assertNull(analyzeNonogramDifficulty(rowClues, colClues, solution))
    }

    @Test
    fun `edge push with a generous warm-up is easy`() {
        assertEquals(Difficulty.EASY, classifyNonogramDifficulty(metricsWith(NonogramTechnique.EDGE_PUSH, warmupRatio = 0.5)))
    }

    @Test
    fun `edge push needed from early on is medium`() {
        assertEquals(Difficulty.MEDIUM, classifyNonogramDifficulty(metricsWith(NonogramTechnique.EDGE_PUSH, warmupRatio = 0.2)))
    }

    @Test
    fun `edge push with a warm-up between the easy and medium bands gets no tier`() {
        assertNull(classifyNonogramDifficulty(metricsWith(NonogramTechnique.EDGE_PUSH, warmupRatio = 0.35)))
    }

    @Test
    fun `repeated full line logic from early on is hard`() {
        assertEquals(Difficulty.HARD, classifyNonogramDifficulty(metricsWith(NonogramTechnique.FULL_LINE, repeats = 4, warmupRatio = 0.3)))
    }

    @Test
    fun `a few full line steps are not enough for hard`() {
        assertNull(classifyNonogramDifficulty(metricsWith(NonogramTechnique.FULL_LINE, repeats = 3, warmupRatio = 0.3)))
    }

    @Test
    fun `full line logic that only appears once most of the board is done gets no tier`() {
        assertNull(classifyNonogramDifficulty(metricsWith(NonogramTechnique.FULL_LINE, repeats = 6, warmupRatio = 0.7)))
    }

    @Test
    fun `repeated contradiction steps are expert`() {
        assertEquals(Difficulty.EXPERT, classifyNonogramDifficulty(metricsWith(NonogramTechnique.CONTRADICTION, repeats = 4, warmupRatio = 0.2)))
    }

    @Test
    fun `a lone contradiction step is not enough for expert`() {
        assertNull(classifyNonogramDifficulty(metricsWith(NonogramTechnique.CONTRADICTION, repeats = 1, warmupRatio = 0.2)))
    }

    @Test
    fun `more contradiction steps than expert allows gets no tier`() {
        assertNull(classifyNonogramDifficulty(metricsWith(NonogramTechnique.CONTRADICTION, repeats = 13, warmupRatio = 0.2)))
    }

    @Test
    fun `a puzzle with an empty line is degenerate`() {
        assertEquals(true, isDegenerateNonogramPuzzle(10, 10, metricsWith(NonogramTechnique.EDGE_PUSH, emptyLineCount = 1)))
    }

    @Test
    fun `a puzzle solved by freebies alone is degenerate`() {
        assertEquals(true, isDegenerateNonogramPuzzle(10, 10, metricsWith(NonogramTechnique.FREEBIE)))
    }

    @Test
    fun `a blob with too few multi-number clues is degenerate`() {
        assertEquals(true, isDegenerateNonogramPuzzle(10, 10, metricsWith(NonogramTechnique.EDGE_PUSH, multiSegmentLineCount = 2)))
    }

    @Test
    fun `a picture mostly drawn by freebie lines is degenerate`() {
        assertEquals(true, isDegenerateNonogramPuzzle(10, 10, metricsWith(NonogramTechnique.EDGE_PUSH, freebieFillRatio = 0.6)))
    }

    @Test
    fun `an edge push puzzle with varied clues and no empty line is not degenerate`() {
        assertEquals(false, isDegenerateNonogramPuzzle(10, 10, metricsWith(NonogramTechnique.EDGE_PUSH)))
    }
}
