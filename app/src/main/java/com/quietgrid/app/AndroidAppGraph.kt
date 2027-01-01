package com.quietgrid.app

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.quietgrid.app.core.StoreReview
import com.quietgrid.app.core.playStoreReview
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.data.quietGridDataStore
import com.quietgrid.app.data.quietGridDatabase
import com.quietgrid.app.notifications.DailyReminderScheduler
import com.quietgrid.app.platform.AndroidAppInfo
import com.quietgrid.app.platform.AndroidAppLanguage
import com.quietgrid.app.platform.AndroidBundledFiles
import com.quietgrid.app.platform.AndroidCrashRecorder
import com.quietgrid.app.platform.AndroidMotionSettings
import com.quietgrid.app.platform.AndroidShareSheet
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.platform.ProcessAppForeground
import com.quietgrid.app.platform.AndroidPictureShare
import com.quietgrid.app.platform.PictureShare
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.widget.QuickPlaySource
import com.quietgrid.app.widget.QuickPlayWidgetUpdater

class AndroidAppGraph(val appContext: Context) : AppGraph() {
    override val dataStore: DataStore<Preferences> by lazy { quietGridDataStore(appContext) }
    override val database: QuietGridDatabase by lazy { quietGridDatabase(appContext) }

    override val bundledFiles: BundledFiles by lazy { AndroidBundledFiles(appContext) }
    override val appLanguage: AppLanguage by lazy { AndroidAppLanguage(appContext) }
    override val motionSettings: MotionSettings by lazy { AndroidMotionSettings(appContext) }
    override val appInfo: AppInfo by lazy { AndroidAppInfo(appContext) }
    override val shareSheet: ShareSheet by lazy { AndroidShareSheet(appContext) }
    override val pictureShare: PictureShare by lazy { AndroidPictureShare(appContext) }
    override val appForeground: AppForeground by lazy { ProcessAppForeground() }
    override val crashRecorder: AndroidCrashRecorder by lazy { AndroidCrashRecorder(appContext, appInfo) }
    override val storeReview: StoreReview? = if (BuildConfig.PLAY_STORE_BUILD) playStoreReview else null

    val dailyReminderScheduler: DailyReminderScheduler by lazy {
        DailyReminderScheduler(appContext, settingsRepository, dailyRepository)
    }
    val quickPlaySource: QuickPlaySource by lazy {
        QuickPlaySource(sessionRepository, mixRepository, playHistoryRepository, settingsRepository)
    }
    val quickPlayWidgetUpdater: QuickPlayWidgetUpdater by lazy { QuickPlayWidgetUpdater(appContext, quickPlaySource) }

    override suspend fun afterDataReplaced() {
        quickPlayWidgetUpdater.refresh()
        dailyReminderScheduler.sync()
    }
}

val Context.appGraph: AndroidAppGraph
    get() = (applicationContext as QuietGridApplication).graph
