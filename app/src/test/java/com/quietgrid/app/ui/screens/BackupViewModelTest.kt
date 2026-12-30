package com.quietgrid.app.ui.screens

import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.data.backup.BackupTestPhone
import com.quietgrid.app.platform.BackupSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.IOException
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertIs

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class BackupViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var phone: BackupTestPhone
    private lateinit var viewModel: BackupViewModel
    private var restores = 0

    @Before
    fun setUp() {
        phone = BackupTestPhone(folder.root)
        viewModel = BackupViewModel(phone.service, afterRestore = { restores++ })
    }

    @After
    fun tearDown() {
        phone.close()
    }

    private class TextSource(private val text: String?) : BackupSource {
        override suspend fun fileName() = "backup.json"
        override suspend fun readText() = text
    }

    private suspend fun settled(): BackupState =
        viewModel.state.first { it !is BackupState.Working && !(it is BackupState.Confirm && it.replacing) }

    private suspend fun setTheme(name: String) {
        phone.dataStore.edit { it[stringPreferencesKey("theme_mode")] = name }
    }

    @Test
    fun `export reports saved after the file was written`() = runBlocking {
        viewModel.export { true }

        assertEquals(BackupState.Done(BackupMessage.SAVED), settled())
    }

    @Test
    fun `cancelled export shows no message`() = runBlocking {
        viewModel.export { false }

        assertEquals(BackupState.Idle, settled())
    }

    @Test
    fun `failed write reports that the export failed`() = runBlocking {
        viewModel.export { throw IOException("disk full") }

        assertEquals(BackupState.Failed(BackupFailure.EXPORT_FAILED), settled())
    }

    @Test
    fun `file that is too big is not a backup`() = runBlocking {
        viewModel.open(TextSource(null))

        assertEquals(BackupState.Failed(BackupFailure.NOT_A_BACKUP), settled())
    }

    @Test
    fun `opening a backup changes nothing before Replace`() = runBlocking {
        val backup = phone.service.export()
        setTheme("DARK")

        viewModel.open(TextSource(backup))

        val confirm = assertIs<BackupState.Confirm>(settled())
        assertEquals("backup.json", confirm.fileName)
        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
    }

    @Test
    fun `cancel closes the dialog without restoring`() = runBlocking {
        viewModel.open(TextSource(phone.service.export()))
        settled()

        viewModel.cancelImport()

        assertEquals(BackupState.Idle, viewModel.state.value)
        assertEquals(0, restores)
    }

    @Test
    fun `replace restores the backup`() = runBlocking {
        setTheme("DARK")
        val backup = phone.service.export()
        setTheme("LIGHT")
        viewModel.open(TextSource(backup))
        settled()

        viewModel.replace()

        assertEquals(BackupState.Done(BackupMessage.IMPORTED), settled())
        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
        assertEquals(1, restores)
    }
}
