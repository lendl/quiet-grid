package com.quietgrid.cli.cryptarithm

import com.quietgrid.cli.GenerateCommand
import com.quietgrid.cli.GenerationRun
import com.quietgrid.cli.GenerationState
import com.quietgrid.cli.readPuzzleEntries
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.cryptarithmDedupKey
import kotlin.random.Random

private const val ATTEMPTS_PER_PUZZLE = 20_000

fun cryptarithmBankPath(outDir: String): String = "$outDir/cryptarithm_puzzles.json"

private fun chooseLayout(difficulty: Difficulty, requested: String?, usage: CryptarithmTierUsage): String = when {
    difficulty == Difficulty.EASY -> CRYPTARITHM_LAYOUT_LINES
    requested != null -> requested
    (usage.layouts[CRYPTARITHM_LAYOUT_GRID] ?: 0) < (usage.layouts[CRYPTARITHM_LAYOUT_LINES] ?: 0) -> CRYPTARITHM_LAYOUT_GRID
    else -> CRYPTARITHM_LAYOUT_LINES
}

fun runCryptarithmGeneration(command: GenerateCommand, difficulty: Difficulty) {
    command.layout?.let { require(it == CRYPTARITHM_LAYOUT_LINES || it == CRYPTARITHM_LAYOUT_GRID) { "--layout must be lines or grid, not $it" } }
    val bankPath = cryptarithmBankPath(command.outDir)
    val serializer = CryptarithmPuzzleEntry.serializer()
    val state = GenerationState("${command.outDir}/.generation-state/cryptarithm.json")
    val tierEntries = readPuzzleEntries(bankPath, serializer).filter { it.difficulty == difficulty.key }
    val requested = command.fillTo?.let { maxOf(0, it - tierEntries.size) } ?: command.count
    val finalTotal = tierEntries.size + requested
    var usage = cryptarithmTierUsage(tierEntries)
    val lock = Any()
    val seeds = Random(System.nanoTime()).let { random -> List(maxOf(1, command.threads)) { random.nextLong() } }
    GenerationRun(
        label = listOfNotNull("cryptarithm", difficulty.key, command.layout).joinToString(" "),
        target = requested,
        bankPath = bankPath,
        serializer = serializer,
        maxAttempts = requested * ATTEMPTS_PER_PUZZLE,
        state = state,
        saveIntervalSeconds = command.saveIntervalSeconds,
        dedupeKey = ::cryptarithmDedupKey,
    ).execute {
        val workers = seeds.map { seed ->
            Thread {
                val random = Random(seed)
                while (nextAttempt()) {
                    val snapshot = synchronized(lock) { usage }
                    val layout = chooseLayout(difficulty, command.layout, snapshot)
                    when (val attempt = attemptCryptarithm(difficulty, layout, snapshot, "pending", random)) {
                        is CryptarithmAttempt.Rejected -> reject(attempt.reason)
                        is CryptarithmAttempt.Accepted -> synchronized(lock) {
                            val profile = attempt.grading.profile
                            val quota = cryptarithmQuotaReason(difficulty, usage, profile.trickTypes, finalTotal)
                            when {
                                quota != null -> reject(quota)
                                claim(attempt.key) -> {
                                    val entry = attempt.entry.copy(id = state.nextPuzzleId("cryptarithm-${difficulty.key}"))
                                    val detail = "${entry.layout} ${entry.solution.size} letters, ${profile.realSteps} steps, " +
                                        "tricks ${profile.trickTypes.joinToString("+").ifEmpty { "none" }}, what-if ${profile.maxWhatIfDepth}"
                                    if (accept(entry, detail)) usage = usage.plus(entry, attempt.grading)
                                }
                            }
                        }
                    }
                }
            }.also { it.start() }
        }
        workers.forEach { it.join() }
    }
    refreshCryptarithmFlags(bankPath)
}
