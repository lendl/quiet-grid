package com.quietgrid.app.storeart

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.quietgrid.app.AppGraph
import com.quietgrid.app.core.StoreReview
import com.quietgrid.app.core.appStoreReview
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.CrashRecorder
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.platform.PictureShare
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.session.AppForeground

class IosLookalikeGraph(base: AppGraph) : AppGraph() {
    override val dataStore: DataStore<Preferences> = base.dataStore
    override val database: QuietGridDatabase = base.database
    override val bundledFiles: BundledFiles = base.bundledFiles
    override val appLanguage: AppLanguage = base.appLanguage
    override val motionSettings: MotionSettings = base.motionSettings
    override val appInfo: AppInfo = base.appInfo
    override val shareSheet: ShareSheet = base.shareSheet
    override val pictureShare: PictureShare = base.pictureShare
    override val appForeground: AppForeground = base.appForeground
    override val crashRecorder: CrashRecorder = base.crashRecorder
    override val betaGamesOffered: Boolean = false
    override val storeReview: StoreReview? = appStoreReview
}
