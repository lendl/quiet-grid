package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.app.data.isLegacyMigratedTimestamp
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.logs_reason_abandoned
import com.quietgrid.shared.resources.logs_reason_bank_exhausted
import com.quietgrid.shared.resources.logs_reason_generic
import com.quietgrid.shared.resources.logs_reason_lives_exhausted
import com.quietgrid.shared.resources.logs_reason_rule_failure
import com.quietgrid.shared.resources.logs_reason_time_up
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource

enum class LogsMode { ALL, SOLO, CHALLENGER }

private val knownGameKeys: Set<String> = GameId.entries.mapTo(HashSet()) { it.key }

fun filterLogRecords(records: List<PlayRecord>, mode: LogsMode, gameId: GameId?): List<PlayRecord> = records
    .filter { record -> record.gameId in knownGameKeys }
    .filter { record ->
        when (mode) {
            LogsMode.ALL -> true
            LogsMode.SOLO -> !record.isChallenger
            LogsMode.CHALLENGER -> record.isChallenger
        }
    }
    .filter { record -> gameId == null || record.gameId == gameId.key }
    .sortedByDescending { it.timestampMillis }

data class LogDay(val date: LocalDate?, val records: List<PlayRecord>) {
    val key: String get() = date?.toString() ?: "undated"
    val solvedCount: Int get() = records.count { it.solved }
}

fun groupLogsByDay(records: List<PlayRecord>, zone: TimeZone): List<LogDay> {
    val dated = records
        .filterNot { isLegacyMigratedTimestamp(it.timestampMillis) }
        .sortedByDescending { it.timestampMillis }
        .groupBy { Instant.fromEpochMilliseconds(it.timestampMillis).toLocalDateTime(zone).date }
        .map { (date, dayRecords) -> LogDay(date, dayRecords) }
    val undated = records.filter { isLegacyMigratedTimestamp(it.timestampMillis) }
    return if (undated.isEmpty()) dated else dated + LogDay(null, undated)
}

fun logsReasonLabelRes(reason: String): StringResource = when (reason) {
    "time_up" -> Res.string.logs_reason_time_up
    "lives_exhausted", "out_of_lives", "hearts_exhausted" -> Res.string.logs_reason_lives_exhausted
    "bank_exhausted" -> Res.string.logs_reason_bank_exhausted
    "abandoned" -> Res.string.logs_reason_abandoned
    "rule-failure", "no-moves-left" -> Res.string.logs_reason_rule_failure
    else -> Res.string.logs_reason_generic
}
