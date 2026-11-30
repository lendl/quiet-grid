package com.quietgrid.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.data.quietGridDataStore
import com.quietgrid.app.data.quietGridDatabase
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.IosAppInfo
import com.quietgrid.app.platform.IosAppLanguage
import com.quietgrid.app.platform.IosBundledFiles
import com.quietgrid.app.platform.IosCrashRecorder
import com.quietgrid.app.platform.IosMotionSettings
import com.quietgrid.app.platform.IosShareSheet
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.session.AppForeground

class IosAppGraph : AppGraph() {
    override val dataStore: DataStore<Preferences> by lazy { quietGridDataStore() }
    override val database: QuietGridDatabase by lazy { quietGridDatabase() }
    override val bundledFiles: BundledFiles by lazy { IosBundledFiles() }
    override val appLanguage: AppLanguage by lazy { IosAppLanguage() }
    override val motionSettings: MotionSettings by lazy { IosMotionSettings() }
    override val appInfo: AppInfo by lazy { IosAppInfo() }
    override val shareSheet: ShareSheet by lazy { IosShareSheet() }
    override val appForeground: AppForeground = AppForeground { true }
    override val crashRecorder: IosCrashRecorder = IosCrashRecorder(appInfo).also { it.install() }
}
