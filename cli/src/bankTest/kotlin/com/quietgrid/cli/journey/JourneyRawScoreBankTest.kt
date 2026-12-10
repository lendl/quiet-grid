package com.quietgrid.cli.journey

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.animalDokuRawScore
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.arrowescape.arrowEscapeRawScore
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import com.quietgrid.engine.blockescape.blockEscapeRawScore
import com.quietgrid.engine.circuit.CircuitPuzzleEntry
import com.quietgrid.engine.circuit.circuitRawScore
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import com.quietgrid.engine.hashi.hashiRawScore
import com.quietgrid.engine.journey.JOURNEY_TIER_SPAN
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.links.linksRawScore
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.analyzeStarBattleSolveResult
import com.quietgrid.engine.starbattle.solveStarBattle
import com.quietgrid.engine.starbattle.starBattleRawScore
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry
import com.quietgrid.engine.sudoku.sudokuRawScore
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry
import com.quietgrid.engine.wordswap.wordSwapRawScore
import java.io.File
import kotlin.test.assertTrue
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

private val json = Json { ignoreUnknownKeys = true }

private fun <T> bank(file: String, serializer: KSerializer<T>): List<T> =
    json.decodeFromString(ListSerializer(serializer), File("$ASSETS_DIR/$file").readText())

private val animalDoku by lazy { bank("animaldoku_puzzles.json", AnimalDokuPuzzleEntry.serializer()) }
private val arrowEscape by lazy {
    Difficulty.entries.flatMap { tier -> bank("arrowescape_puzzles_${tier.key}.json", ArrowEscapePuzzleEntry.serializer()).take(5) }
}
private val starBattle by lazy { bank("starbattle_puzzles.json", StarBattlePuzzleEntry.serializer()) }
private val sudoku by lazy { bank("sudoku_puzzles.json", SudokuPuzzleEntry.serializer()) }
private val blockEscape by lazy { bank("blockescape_puzzles.json", BlockEscapePuzzleEntry.serializer()) }
private val circuit by lazy { bank("circuit_puzzles.json", CircuitPuzzleEntry.serializer()) }
private val links by lazy { bank("links_puzzles.json", LinksPuzzleEntry.serializer()) }
private val wordSwap by lazy { bank("wordswap_puzzles.json", WordSwapPuzzleEntry.serializer()) }
private val hashi by lazy { bank("hashi_puzzles.json", HashiPuzzleEntry.serializer()) }

class JourneyRawScoreBankTest {
    private fun <T> samplePerTier(entries: List<T>, difficulty: (T) -> String, count: Int): List<T> =
        Difficulty.entries.flatMap { tier -> entries.filter { difficulty(it) == tier.key }.take(count) }

    private fun tierOf(key: String): Long = Difficulty.entries.first { it.key == key }.ordinal.toLong()

    private fun <T> assertInTierSlot(entries: List<T>, id: (T) -> String, difficulty: (T) -> String, rawScore: (T) -> Long) {
        samplePerTier(entries, difficulty, 5).forEach { assertEquals(id(it), tierOf(difficulty(it)), rawScore(it) / JOURNEY_TIER_SPAN) }
    }

    @Test
    fun `sudoku raw scores sit inside their tier slot`() {
        assertInTierSlot(sudoku, { it.id }, { it.difficulty }, ::sudokuRawScore)
    }

    @Test
    fun `animal doku raw scores sit inside their tier slot`() {
        assertInTierSlot(animalDoku, { it.id }, { it.difficulty }, ::animalDokuRawScore)
    }

    @Test
    fun `arrow escape raw scores sit inside their tier slot`() {
        assertInTierSlot(arrowEscape, { it.id }, { it.difficulty }, ::arrowEscapeRawScore)
    }

    @Test
    fun `star battle raw scores sit inside their tier slot`() {
        assertInTierSlot(starBattle, { it.id }, { it.difficulty }, ::starBattleRawScore)
    }

    @Test
    fun `hard boards that need a chain rank above hard boards that need none`() {
        val hard = starBattle.filter { it.difficulty == "hard" }
            .groupBy { analyzeStarBattleSolveResult(solveStarBattle(it.size, it.k, it.regions)).chainRepeats > 0 }
        val withoutChains = hard.getValue(false).maxOf { starBattleRawScore(it) }
        val withChains = hard.getValue(true).minOf { starBattleRawScore(it) }
        assertTrue(withoutChains < withChains, "best chain-free board $withoutChains is not below worst chain board $withChains")
    }

    @Test
    fun `block escape raw scores sit inside their tier slot`() {
        assertInTierSlot(blockEscape, { it.id }, { it.difficulty }, ::blockEscapeRawScore)
    }

    @Test
    fun `circuit raw scores sit inside their tier slot`() {
        assertInTierSlot(circuit, { it.id }, { it.difficulty }, ::circuitRawScore)
    }

    @Test
    fun `links raw scores sit inside their tier slot`() {
        assertInTierSlot(links, { it.id }, { it.difficulty }, ::linksRawScore)
    }

    @Test
    fun `hashi raw scores sit inside their tier slot`() {
        assertInTierSlot(hashi, { it.id }, { it.difficulty }, ::hashiRawScore)
    }

    @Test
    fun `word swap raw scores sit inside their tier slot`() {
        assertInTierSlot(wordSwap, { it.id }, { it.difficulty }, ::wordSwapRawScore)
    }

    @Test
    fun `block escape ranks more moves higher inside a tier`() {
        val medium = blockEscape.filter { it.difficulty == "medium" }
        val shortest = medium.filter { it.minMoves == medium.minOf { m -> m.minMoves } }.maxOf { blockEscapeRawScore(it) }
        val longest = medium.filter { it.minMoves == medium.maxOf { m -> m.minMoves } }.minOf { blockEscapeRawScore(it) }
        assertTrue(shortest < longest, "fewest-move score $shortest is not below most-move score $longest")
    }

    @Test
    fun `word swap ranks more swaps higher inside a tier`() {
        val hard = wordSwap.filter { it.difficulty == "hard" }
        val fewest = hard.filter { it.minSwaps == hard.minOf { h -> h.minSwaps } }.maxOf { wordSwapRawScore(it) }
        val most = hard.filter { it.minSwaps == hard.maxOf { h -> h.minSwaps } }.minOf { wordSwapRawScore(it) }
        assertTrue(fewest < most, "fewest-swap score $fewest is not below most-swap score $most")
    }
}
