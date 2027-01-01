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
class YourDataViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var phone: BackupTestPhone
    private lateinit var viewModel: YourDataViewModel
    private var restores = 0

    @Before
    fun setUp() {
        phone = BackupTestPhone(folder.root)
        viewModel = YourDataViewModel(phone.service, afterDataReplaced = { restores++ })
    }

    @After
    fun tearDown() {
        phone.close()
    }

    private class TextSource(private val text: String?) : BackupSource {
        override suspend fun fileName() = "backup.json"
        override suspend fun readText() = text
    }

    private suspend fun settled(): YourDataState =
        viewModel.state.first { it !is YourDataState.Working }

    private suspend fun setTheme(name: String) {
        phone.dataStore.edit { it[stringPreferencesKey("theme_mode")] = name }
    }

    @Test
    fun `export reports saved after the file was written`() = runBlocking {
        viewModel.export { true }

        assertEquals(YourDataState.Done(DataResult.SAVED), settled())
    }

    @Test
    fun `cancelled export shows no message`() = runBlocking {
        viewModel.export { false }

        assertEquals(YourDataState.Overview, settled())
    }

    @Test
    fun `failed write reports that the export failed`() = runBlocking {
        viewModel.export { throw IOException("disk full") }

        assertEquals(YourDataState.Failed(DataFailure.EXPORT_FAILED), settled())
    }

    @Test
    fun `file that is too big is not a backup`() = runBlocking {
        viewModel.open(TextSource(null))

        assertEquals(YourDataState.Failed(DataFailure.NOT_A_BACKUP), settled())
    }

    @Test
    fun `opening a backup changes nothing before Replace`() = runBlocking {
        val backup = phone.service.export()
        setTheme("DARK")

        viewModel.open(TextSource(backup))

        val confirm = assertIs<YourDataState.ConfirmImport>(settled())
        assertEquals("backup.json", confirm.fileName)
        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
    }

    @Test
    fun `cancel returns to the overview without restoring`() = runBlocking {
        viewModel.open(TextSource(phone.service.export()))
        settled()

        viewModel.close()

        assertEquals(YourDataState.Overview, viewModel.state.value)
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

        assertEquals(YourDataState.Done(DataResult.IMPORTED), settled())
        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
        assertEquals(1, restores)
    }

    @Test
    fun `replace reports a changed language`() = runBlocking {
        phone.language.setLanguage("nl")
        val backup = phone.service.export()
        phone.language.setLanguage("")
        viewModel.open(TextSource(backup))
        settled()

        viewModel.replace()

        assertEquals(YourDataState.Done(DataResult.IMPORTED, languageChanged = true), settled())
    }

    @Test
    fun `clear empties the phone and reports it`() = runBlocking {
        setTheme("DARK")
        viewModel.askToClear()

        viewModel.clear()

        assertEquals(YourDataState.Done(DataResult.CLEARED), settled())
        assertEquals(emptyMap(), phone.preferences())
        assertEquals(1, restores)
    }

    @Test
    fun `asking to clear changes nothing yet`() = runBlocking {
        setTheme("DARK")

        viewModel.askToClear()

        assertEquals(YourDataState.ConfirmClear, viewModel.state.value)
        assertEquals(mapOf<String, Any>("theme_mode" to "DARK"), phone.preferences())
    }
}
