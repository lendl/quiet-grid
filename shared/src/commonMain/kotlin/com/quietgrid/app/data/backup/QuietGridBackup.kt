package com.quietgrid.app.data.backup

import com.quietgrid.app.data.JourneyMilestoneEntity
import com.quietgrid.app.data.JourneyProgressEntity
import com.quietgrid.app.data.PlayRecordEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlin.time.Instant

const val BACKUP_FORMAT = "quietgrid-backup"
const val BACKUP_VERSION = 1

@Serializable
data class QuietGridBackup(
    val format: String,
    val version: Int,
    val appVersion: String,
    val createdAt: Instant,
    val preferences: List<BackupPreference>,
    val playRecords: List<BackupPlayRecord>,
    val journeyProgress: List<BackupJourneyProgress>,
    val journeyMilestones: List<BackupJourneyMilestone>,
    val language: String? = null,
)

@Serializable
data class BackupPreference(val key: String, val type: String, val value: JsonElement)

@Serializable
data class BackupPlayRecord(
    val gameId: String,
    val difficulty: String,
    val puzzleId: String? = null,
    val solved: Boolean,
    val score: Int,
    val elapsedSeconds: Int,
    val timestampMillis: Long,
    val lossReason: String? = null,
    val isChallenger: Boolean = false,
    val puzzlesSolved: Int? = null,
    val dailyDate: String? = null,
    val shareDetail: String? = null,
    val journeyStop: String? = null,
    val journeyStars: Int? = null,
)

@Serializable
data class BackupJourneyProgress(
    val scope: String,
    val puzzleId: String,
    val stars: Int,
    val cleared: Boolean,
    val clean: Boolean,
    val underTarget: Boolean,
    val bestSeconds: Int? = null,
    val bestScore: Int? = null,
    val skipped: Boolean,
    val attempts: Int,
    val nextPuzzleId: String? = null,
    val lastPlayedMillis: Long,
    val retiredPuzzleIds: String = "",
)

@Serializable
data class BackupJourneyMilestone(
    val scope: String,
    val kind: String,
    val chapterIndex: Int,
    val achievedMillis: Long,
    val shownMillis: Long? = null,
)

internal fun PlayRecordEntity.toBackup() = BackupPlayRecord(
    gameId = gameId,
    difficulty = difficulty,
    puzzleId = puzzleId,
    solved = solved,
    score = score,
    elapsedSeconds = elapsedSeconds,
    timestampMillis = timestampMillis,
    lossReason = lossReason,
    isChallenger = isChallenger,
    puzzlesSolved = puzzlesSolved,
    dailyDate = dailyDate,
    shareDetail = shareDetail,
    journeyStop = journeyStop,
    journeyStars = journeyStars,
)

internal fun BackupPlayRecord.toEntity() = PlayRecordEntity(
    gameId = gameId,
    difficulty = difficulty,
    puzzleId = puzzleId,
    solved = solved,
    score = score,
    elapsedSeconds = elapsedSeconds,
    timestampMillis = timestampMillis,
    lossReason = lossReason,
    isChallenger = isChallenger,
    puzzlesSolved = puzzlesSolved,
    dailyDate = dailyDate,
    shareDetail = shareDetail,
    journeyStop = journeyStop,
    journeyStars = journeyStars,
)

internal fun JourneyProgressEntity.toBackup() = BackupJourneyProgress(
    scope = scope,
    puzzleId = puzzleId,
    stars = stars,
    cleared = cleared,
    clean = clean,
    underTarget = underTarget,
    bestSeconds = bestSeconds,
    bestScore = bestScore,
    skipped = skipped,
    attempts = attempts,
    nextPuzzleId = nextPuzzleId,
    lastPlayedMillis = lastPlayedMillis,
    retiredPuzzleIds = retiredPuzzleIds,
)

internal fun BackupJourneyProgress.toEntity() = JourneyProgressEntity(
    scope = scope,
    puzzleId = puzzleId,
    stars = stars,
    cleared = cleared,
    clean = clean,
    underTarget = underTarget,
    bestSeconds = bestSeconds,
    bestScore = bestScore,
    skipped = skipped,
    attempts = attempts,
    nextPuzzleId = nextPuzzleId,
    lastPlayedMillis = lastPlayedMillis,
    retiredPuzzleIds = retiredPuzzleIds,
)

internal fun JourneyMilestoneEntity.toBackup() = BackupJourneyMilestone(scope, kind, chapterIndex, achievedMillis, shownMillis)

internal fun BackupJourneyMilestone.toEntity() = JourneyMilestoneEntity(scope, kind, chapterIndex, achievedMillis, shownMillis)
