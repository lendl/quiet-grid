package com.quietgrid.cli.starbattle

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.journey.gridTransformsFor
import com.quietgrid.engine.journey.mapCell
import com.quietgrid.engine.starbattle.STARBATTLE_MAX_REGIONS_IN_ONE_LINE
import com.quietgrid.engine.starbattle.STARBATTLE_THREE_STAR_SIZE
import com.quietgrid.engine.starbattle.starBattleRegionsInOneLine
import com.quietgrid.engine.starbattle.STARBATTLE_STAR_COUNTS
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.classifyStarBattlePuzzle
import com.quietgrid.engine.starbattle.countStarBattleSolutions
import com.quietgrid.engine.starbattle.solveStarBattle
import java.io.File
import kotlin.math.abs
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

private val bank: List<StarBattlePuzzleEntry> by lazy {
    Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(StarBattlePuzzleEntry.serializer()), File("$ASSETS_DIR/starbattle_puzzles.json").readText())
}

private fun starLayoutKey(entry: StarBattlePuzzleEntry): String =
    gridTransformsFor(entry.size, entry.size).minOf { transform ->
        entry.solution.flatMapIndexed { row, cols -> cols.map { col -> transform.mapCell(row, col, entry.size, entry.size) } }
            .sortedWith(compareBy({ it.first }, { it.second }))
            .joinToString(";") { (row, col) -> "$row,$col" }
    }

class StarBattleBankVerificationTest {
    private fun ruleBreaks(entry: StarBattlePuzzleEntry): List<String> {
        val stars = entry.solution.flatMapIndexed { row, cols -> cols.map { row to it } }
        val breaks = mutableListOf<String>()
        entry.solution.forEachIndexed { row, cols -> if (cols.toSet().size != entry.k) breaks += "row $row has ${cols.toSet().size} stars" }
        (0 until entry.size).forEach { col ->
            val count = stars.count { it.second == col }
            if (count != entry.k) breaks += "column $col has $count stars"
        }
        (0 until entry.size).forEach { region ->
            val count = stars.count { (r, c) -> entry.regions[r][c] == region }
            if (count != entry.k) breaks += "region $region has $count stars"
        }
        for (a in stars) for (b in stars) {
            if (a != b && abs(a.first - b.first) <= 1 && abs(a.second - b.second) <= 1) breaks += "stars $a and $b touch"
        }
        return breaks
    }

    @Test
    fun `every tier has puzzles`() {
        Difficulty.entries.forEach { difficulty ->
            assertTrue(bank.any { it.difficulty == difficulty.key }, "no ${difficulty.key} puzzles")
        }
    }

    @Test
    fun `every puzzle uses two or three stars per line`() {
        assertEquals("puzzles with another star count", emptyList<String>(), bank.filter { it.k !in STARBATTLE_STAR_COUNTS }.map { it.id })
    }

    @Test
    fun `no puzzle keeps more than two regions' stars in one row or column`() {
        val lined = bank.filter { starBattleRegionsInOneLine(it.regions, it.solution) > STARBATTLE_MAX_REGIONS_IN_ONE_LINE }
        assertEquals("puzzles with too many regions in one line", emptyList<String>(), lined.map { it.id })
    }

    @Test
    fun `three-star puzzles are 13x13`() {
        val misplaced = bank.filter { it.k == 3 && it.size != STARBATTLE_THREE_STAR_SIZE }
        assertEquals("three-star puzzles of another size", emptyList<String>(), misplaced.map { it.id })
    }

    @Test
    fun `every puzzle grades into its tier`() {
        val misgraded = bank.mapNotNull { entry ->
            val tier = classifyStarBattlePuzzle(entry.size, entry.k, entry.regions, solveStarBattle(entry.size, entry.k, entry.regions))
            "${entry.id}: ${entry.difficulty} grades as $tier".takeIf { tier != entry.difficulty }
        }
        assertEquals("puzzles outside their tier", emptyList<String>(), misgraded)
    }

    @Test
    fun `no star layout answers more than one in twenty puzzles of a tier`() {
        val overused = bank.groupBy { it.difficulty }.flatMap { (tier, puzzles) ->
            puzzles.groupingBy { "${it.k} stars ${it.size}x${it.size} ${starLayoutKey(it)}" }.eachCount()
                .filterValues { it * 20 > puzzles.size }
                .map { (layout, count) -> "$tier: $count of ${puzzles.size} share $layout" }
        }
        assertEquals("star layouts shared by too many puzzles", emptyList<String>(), overused)
    }

    @Test
    fun `ids are unique`() {
        val duplicates = bank.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        assertEquals("duplicate ids", emptySet<String>(), duplicates)
    }

    @Test
    fun `every puzzle has exactly one solution`() {
        bank.forEach { entry -> assertEquals(entry.id, 1, countStarBattleSolutions(entry.size, entry.k, entry.regions)) }
    }

    @Test
    fun `every stored solution follows the rules`() {
        bank.forEach { entry -> assertEquals(entry.id, emptyList<String>(), ruleBreaks(entry)) }
    }
}
