package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.logs_reason_abandoned
import com.quietgrid.shared.resources.logs_reason_bank_exhausted
import com.quietgrid.shared.resources.logs_reason_generic
import com.quietgrid.shared.resources.logs_reason_lives_exhausted
import com.quietgrid.shared.resources.logs_reason_rule_failure
import com.quietgrid.shared.resources.logs_reason_time_up
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

private fun record(gameId: GameId, isChallenger: Boolean, timestampMillis: Long) = PlayRecord(
    gameId = gameId.key,
    difficulty = "easy",
    puzzleId = null,
    solved = true,
    score = 10,
    elapsedSeconds = 30,
    timestampMillis = timestampMillis,
    isChallenger = isChallenger,
    puzzlesSolved = if (isChallenger) 3 else null,
)

class LogsFilterTest {

    @Test
    fun `ALL mode with no game filter returns everything newest first`() {
        val oldest = record(GameId.SUDOKU, isChallenger = false, timestampMillis = 1L)
        val newest = record(GameId.TAKUZU, isChallenger = true, timestampMillis = 2L)

        val result = filterLogRecords(listOf(oldest, newest), LogsMode.ALL, gameId = null)

        assertEquals(listOf(newest, oldest), result)
    }

    @Test
    fun `records of games no longer in the app are dropped`() {
        val known = record(GameId.SUDOKU, isChallenger = false, timestampMillis = 1L)
        val removed = known.copy(gameId = "flowfree", timestampMillis = 2L)

        val result = filterLogRecords(listOf(known, removed), LogsMode.ALL, gameId = null)

        assertEquals(listOf(known), result)
    }

    @Test
    fun `SOLO mode excludes Challenger records`() {
        val solo = record(GameId.SUDOKU, isChallenger = false, timestampMillis = 1L)
        val challenger = record(GameId.SUDOKU, isChallenger = true, timestampMillis = 2L)

        val result = filterLogRecords(listOf(solo, challenger), LogsMode.SOLO, gameId = null)

        assertEquals(listOf(solo), result)
    }

    @Test
    fun `CHALLENGER mode excludes solo records`() {
        val solo = record(GameId.SUDOKU, isChallenger = false, timestampMillis = 1L)
        val challenger = record(GameId.SUDOKU, isChallenger = true, timestampMillis = 2L)

        val result = filterLogRecords(listOf(solo, challenger), LogsMode.CHALLENGER, gameId = null)

        assertEquals(listOf(challenger), result)
    }

    @Test
    fun `game filter narrows to one game regardless of mode`() {
        val sudoku = record(GameId.SUDOKU, isChallenger = false, timestampMillis = 1L)
        val takuzu = record(GameId.TAKUZU, isChallenger = false, timestampMillis = 2L)

        val result = filterLogRecords(listOf(sudoku, takuzu), LogsMode.ALL, gameId = GameId.SUDOKU)

        assertEquals(listOf(sudoku), result)
    }

    @Test
    fun `groupLogsByDay splits by local day newest first`() {
        val utc = TimeZone.UTC
        fun at(day: Int, hour: Int) = LocalDateTime(2026, 9, day, hour, 0).toInstant(utc).toEpochMilliseconds()
        val morning24 = record(GameId.SUDOKU, isChallenger = false, timestampMillis = at(24, 8))
        val evening24 = record(GameId.TAKUZU, isChallenger = false, timestampMillis = at(24, 22))
        val noon25 = record(GameId.SUDOKU, isChallenger = false, timestampMillis = at(25, 12))

        val days = groupLogsByDay(listOf(morning24, noon25, evening24), utc)

        assertEquals(listOf(LocalDate(2026, 9, 25), LocalDate(2026, 9, 24)), days.map { it.date })
        assertEquals(listOf(evening24, morning24), days[1].records)
    }

    @Test
    fun `logsReasonLabelRes maps known reasons and falls back for unknown ones`() {
        assertEquals(Res.string.logs_reason_time_up, logsReasonLabelRes("time_up"))
        assertEquals(Res.string.logs_reason_lives_exhausted, logsReasonLabelRes("lives_exhausted"))
        assertEquals(Res.string.logs_reason_lives_exhausted, logsReasonLabelRes("out_of_lives"))
        assertEquals(Res.string.logs_reason_lives_exhausted, logsReasonLabelRes("hearts_exhausted"))
        assertEquals(Res.string.logs_reason_bank_exhausted, logsReasonLabelRes("bank_exhausted"))
        assertEquals(Res.string.logs_reason_abandoned, logsReasonLabelRes("abandoned"))
        assertEquals(Res.string.logs_reason_rule_failure, logsReasonLabelRes("rule-failure"))
        assertEquals(Res.string.logs_reason_rule_failure, logsReasonLabelRes("no-moves-left"))
        assertEquals(Res.string.logs_reason_generic, logsReasonLabelRes("some-unmapped-reason"))
    }
}
