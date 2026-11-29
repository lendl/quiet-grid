package com.quietgrid.cli.starbattle

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.countStarBattleSolutions
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

private val bank: List<StarBattlePuzzleEntry> by lazy {
    Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(StarBattlePuzzleEntry.serializer()), File("$ASSETS_DIR/starbattle_puzzles.json").readText())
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
            assertTrue("no ${difficulty.key} puzzles", bank.any { it.difficulty == difficulty.key })
        }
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
