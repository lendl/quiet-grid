package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.countCryptarithmSolutions
import com.quietgrid.engine.cryptarithm.cryptarithmAllowsFreeChoice
import com.quietgrid.engine.cryptarithm.cryptarithmDedupKey
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.isCryptarithmSolved
import com.quietgrid.engine.cryptarithm.isWordSum
import com.quietgrid.engine.cryptarithm.toCharDigits
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CryptarithmBankVerificationTest {
    private val bank: List<CryptarithmPuzzleEntry> =
        readPuzzleEntries("$ASSETS_DIR/cryptarithm_puzzles.json", CryptarithmPuzzleEntry.serializer())

    @Test
    fun `every tier has at least its target puzzle count`() {
        val targets = mapOf(Difficulty.EASY to 120, Difficulty.MEDIUM to 200, Difficulty.HARD to 200, Difficulty.EXPERT to 150)
        targets.forEach { (difficulty, target) ->
            assertTrue(bank.count { it.difficulty == difficulty.key } >= target, difficulty.key)
        }
    }

    @Test
    fun `every stored solution is valid`() {
        bank.forEach { entry ->
            assertTrue(isCryptarithmSolved(entry.toPuzzle(), entry.solution.toCharDigits()), entry.id)
        }
    }

    @Test
    fun `every puzzle grades into its tier with its shape`() {
        bank.forEach { entry ->
            val grading = gradeCryptarithm(entry)
            assertEquals(entry.difficulty, grading.grade, entry.id)
            assertTrue(grading.shapeOk, entry.id)
        }
    }

    @Test
    fun `hard and expert puzzles have one answer`() {
        bank.filter { !cryptarithmAllowsFreeChoice(it.difficulty) }.forEach { entry ->
            assertEquals(1, countCryptarithmSolutions(entry.toPuzzle(), cap = 2), entry.id)
        }
    }

    @Test
    fun `easy and medium puzzles pass the free choice check`() {
        bank.filter { cryptarithmAllowsFreeChoice(it.difficulty) }.forEach { entry ->
            val result = gradeCryptarithm(entry).result
            assertTrue(result.solved && result.freeChoiceHolds, entry.id)
        }
    }

    @Test
    fun `flags match what the engine computes`() {
        assertEquals(cryptarithmWithFlags(bank), bank)
    }

    @Test
    fun `letters, word lengths, operators, layouts and givens fit the tier`() {
        bank.forEach { entry -> assertEquals(emptyList(), cryptarithmShapeProblems(entry), entry.id) }
    }

    @Test
    fun `dedup keys are unique across the bank`() {
        assertEquals(bank.size, bank.map(::cryptarithmDedupKey).toSet().size)
    }

    @Test
    fun `every puzzle is a word sum`() {
        assertEquals(emptyList(), bank.filterNot { it.isWordSum }.map { it.id })
    }

    @Test
    fun `every tier mixes at least two letter counts`() {
        Difficulty.entries.forEach { difficulty ->
            assertTrue(bank.filter { it.difficulty == difficulty.key }.map { it.solution.size }.toSet().size >= 2, difficulty.key)
        }
    }
}
