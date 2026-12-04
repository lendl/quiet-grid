package com.quietgrid.cli.links

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.links.classifyLinksDifficulty
import com.quietgrid.engine.links.countLinksSolutions
import com.quietgrid.engine.links.solveLinks
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

private val seeded: Map<Difficulty, LinksPuzzleEntry> by lazy {
    Difficulty.entries.associateWith { assertNotNull(generateLinksPuzzle(it, Random(0)), "seed 0 made no $it puzzle") }
}

class LinksGeneratorTest {
    @Test
    fun `seeded puzzles are solvable on every tier`() {
        seeded.forEach { (difficulty, entry) -> assertTrue(solveLinks(entry.size, entry.endpoints).solved, "$difficulty") }
    }

    @Test
    fun `seeded puzzles have one solution on every tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(1, countLinksSolutions(entry.size, entry.endpoints).solutions, "$difficulty") }
    }

    @Test
    fun `seeded puzzles grade into the requested tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(difficulty, classifyLinksDifficulty(solveLinks(entry.size, entry.endpoints))) }
    }
}
