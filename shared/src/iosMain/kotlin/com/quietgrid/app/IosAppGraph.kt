package com.quietgrid.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.quietgrid.app.core.StoreReview
import com.quietgrid.app.core.appStoreReview
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.data.quietGridDataStore
import com.quietgrid.app.data.quietGridDatabase
import com.quietgrid.app.notifications.IosDailyReminderScheduler
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.IosAppForeground
import com.quietgrid.app.platform.IosAppInfo
import com.quietgrid.app.platform.IosAppLanguage
import com.quietgrid.app.platform.IosBundledFiles
import com.quietgrid.app.platform.IosCrashRecorder
import com.quietgrid.app.platform.IosMotionSettings
import com.quietgrid.app.platform.IosPictureShare
import com.quietgrid.app.platform.IosShareSheet
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.platform.PictureShare
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.session.AppForeground
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class IosAppGraph : AppGraph() {
    override val dataStore: DataStore<Preferences> by lazy { quietGridDataStore() }
    override val database: QuietGridDatabase by lazy { quietGridDatabase() }
    override val bundledFiles: BundledFiles by lazy { IosBundledFiles() }
    override val appLanguage: AppLanguage by lazy { IosAppLanguage() }
    override val motionSettings: MotionSettings by lazy { IosMotionSettings() }
    override val appInfo: AppInfo by lazy { IosAppInfo() }
    override val shareSheet: ShareSheet by lazy { IosShareSheet() }
    override val pictureShare: PictureShare by lazy { IosPictureShare() }
    override val betaGamesOffered: Boolean = false
    override val storeReview: StoreReview? = appStoreReview
    override val appForeground: AppForeground = IosAppForeground()
    val launchRequests: MutableStateFlow<LaunchRequest?> = MutableStateFlow(null)
    private val uiGenerationState = MutableStateFlow(0)
    val uiGeneration: StateFlow<Int> = uiGenerationState
    fun rebuildUi() {
        uiGenerationState.update { it + 1 }
    }
    val dailyReminderScheduler: IosDailyReminderScheduler by lazy {
        IosDailyReminderScheduler(settingsRepository, dailyRepository, playHistoryRepository, sessionRepository, bundledFiles)
    }
    override val crashRecorder: IosCrashRecorder = IosCrashRecorder(appInfo).also { it.install() }
}
