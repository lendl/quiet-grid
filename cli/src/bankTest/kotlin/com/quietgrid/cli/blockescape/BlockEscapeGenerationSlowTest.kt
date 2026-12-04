package com.quietgrid.cli.blockescape

import com.quietgrid.engine.blockescape.blockEscapeMinMoves
import com.quietgrid.engine.blockescape.gradeBlockEscape
import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.Test

class BlockEscapeGenerationSlowTest {
    private val seeded by lazy {
        listOf(Difficulty.MEDIUM, Difficulty.EXPERT).associateWith { assertNotNull(generateBlockEscapeEntry(it, Random(0)), "$it") }
    }

    @Test
    fun `seeded medium and expert puzzles are solvable in their stated move count`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(entry.minMoves, blockEscapeMinMoves(entry.blocks), "$difficulty") }
    }

    @Test
    fun `seeded medium and expert puzzles grade into their tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(difficulty, gradeBlockEscape(entry.blocks)) }
    }
}
