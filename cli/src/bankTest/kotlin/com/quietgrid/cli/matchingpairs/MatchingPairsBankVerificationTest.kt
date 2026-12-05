package com.quietgrid.cli.matchingpairs

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.matchingpairs.MATCHINGPAIRS_PAIR_COUNTS
import com.quietgrid.engine.matchingpairs.MatchingPairsPuzzleEntry
import com.quietgrid.engine.matchingpairs.matchingPairsProblems
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class MatchingPairsBankVerificationTest {
    private val bank: List<MatchingPairsPuzzleEntry> = Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(MatchingPairsPuzzleEntry.serializer()), File("$ASSETS_DIR/matchingpairs_puzzles.json").readText())

    @Test
    fun `every tier has puzzles`() {
        Difficulty.entries.forEach { difficulty -> assertTrue(bank.any { it.difficulty == difficulty.key }, difficulty.key) }
    }

    @Test
    fun `every tier size has at least 65 boards`() {
        MATCHINGPAIRS_PAIR_COUNTS.forEach { (difficulty, sizes) ->
            sizes.forEach { pairs ->
                val count = bank.count { it.difficulty == difficulty.key && it.pairCount == pairs }
                assertTrue(count >= 65, "${difficulty.key} $pairs pairs has $count boards")
            }
        }
    }

    @Test
    fun `every board has a rating`() {
        assertEquals(emptyList(), bank.filter { it.rating == null }.map { it.id })
    }

    @Test
    fun `ids are unique and match their content`() {
        assertEquals(bank.size, bank.map { it.id }.toSet().size)
        bank.forEach { entry -> assertEquals(matchingPairsPuzzleId(entry.copy(id = "")), entry.id) }
    }

    @Test
    fun `every puzzle is a valid board at its own tier`() {
        bank.forEach { entry -> assertEquals(emptyList(), matchingPairsProblems(entry), entry.id) }
    }
}
