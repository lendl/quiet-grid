package com.quietgrid.app.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlinx.datetime.LocalTime

class SettingsRepositoryTest {

    @Test
    fun `daily reminder defaults to enabled at nine with permission not asked`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        val settings = repository.settings.first()

        assertTrue(settings.dailyReminderEnabled)
        assertEquals(LocalTime(9, 0), settings.dailyReminderTime)
        assertFalse(settings.dailyReminderPermissionAsked)
    }

    @Test
    fun `daily reminder settings persist`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setDailyReminderEnabled(false)
        repository.setDailyReminderTime(LocalTime(20, 45))
        repository.markDailyReminderPermissionAsked()

        val settings = repository.settings.first()
        assertFalse(settings.dailyReminderEnabled)
        assertEquals(LocalTime(20, 45), settings.dailyReminderTime)
        assertTrue(settings.dailyReminderPermissionAsked)
    }

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `settings default to system theme, timer shown, beta games disabled`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        val settings = repository.settings.first()

        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertTrue(settings.showTimerInPlay)
        assertFalse(settings.betaGamesEnabled)
    }

    @Test
    fun `setThemeMode persists the chosen mode`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setThemeMode(ThemeMode.PENCIL)

        assertEquals(ThemeMode.PENCIL, repository.settings.first().themeMode)
    }

    @Test
    fun `setShowTimerInPlay persists false`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setShowTimerInPlay(false)

        assertFalse(repository.settings.first().showTimerInPlay)
    }

    @Test
    fun `play defaults persist through the shared setter`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        GameToggle.entries.forEach { repository.setPlayDefault(it, false) }

        val settings = repository.settings.first()
        GameToggle.entries.forEach { assertFalse(it.name, settings.toggleDefault(it)) }
    }

    @Test
    fun `hints and rotation defaults persist`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setShowHintsInPlay(false)
        repository.setScreenRotation(ScreenRotation.PORTRAIT)

        val settings = repository.settings.first()
        assertFalse(settings.showHintsInPlay)
        assertEquals(ScreenRotation.PORTRAIT, settings.screenRotation)
    }

    @Test
    fun `setBetaGamesEnabled persists true`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setBetaGamesEnabled(true)

        assertTrue(repository.settings.first().betaGamesEnabled)
    }

    @Test
    fun `beta games stay off when not offered even if stored on`() = runTest {
        val dataStore = newDataStore(backgroundScope)
        SettingsRepository(dataStore).setBetaGamesEnabled(true)

        val settings = SettingsRepository(dataStore, betaGamesOffered = false).settings.first()

        assertFalse("beta games must read off when the platform does not offer them", settings.betaGamesEnabled)
    }

    @Test
    fun `settings default to haptics disabled`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        assertFalse(repository.settings.first().hapticsEnabled)
    }

    @Test
    fun `setHapticsEnabled persists true`() = runTest {
        val repository = SettingsRepository(newDataStore(backgroundScope))

        repository.setHapticsEnabled(true)

        assertTrue(repository.settings.first().hapticsEnabled)
    }

    private fun newDataStore(scope: CoroutineScope) = preferencesDataStoreForTest(
        scope = scope,
        produceFile = { tempFolder.newFile("settings.preferences_pb") },
    )
}
