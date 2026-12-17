package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.cryptarithmAllowsFreeChoice
import com.quietgrid.engine.cryptarithm.findCryptarithmHint
import com.quietgrid.engine.cryptarithm.toCharDigits
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlin.test.Test
import kotlin.test.assertTrue

class CryptarithmHintBankTest {
    private val bank: List<CryptarithmPuzzleEntry> =
        readPuzzleEntries("$ASSETS_DIR/cryptarithm_puzzles.json", CryptarithmPuzzleEntry.serializer())

    @Test
    fun `every puzzle gives a real hint from the starting digits`() {
        bank.forEach { entry ->
            val hint = findCryptarithmHint(
                puzzle = entry.toPuzzle(),
                playerDigits = entry.givens.toCharDigits(),
                recentFirst = emptyList(),
                allowFreeChoice = cryptarithmAllowsFreeChoice(entry.difficulty),
            )
            assertTrue(hint is CryptarithmHint.Step || hint is CryptarithmHint.FreeChoice, "${entry.id}: $hint")
        }
    }
}
