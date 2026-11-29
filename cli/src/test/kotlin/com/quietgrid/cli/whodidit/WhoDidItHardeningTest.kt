package com.quietgrid.cli.whodidit

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.whodidit.WHODIDIT_EXPERT_MAX_DIRECT_SAME
import com.quietgrid.engine.whodidit.WHODIDIT_SHAPES
import com.quietgrid.engine.whodidit.WHODIDIT_THEMES
import com.quietgrid.engine.whodidit.WhoDidItClue
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.engine.whodidit.WhoDidItTechnique
import com.quietgrid.engine.whodidit.classifyWhoDidIt
import com.quietgrid.engine.whodidit.countWhoDidItExtraClues
import com.quietgrid.engine.whodidit.countWhoDidItSolutions
import com.quietgrid.engine.whodidit.isTrue
import com.quietgrid.engine.whodidit.solveWhoDidIt
import com.quietgrid.engine.whodidit.toSpec
import com.quietgrid.engine.whodidit.whoDidItAllowedClueTypes
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhoDidItHardeningTest {
    private fun setup(difficulty: Difficulty, seed: Int) =
        pickWhoDidItSetup(WHODIDIT_THEMES[seed % WHODIDIT_THEMES.size], WHODIDIT_SHAPES.getValue(difficulty), Random(seed))!!

    @Test
    fun `statements cover every suspect once and only the culprit lies`() {
        (1..20).forEach { seed ->
            val setup = setup(Difficulty.EXPERT, seed)
            val statements = assignWhoDidItStatements(setup, Random(seed))
            val spec = setup.toSpec(emptyList(), statements)
            assertEquals((0 until setup.shape.size).toList(), statements.map { it.s })
            statements.forEach { statement ->
                val clue = statement.clue
                assertTrue(clue is WhoDidItClue.Same || clue is WhoDidItClue.NotSame || clue is WhoDidItClue.HasTrait)
                if (clue is WhoDidItClue.HasTrait) assertTrue(clue.a.category != clue.trait.category.ordinal)
                assertEquals(statement.s != setup.solution.culprit, clue.isTrue(spec, setup.solution))
            }
            assertEquals(listOf(setup.solution.culprit), statements.filterNot { it.clue.isTrue(spec, setup.solution) }.map { it.s })
        }
    }

    @Test
    fun `type-first draws give every pool clue exactly once`() {
        val ref = ::WhoDidItRef
        val either = (1..4).flatMap { a -> (0..4).map { b -> WhoDidItClue.Either(ref(0, a), ref(1, b), ref(1, b + 1)) } }
        val pool = either + WhoDidItClue.NotSame(ref(0, 0), ref(1, 0))
        val drawn = whoDidItTypeFirstDraws(pool, Random(7)).asSequence().toList()
        assertEquals(pool.size, drawn.size)
        assertEquals(pool.toSet(), drawn.toSet())
    }

    private class Hardened(val setup: WhoDidItSetup, val clues: List<WhoDidItClue>, val random: Random)

    private fun hardened(seed: Int): Hardened {
        val random = Random(seed)
        val setup = setup(Difficulty.HARD, seed)
        val all = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(Difficulty.HARD))
        val reduced = reduceWhoDidItClues(setup, all, emptyList(), Difficulty.HARD, random)
        val clues = requireNotNull(hardenWhoDidIt(setup, reduced, emptyList(), Difficulty.HARD, random)) { "seed $seed did not harden" }
        return Hardened(setup, clues, random)
    }

    @Test
    fun `seeded hardening returns clues the technique solver solves to one answer`() {
        val result = hardened(seed = 5)
        val spec = result.setup.toSpec(result.clues, emptyList())
        assertTrue("technique solver cannot finish the hardened clues", solveWhoDidIt(spec).solved)
        assertEquals(1, countWhoDidItSolutions(spec))
    }

    @Test
    fun `shuffled entry is a permutation of the hardened clues and still classifies`() {
        val result = hardened(seed = 5)
        val hardened = result.clues
        val entry = requireNotNull(result.setup.shuffledEntryOrNull(Difficulty.HARD, hardened, emptyList(), result.random)) {
            "seed 5 made no shuffled entry"
        }
        val spec = entry.toSpec()
        assertEquals(hardened.groupingBy { it }.eachCount(), entry.clues.groupingBy { it }.eachCount())
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.HARD, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
        assertEquals(entry.id, whoDidItEntryId(Difficulty.HARD, entry))
    }

    @Test
    fun `seeded hard puzzle has one solution and classifies HARD`() {
        val entry = requireNotNull(generateWhoDidItPuzzle(Difficulty.HARD, null, Random(1))) { "seed 1 made no hard puzzle" }
        val spec = entry.toSpec()
        assertEquals("hard", entry.difficulty)
        assertTrue("hard puzzles carry no statements", entry.statements.isEmpty())
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.HARD, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
        assertEquals(entry.id, whoDidItEntryId(Difficulty.HARD, entry))
    }

    @Test
    fun `seeded expert puzzle has one solution, classifies EXPERT and needs liar reasoning`() {
        val entry = requireNotNull(generateWhoDidItHardPuzzle(Difficulty.EXPERT, null, Random(1))) { "seed 1 made no expert puzzle" }
        val spec = entry.toSpec()
        val result = solveWhoDidIt(spec)
        assertEquals("expert", entry.difficulty)
        assertEquals((0 until entry.size).toList(), entry.statements.map { it.s })
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.EXPERT, classifyWhoDidIt(spec, result, countWhoDidItExtraClues(spec)))
        val liars = result.steps.filter { it.technique == WhoDidItTechnique.LIAR_HYPOTHESIS }
        assertTrue("solve needs no liar hypothesis", liars.isNotEmpty())
        assertTrue("a liar hypothesis has depth 0", liars.all { it.depth >= 1 })
        val same = entry.clues.count { it is WhoDidItClue.Same }
        assertTrue("$same direct same clues, more than $WHODIDIT_EXPERT_MAX_DIRECT_SAME", same <= WHODIDIT_EXPERT_MAX_DIRECT_SAME)
    }
}
