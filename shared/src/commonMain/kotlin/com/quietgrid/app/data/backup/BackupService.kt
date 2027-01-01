package com.quietgrid.app.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull
import kotlin.time.Clock

enum class BackupProblem { NotABackup, TooNew }

sealed interface BackupReadResult {
    data class Valid(val backup: QuietGridBackup, val summary: BackupSummary) : BackupReadResult
    data class Invalid(val reason: BackupProblem) : BackupReadResult
}

private val backupJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    prettyPrint = true
}

class BackupService(
    private val dataStore: DataStore<Preferences>,
    private val database: QuietGridDatabase,
    private val appInfo: AppInfo,
    private val appLanguage: AppLanguage,
    private val migrateLegacyHistory: suspend () -> Unit,
    private val clock: Clock = Clock.System,
    private val workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val playHistoryDao = database.playHistoryDao()
    private val journeyProgressDao = database.journeyProgressDao()

    suspend fun export(): String = withContext(workDispatcher) { backupJson.encodeToString(currentData()) }

    suspend fun summaryOfThisPhone(): BackupSummary = withContext(workDispatcher) { currentData().summary() }

    fun read(text: String): BackupReadResult = try {
        val root = backupJson.parseToJsonElement(text) as? JsonObject
        val format = (root?.get("format") as? JsonPrimitive)?.content
        val version = (root?.get("version") as? JsonPrimitive)?.intOrNull
        when {
            root == null || format != BACKUP_FORMAT || version == null || version < 1 -> BackupReadResult.Invalid(BackupProblem.NotABackup)
            version > BACKUP_VERSION -> BackupReadResult.Invalid(BackupProblem.TooNew)
            else -> {
                val backup = backupJson.decodeFromJsonElement<QuietGridBackup>(root)
                backup.preferences.forEach { it.toPair() }
                BackupReadResult.Valid(backup, backup.summary())
            }
        }
    } catch (_: IllegalArgumentException) {
        BackupReadResult.Invalid(BackupProblem.NotABackup)
    }

    suspend fun restore(backup: QuietGridBackup): Boolean = withContext(NonCancellable + workDispatcher) {
        migrateLegacyHistory()
        val pairs = backup.preferences.filterNot { isDeviceOnlyKey(it.key) }.map { it.toPair() }
        val before = dataStore.data.first().toBackup().map { it.toPair() }
        var finished = false
        try {
            dataStore.edit { it.replaceBackedUp(pairs) }
            replaceTables(backup)
            finished = true
        } finally {
            if (!finished) dataStore.edit { it.replaceBackedUp(before) }
        }
        migrateLegacyHistory()
        backup.language?.let(::changeLanguage) ?: false
    }

    suspend fun clearAll(): Boolean = withContext(NonCancellable + workDispatcher) {
        migrateLegacyHistory()
        changeTables { clearTables() }
        dataStore.edit { it.clearPlayerData() }
        changeLanguage("")
    }

    private fun changeLanguage(tag: String): Boolean {
        if (tag == appLanguage.currentTag()) return false
        appLanguage.setLanguage(tag)
        return true
    }

    private suspend fun clearTables() {
        playHistoryDao.clear()
        journeyProgressDao.clearProgress()
        journeyProgressDao.clearMilestones()
    }

    private suspend fun changeTables(change: suspend () -> Unit) {
        database.useWriterConnection { transactor -> transactor.immediateTransaction { change() } }
    }

    private suspend fun replaceTables(backup: QuietGridBackup) {
        changeTables {
            clearTables()
            playHistoryDao.insertAll(backup.playRecords.map { it.toEntity() })
            journeyProgressDao.insertAllProgress(backup.journeyProgress.map { it.toEntity() })
            journeyProgressDao.insertAllMilestones(backup.journeyMilestones.map { it.toEntity() })
        }
    }

    private suspend fun currentData(): QuietGridBackup {
        migrateLegacyHistory()
        return QuietGridBackup(
            format = BACKUP_FORMAT,
            version = BACKUP_VERSION,
            appVersion = appInfo.versionName,
            createdAt = clock.now(),
            preferences = dataStore.data.first().toBackup(),
            playRecords = playHistoryDao.allRecords().first().map { it.toBackup() },
            journeyProgress = journeyProgressDao.allProgress().map { it.toBackup() },
            journeyMilestones = journeyProgressDao.allMilestones().map { it.toBackup() },
            language = appLanguage.currentTag(),
        )
    }
}
