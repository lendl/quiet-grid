package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry

val CRYPTARITHM_MEDIUM_ENTRY = CryptarithmPuzzleEntry(
    id = "cryptarithm-medium-test",
    difficulty = "medium",
    layout = "lines",
    lines = listOf("CD + DC = FF", "F * C = KH"),
    givens = mapOf("C" to 3),
    solution = mapOf("C" to 3, "D" to 4, "F" to 7, "H" to 1, "K" to 2),
    manyAnswers = true,
)

val CRYPTARITHM_EASY_ENTRY = CryptarithmPuzzleEntry(
    id = "cryptarithm-easy-test",
    difficulty = "easy",
    layout = "lines",
    lines = listOf("C + D = FH", "H + C = K", "K - D = L"),
    givens = mapOf("C" to 7, "D" to 5),
    solution = mapOf("C" to 7, "D" to 5, "F" to 1, "H" to 2, "K" to 9, "L" to 4),
)
