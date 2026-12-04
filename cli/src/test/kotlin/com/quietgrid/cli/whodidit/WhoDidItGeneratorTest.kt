package com.quietgrid.cli.whodidit

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.whodidit.WHODIDIT_EASY_MIN_CLUES
import com.quietgrid.engine.whodidit.WHODIDIT_SHAPES
import com.quietgrid.engine.whodidit.WHODIDIT_THEMES
import com.quietgrid.engine.whodidit.WhoDidItCategory
import com.quietgrid.engine.whodidit.WhoDidItClue
import com.quietgrid.engine.whodidit.WhoDidItClueType
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.engine.whodidit.WhoDidItSolution
import com.quietgrid.engine.whodidit.WhoDidItTechnique
import com.quietgrid.engine.whodidit.WhoDidItTrait
import com.quietgrid.engine.whodidit.classifyWhoDidIt
import com.quietgrid.engine.whodidit.countWhoDidItExtraClues
import com.quietgrid.engine.whodidit.countWhoDidItSolutions
import com.quietgrid.engine.whodidit.isTrue
import com.quietgrid.engine.whodidit.ownerOf
import com.quietgrid.engine.whodidit.solveWhoDidIt
import com.quietgrid.engine.whodidit.toSpec
import com.quietgrid.engine.whodidit.whoDidItAllowedClueTypes
import kotlin.random.Random
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class WhoDidItGeneratorTest {
    @Test
    fun `pickWhoDidItSetup never returns a constant trait dimension`() {
        val random = Random(1)
        repeat(50) { index ->
            val theme = WHODIDIT_THEMES[index % WHODIDIT_THEMES.size]
            val shape = WHODIDIT_SHAPES.values.toList()[index % 4]
            val setup = pickWhoDidItSetup(theme, shape, random)!!
            WhoDidItCategory.entries.take(shape.categoryCount).forEach { category ->
                val pool = theme.pools.getValue(category)
                val dimensions = pool.flatten().map { it.dimension }.toSet()
                dimensions.forEach { dimension ->
                    val values = setup.entries[category.ordinal].flatMap { pool[it] }.filter { it.dimension == dimension }.toSet()
                    assertTrue(values.size >= 2)
                }
            }
        }
    }

    @Test
    fun `enumerated clues are all true for the setup solution`() {
        val random = Random(3)
        Difficulty.entries.forEach { difficulty ->
            val setup = pickWhoDidItSetup(WHODIDIT_THEMES.first(), WHODIDIT_SHAPES.getValue(difficulty), random)!!
            val allowed = whoDidItAllowedClueTypes(difficulty)
            val clues = enumerateTrueWhoDidItClues(setup, allowed)
            val spec = setup.toSpec(clues, emptyList())
            assertTrue(clues.isNotEmpty())
            assertTrue(clues.all { it.isTrue(spec, setup.solution) && it.type in allowed })
        }
    }

    @Test
    fun `seeded easy puzzle is unique, solved, easy-shaped and classifies EASY`() {
        val entry = requireNotNull(generateWhoDidItPuzzle(Difficulty.EASY, themeId = "bakery", random = Random(7))) { "seed 7 made no easy puzzle" }
        val spec = entry.toSpec()
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.EASY, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
        assertTrue(entry.clues.all { it.type in whoDidItAllowedClueTypes(Difficulty.EASY) })
    }

    @Test
    fun `seeded medium puzzle has one solution and classifies MEDIUM`() {
        val entry = requireNotNull(generateWhoDidItPuzzle(Difficulty.MEDIUM, themeId = null, random = Random(1))) { "seed 1 made no medium puzzle" }
        val spec = entry.toSpec()
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.MEDIUM, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
    }

    private fun WhoDidItPuzzleEntry.inEnumerationOrder(difficulty: Difficulty): Boolean {
        val setup = WhoDidItSetup(theme, case, WHODIDIT_SHAPES.getValue(difficulty), entries, WhoDidItSolution(solution, culprit))
        val index = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(difficulty)).withIndex().associate { it.value to it.index }
        return clues == clues.sortedBy { index.getValue(it) }
    }

    @Test
    fun `seeded medium puzzle lists its clues out of enumeration order`() {
        val entry = requireNotNull(generateWhoDidItPuzzle(Difficulty.MEDIUM, themeId = null, random = Random(1))) { "seed 1 made no medium puzzle" }
        assertFalse(entry.inEnumerationOrder(Difficulty.MEDIUM), "clues are still in enumeration order")
    }

    private fun hardSetup(seed: Int) =
        pickWhoDidItSetup(WHODIDIT_THEMES.first(), WHODIDIT_SHAPES.getValue(Difficulty.HARD), Random(seed))!!

    @Test
    fun `enumerated clues obey structural rules`() {
        (1..5).forEach { seed ->
            val setup = hardSetup(seed)
            val spec = setup.toSpec(emptyList(), emptyList())
            val clues = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(Difficulty.HARD))
            val types = clues.map { it.type }.toSet()
            assertEquals(WhoDidItClueType.entries.toSet(), types)
            fun holders(trait: WhoDidItTrait) = spec.traits[trait.category.ordinal].count { trait in it }
            clues.forEach { clue ->
                when (clue) {
                    is WhoDidItClue.HasTrait -> {
                        assertTrue(clue.a.category != clue.trait.category.ordinal)
                        assertTrue(holders(clue.trait) in 1 until setup.shape.size)
                    }
                    is WhoDidItClue.LacksTrait -> {
                        assertTrue(clue.a.category != clue.trait.category.ordinal)
                        assertTrue(holders(clue.trait) in 1 until setup.shape.size)
                    }
                    is WhoDidItClue.CrimeTrait -> assertTrue(holders(clue.trait) in 1 until setup.shape.size)
                    is WhoDidItClue.Crime -> assertTrue(clue.e.category != 0)
                    is WhoDidItClue.Either -> {
                        assertEquals(clue.b.category, clue.c.category)
                        assertTrue(clue.a.category != clue.b.category)
                        assertTrue(clue.b != clue.c)
                    }
                    else -> Unit
                }
            }
        }
    }

    @Test
    fun `enumeration is complete for Same and NotSame`() {
        (1..5).forEach { seed ->
            val setup = hardSetup(seed)
            val shape = setup.shape
            val clues = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(Difficulty.HARD))
            val pairs = shape.categoryCount * (shape.categoryCount - 1) / 2
            assertEquals(shape.size * pairs, clues.count { it is WhoDidItClue.Same })
            val notSame = clues.filterIsInstance<WhoDidItClue.NotSame>().map { it.a to it.b }.toSet()
            val refs = (0 until shape.categoryCount).flatMap { c -> (0 until shape.size).map { WhoDidItRef(c, it) } }
            for (a in refs) for (b in refs) {
                if (a.category < b.category && setup.solution.ownerOf(a) != setup.solution.ownerOf(b)) {
                    assertTrue(notSame.contains(a to b))
                }
            }
            assertEquals(shape.size * pairs * (shape.size - 1), notSame.size)
        }
    }

    private val easySetup by lazy { assertNotNull(pickWhoDidItSetup(WHODIDIT_THEMES.first(), WHODIDIT_SHAPES.getValue(Difficulty.EASY), Random(2))) }
    private val easyClues by lazy { enumerateTrueWhoDidItClues(easySetup, whoDidItAllowedClueTypes(Difficulty.EASY)) }
    private val easyReduced by lazy { reduceWhoDidItClues(easySetup, easyClues, emptyList(), Difficulty.EASY, Random(2)) }

    @Test
    fun `easy reduction drops clues but keeps the minimum clue count`() {
        assertTrue(easyReduced.size in WHODIDIT_EASY_MIN_CLUES until easyClues.size)
    }

    @Test
    fun `easy reduction keeps one solution`() {
        assertEquals(1, countWhoDidItSolutions(easySetup.toSpec(easyReduced, emptyList())))
    }

    @Test
    fun `hard reduction result is minimal`() {
        val setup = hardSetup(4)
        val all = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(Difficulty.HARD))
        val reduced = reduceWhoDidItClues(setup, all, emptyList(), Difficulty.HARD, Random(4))
        assertEquals(1, countWhoDidItSolutions(setup.toSpec(reduced, emptyList())))
        reduced.forEach { clue ->
            assertTrue(countWhoDidItSolutions(setup.toSpec(reduced - clue, emptyList())) != 1)
        }
    }

    @Test
    fun `medium reduction trace has no contradiction or liar steps`() {
        val setup = pickWhoDidItSetup(WHODIDIT_THEMES.first(), WHODIDIT_SHAPES.getValue(Difficulty.MEDIUM), Random(5))!!
        val all = enumerateTrueWhoDidItClues(setup, whoDidItAllowedClueTypes(Difficulty.MEDIUM))
        val reduced = reduceWhoDidItClues(setup, all, emptyList(), Difficulty.MEDIUM, Random(5))
        val result = solveWhoDidIt(setup.toSpec(reduced, emptyList()))
        assertTrue(result.solved)
        val techniques = result.steps.map { it.technique }.toSet()
        assertFalse(WhoDidItTechnique.CONTRADICTION in techniques)
        assertFalse(WhoDidItTechnique.LIAR_HYPOTHESIS in techniques)
    }

    private val bakeryEasy by lazy { assertNotNull(generateWhoDidItPuzzle(Difficulty.EASY, "bakery", Random(1)), "seed 1 made no easy puzzle") }

    @Test
    fun `entry id names the tier and ends in a hash`() {
        assertTrue(Regex("whodidit-easy-[0-9a-f]+").matches(bakeryEasy.id), bakeryEasy.id)
    }

    @Test
    fun `entry id comes from the content, not the stored id`() {
        assertEquals(bakeryEasy.id, whoDidItEntryId(Difficulty.EASY, bakeryEasy.copy(id = "other")))
    }

    @Test
    fun `changing the clues changes the entry id`() {
        assertNotEquals(bakeryEasy.id, whoDidItEntryId(Difficulty.EASY, bakeryEasy.copy(clues = bakeryEasy.clues.drop(1))))
    }

    @Test
    fun `seeded hard puzzle has one solution and classifies HARD`() {
        val spec = assertNotNull(generateWhoDidItPuzzle(Difficulty.HARD, themeId = null, random = Random(0)), "seed 0 made no hard puzzle").toSpec()
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.HARD, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
    }

    @Test
    fun `seeded expert puzzle has one solution and classifies EXPERT`() {
        val spec = assertNotNull(generateWhoDidItPuzzle(Difficulty.EXPERT, themeId = null, random = Random(0)), "seed 0 made no expert puzzle").toSpec()
        assertEquals(1, countWhoDidItSolutions(spec))
        assertEquals(Difficulty.EXPERT, classifyWhoDidIt(spec, solveWhoDidIt(spec), countWhoDidItExtraClues(spec)))
    }
}
