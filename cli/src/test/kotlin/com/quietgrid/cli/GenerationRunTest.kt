package com.quietgrid.cli

import kotlinx.serialization.Serializable
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Serializable
private data class RunFixture(val id: String)

class GenerationRunTest {
    private var now = 0L
    private val bankPath = Files.createTempDirectory("generation-run").resolve("bank.json").toString()

    private fun bankIds() = readPuzzleEntries(bankPath, RunFixture.serializer()).map { it.id }

    private val lines = mutableListOf<String>()

    private fun newRun(target: Int = 5, maxAttempts: Int? = null, saveIntervalSeconds: Long = 30, stallMillis: Long? = null) = GenerationRun(
        label = "test",
        target = target,
        bankPath = bankPath,
        serializer = RunFixture.serializer(),
        maxAttempts = maxAttempts,
        saveIntervalSeconds = saveIntervalSeconds,
        stallMillis = stallMillis,
        clock = { now },
        log = { lines += it },
    ) { it.id }

    @Test
    fun `a tick after a minute without news logs the rejection reasons`() {
        val run = newRun()
        run.nextAttempt()
        run.reject("ended up medium")
        lines.clear()

        now = 60_000
        run.tick()

        val status = lines.single()
        assertTrue("at attempt 1" in status && "ended up medium 1" in status)
    }

    @Test
    fun `a zero save interval writes each puzzle to the bank as soon as it is accepted`() {
        val run = newRun(saveIntervalSeconds = 0)

        run.accept(RunFixture("a"))

        assertEquals(listOf("a"), bankIds())
    }

    @Test
    fun `a puzzle waits in memory until a tick after the save interval`() {
        val run = newRun(saveIntervalSeconds = 30)
        now = 1_000
        run.accept(RunFixture("a"))
        val beforeInterval = bankIds()

        now = 31_000
        run.tick()

        assertEquals(emptyList(), beforeInterval)
        assertEquals(listOf("a"), bankIds())
    }

    @Test
    fun `finish writes puzzles that were not saved yet`() {
        val run = newRun(saveIntervalSeconds = 3_600)
        run.accept(RunFixture("a"))

        run.finish()

        assertEquals(listOf("a"), bankIds())
    }

    @Test
    fun `a puzzle already in the bank is not counted`() {
        writePuzzleEntries(bankPath, listOf(RunFixture("a")), RunFixture.serializer())
        val run = newRun()

        val accepted = run.accept(RunFixture("a"))

        assertFalse(accepted)
        assertEquals(0, run.found)
    }

    @Test
    fun `nextAttempt stops at the attempt cap`() {
        val run = newRun(maxAttempts = 2)

        val answers = List(3) { run.nextAttempt() }

        assertEquals(listOf(true, true, false), answers)
    }

    @Test
    fun `nextAttempt stops once the target is reached`() {
        val run = newRun(target = 1)
        run.accept(RunFixture("a"))

        assertFalse(run.nextAttempt())
    }

    @Test
    fun `nextAttempt stops once no puzzle came within the stall time`() {
        val run = newRun(stallMillis = 60_000)
        now = 59_999
        val beforeStall = run.nextAttempt()

        now = 60_000

        assertEquals(listOf(true, false), listOf(beforeStall, run.nextAttempt()))
    }

    @Test
    fun `an accepted puzzle restarts the stall time`() {
        val run = newRun(stallMillis = 60_000)
        now = 50_000
        run.accept(RunFixture("a"))

        now = 100_000

        assertTrue(run.nextAttempt())
    }

    @Test
    fun `the closing line says the run stopped on a stall`() {
        val run = newRun(stallMillis = 60_000)
        now = 60_000
        run.nextAttempt()

        run.finish()

        assertTrue(lines.any { "Generated 0/5" in it && "no new puzzle for 1m00s" in it })
    }
}
