package com.quietgrid.app.data.backup

import android.app.Application
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.mix.Mix
import com.quietgrid.app.data.MixRepository
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.app.data.SettingsRepository
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertIs

private val DEVICE_ONLY_EXAMPLES = DEVICE_ONLY_KEYS - "play_history" + "tip_last_shown_day"

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class BackupServiceTest {
    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var phone: BackupTestPhone
    private val service get() = phone.service

    @Before
    fun setUp() {
        phone = BackupTestPhone(folder.root)
    }

    @After
    fun tearDown() {
        phone.close()
    }

    private suspend fun fillTables() {
        phone.database.playHistoryDao().insertAll(listOf(solvedRecord, lostRecord))
        phone.database.journeyProgressDao().insertAllProgress(listOf(clearedStop, openStop))
        phone.database.journeyProgressDao().insertAllMilestones(listOf(chapterMilestone))
    }

    private suspend fun clearPhone() {
        phone.dataStore.edit { it.clear() }
        phone.database.playHistoryDao().clear()
        phone.database.journeyProgressDao().clearProgress()
        phone.database.journeyProgressDao().clearMilestones()
    }

    private suspend fun put(name: String, value: String) {
        phone.dataStore.edit { it[stringPreferencesKey(name)] = value }
    }

    private fun valid(text: String): BackupReadResult.Valid = assertIs<BackupReadResult.Valid>(service.read(text))

    @Test
    fun `restore brings back every kind of preference`() = runBlocking {
        phone.dataStore.edit {
            it[booleanPreferencesKey("a_boolean")] = true
            it[intPreferencesKey("an_int")] = 540
            it[longPreferencesKey("a_long")] = Long.MAX_VALUE
            it[floatPreferencesKey("a_float")] = 0.1f
            it[doublePreferencesKey("a_double")] = 0.1
            it[stringPreferencesKey("a_string")] = "line \"one\"\nline two"
            it[stringSetPreferencesKey("a_set")] = setOf("sudoku", "takuzu")
            it[stringSetPreferencesKey("an_empty_set")] = emptySet()
        }
        val before = phone.preferences()
        val text = service.export()
        clearPhone()

        service.restore(valid(text).backup)

        assertEquals(before, phone.preferences())
    }

    @Test
    fun `restore brings back every column of the three tables`() = runBlocking {
        fillTables()
        val text = service.export()
        clearPhone()

        service.restore(valid(text).backup)

        assertEquals(listOf(solvedRecord, lostRecord), phone.playRecords())
        assertEquals(listOf(clearedStop, openStop), phone.database.journeyProgressDao().allProgress())
        assertEquals(listOf(chapterMilestone), phone.database.journeyProgressDao().allMilestones())
    }

    @Test
    fun `restore brings back the app language`() = runBlocking {
        phone.language.setLanguage("nl")
        val backup = valid(service.export()).backup
        phone.language.setLanguage("")

        val languageChanged = service.restore(backup)

        assertEquals("nl", phone.language.currentTag())
        assertEquals(true, languageChanged)
    }

    @Test
    fun `backup without a language keeps the current one`() = runBlocking {
        phone.language.setLanguage("nl")
        val text = service.export().replace(Regex(""",\s*"language": "nl""""), "")
        val backup = valid(text).backup

        val languageChanged = service.restore(backup)

        assertEquals(null, backup.language)
        assertEquals("nl", phone.language.currentTag())
        assertEquals(false, languageChanged)
    }

    @Test
    fun `clearAll removes everything except the asked permission`() = runBlocking {
        fillTables()
        DEVICE_ONLY_EXAMPLES.forEach { put(it, "device") }
        listOf("theme_mode", "favorite_game_ids", "badges_earned", "mixes", "stats_sudoku").forEach { put(it, "player") }
        phone.language.setLanguage("nl")

        service.clearAll()

        assertEquals(mapOf<String, Any>(REMINDER_PERMISSION_ASKED_KEY to "device"), phone.preferences())
        assertEquals(emptyList(), phone.playRecords())
        assertEquals(emptyList(), phone.database.journeyProgressDao().allProgress())
        assertEquals(emptyList(), phone.database.journeyProgressDao().allMilestones())
        assertEquals("", phone.language.currentTag())
    }

    @Test
    fun `restore replaces what was on the phone`() = runBlocking {
        val empty = valid(service.export()).backup
        fillTables()
        put("theme_mode", "DARK")

        service.restore(empty)

        assertEquals(emptyMap(), phone.preferences())
        assertEquals(emptyList(), phone.playRecords())
    }

    @Test
    fun `export leaves out device-only keys`() = runBlocking {
        DEVICE_ONLY_EXAMPLES.forEach { put(it, "device") }
        put("theme_mode", "DARK")

        assertEquals(listOf("theme_mode"), valid(service.export()).backup.preferences.map { it.key })
    }

    @Test
    fun `restore ignores device-only keys found in the file`() = runBlocking {
        val edited = valid(service.export()).backup.copy(
            preferences = DEVICE_ONLY_KEYS.map { BackupPreference(it, "string", JsonPrimitive("file")) },
        )

        service.restore(edited)

        assertEquals(emptyMap(), phone.preferences())
    }

    @Test
    fun `restore keeps the puzzle in progress`() = runBlocking {
        val backup = valid(service.export()).backup
        put("active_session", "puzzle")
        put("active_mix_id", "mix")

        service.restore(backup)

        assertEquals(mapOf<String, Any>("active_session" to "puzzle", "active_mix_id" to "mix"), phone.preferences())
    }

    @Test
    fun `export includes play history that was not moved to the database yet`() = runBlocking {
        val old = PlayRecord("sudoku", "easy", solved = true, score = 10, elapsedSeconds = 5, timestampMillis = 7)
        put("play_history", Json.encodeToString(listOf(old)))

        assertEquals(listOf(7L), valid(service.export()).backup.playRecords.map { it.timestampMillis })
    }

    @Test
    fun `text that is not JSON is not a backup`() {
        assertEquals(BackupReadResult.Invalid(BackupProblem.NotABackup), service.read("hello"))
    }

    @Test
    fun `JSON without the format field is not a backup`() {
        assertEquals(BackupReadResult.Invalid(BackupProblem.NotABackup), service.read("""{"version": 1}"""))
    }

    @Test
    fun `a backup with a value that does not match its type is refused`() = runBlocking {
        put("theme_mode", "DARK")
        val broken = service.export().replace("\"string\"", "\"int\"")

        assertEquals(BackupReadResult.Invalid(BackupProblem.NotABackup), service.read(broken))
    }

    @Test
    fun `a backup with a newer version is too new`() {
        assertEquals(
            BackupReadResult.Invalid(BackupProblem.TooNew),
            service.read("""{"format": "quietgrid-backup", "version": 2}"""),
        )
    }

    @Test
    fun `summary counts what is in the backup`() = runBlocking {
        fillTables()
        val settings = SettingsRepository(phone.dataStore)
        settings.setFavorite(GameId.SUDOKU, true)
        settings.setFavorite(GameId.TAKUZU, true)
        MixRepository(phone.dataStore).saveMix(Mix("m", "Morning", emptyList()))
        put("badges_earned", """{"a":"2026-12-01","b":"2026-12-02","c":"2026-12-03"}""")

        val expected = BackupSummary(gamesPlayed = 2, journeyLevels = 1, badges = 3, favorites = 2, mixes = 1)
        assertEquals(expected, valid(service.export()).summary)
        assertEquals(expected, service.summaryOfThisPhone())
    }

    @Test
    fun `a failed database write leaves the phone as it was`() = runBlocking {
        fillTables()
        put("theme_mode", "DARK")
        val backup = valid(service.export()).backup
        val row = backup.journeyProgress.first()
        val broken = backup.copy(
            preferences = listOf(BackupPreference("theme_mode", "string", JsonPrimitive("LIGHT"))),
            journeyProgress = listOf(row, row),
        )

        assertFails { service.restore(broken) }

        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
        assertEquals(listOf(solvedRecord, lostRecord), phone.playRecords())
        assertEquals(listOf(clearedStop, openStop), phone.database.journeyProgressDao().allProgress())
    }
}
