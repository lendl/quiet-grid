package com.quietgrid.app.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.quietgrid.app.data.JourneyMilestoneEntity
import com.quietgrid.app.data.JourneyProgressEntity
import com.quietgrid.app.data.PlayHistoryRepository
import com.quietgrid.app.data.PlayRecordEntity
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.data.buildQuietGrid
import com.quietgrid.app.data.preferencesDataStoreForTest
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import java.io.File
import kotlin.time.Clock
import kotlin.time.Instant

class BackupTestPhone(folder: File) : AutoCloseable {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val dataStore: DataStore<Preferences> = preferencesDataStoreForTest(scope) { File(folder, "phone.preferences_pb") }
    val database: QuietGridDatabase =
        Room.inMemoryDatabaseBuilder<QuietGridDatabase>(ApplicationProvider.getApplicationContext()).buildQuietGrid(AndroidSQLiteDriver())
    private val history = PlayHistoryRepository(dataStore, database.playHistoryDao())
    val language = FakeAppLanguage()
    val service = BackupService(
        dataStore = dataStore,
        database = database,
        appInfo = object : AppInfo {
            override val versionName = "9.9.9"
            override val system = "test"
            override val device = "test"
        },
        appLanguage = language,
        migrateLegacyHistory = history::migrateLegacyHistory,
        clock = object : Clock {
            override fun now() = CREATED_AT
        },
    )

    suspend fun preferences(): Map<String, Any> = dataStore.data.first().asMap().mapKeys { it.key.name }

    suspend fun playRecords(): List<PlayRecordEntity> = database.playHistoryDao().allRecords().first().map { it.copy(id = 0) }

    override fun close() {
        database.close()
        scope.cancel()
    }

    companion object {
        val CREATED_AT = Instant.parse("2026-12-20T18:04:00Z")
    }
}

class FakeAppLanguage(private var tag: String = "") : AppLanguage {
    override fun currentTag() = tag
    override fun systemLanguageTag() = "en"
    override fun setLanguage(tag: String) {
        this.tag = tag
    }
}

val solvedRecord = PlayRecordEntity(
    gameId = "sudoku",
    difficulty = "hard",
    puzzleId = "p-1",
    solved = true,
    score = 9100,
    elapsedSeconds = 321,
    timestampMillis = 1_700_000_000_000,
    lossReason = "none",
    isChallenger = true,
    puzzlesSolved = 4,
    dailyDate = "2026-12-01",
    shareDetail = "detail",
    journeyStop = "j-001",
    journeyStars = 2,
)

val lostRecord = PlayRecordEntity(
    gameId = "takuzu",
    difficulty = "easy",
    puzzleId = null,
    solved = false,
    score = 0,
    elapsedSeconds = 12,
    timestampMillis = 1_700_000_100_000,
    lossReason = null,
)

val clearedStop = JourneyProgressEntity(
    scope = "sudoku",
    puzzleId = "j-001",
    stars = 3,
    cleared = true,
    clean = true,
    underTarget = true,
    bestSeconds = 88,
    bestScore = 9500,
    skipped = true,
    attempts = 2,
    nextPuzzleId = "j-replay",
    lastPlayedMillis = 1_700_000_200_000,
    retiredPuzzleIds = "j-001\nj-old",
)

val openStop = JourneyProgressEntity(
    scope = "sudoku",
    puzzleId = "j-002",
    stars = 0,
    cleared = false,
    clean = false,
    underTarget = false,
    bestSeconds = null,
    bestScore = null,
    skipped = false,
    attempts = 1,
    nextPuzzleId = null,
    lastPlayedMillis = 1_700_000_300_000,
)

val chapterMilestone = JourneyMilestoneEntity("sudoku", "chapter", chapterIndex = 1, achievedMillis = 5, shownMillis = 6)
