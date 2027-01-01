package com.quietgrid.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quietgrid.app.core.StoreReview
import com.quietgrid.app.core.playStoreReview
import com.quietgrid.app.data.BadgeRepository
import com.quietgrid.app.data.DailyRepository
import com.quietgrid.app.data.GamePreferencesRepository
import com.quietgrid.app.data.JourneyProgressDao
import com.quietgrid.app.data.JourneyProgressRepository
import com.quietgrid.app.data.MixRepository
import com.quietgrid.app.data.PlayHistoryDao
import com.quietgrid.app.data.PlayHistoryRepository
import com.quietgrid.app.data.QuietGridDatabase
import com.quietgrid.app.data.QuietTipsRepository
import com.quietgrid.app.data.ReviewAskRepository
import com.quietgrid.app.data.SessionRepository
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.data.StatsRepository
import com.quietgrid.app.data.ThemePreferencesRepository
import com.quietgrid.app.data.backup.BackupService
import com.quietgrid.app.platform.AppInfo
import com.quietgrid.app.platform.AppLanguage
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.CrashRecorder
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.platform.PictureShare
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.session.AppForeground

abstract class AppGraph {
    abstract val dataStore: DataStore<Preferences>
    abstract val database: QuietGridDatabase
    abstract val bundledFiles: BundledFiles
    abstract val appLanguage: AppLanguage
    abstract val motionSettings: MotionSettings
    abstract val appInfo: AppInfo
    abstract val shareSheet: ShareSheet
    abstract val pictureShare: PictureShare
    abstract val appForeground: AppForeground
    abstract val crashRecorder: CrashRecorder
    open val betaGamesOffered: Boolean = true
    open val storeReview: StoreReview? = playStoreReview

    val playHistoryDao: PlayHistoryDao by lazy { database.playHistoryDao() }
    val journeyProgressDao: JourneyProgressDao by lazy { database.journeyProgressDao() }

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(dataStore, betaGamesOffered) }
    val sessionRepository: SessionRepository by lazy { SessionRepository(dataStore) }
    val playHistoryRepository: PlayHistoryRepository by lazy { PlayHistoryRepository(dataStore, playHistoryDao) }
    val statsRepository: StatsRepository by lazy { StatsRepository(dataStore, playHistoryRepository) }
    val mixRepository: MixRepository by lazy { MixRepository(dataStore) }
    val dailyRepository: DailyRepository by lazy { DailyRepository(dataStore) }
    val themePreferencesRepository: ThemePreferencesRepository by lazy { ThemePreferencesRepository(dataStore) }
    val gamePreferencesRepository: GamePreferencesRepository by lazy { GamePreferencesRepository(dataStore) }
    val quietTipsRepository: QuietTipsRepository by lazy { QuietTipsRepository(dataStore) }
    val reviewAskRepository: ReviewAskRepository by lazy { ReviewAskRepository(dataStore, playHistoryRepository) }
    val journeyProgressRepository: JourneyProgressRepository by lazy {
        JourneyProgressRepository(bundledFiles, journeyProgressDao, playHistoryRepository, settingsRepository)
    }
    val badgeRepository: BadgeRepository by lazy {
        BadgeRepository(bundledFiles, dataStore, playHistoryRepository, journeyProgressRepository, mixRepository, settingsRepository)
    }
    val backupService: BackupService by lazy {
        BackupService(dataStore, database, appInfo, appLanguage, playHistoryRepository::migrateLegacyHistory)
    }

    open suspend fun afterDataReplaced() = Unit
}

val LocalAppGraph: ProvidableCompositionLocal<AppGraph> = staticCompositionLocalOf {
    error("LocalAppGraph is not provided; wrap the content in CompositionLocalProvider(LocalAppGraph provides appGraph)")
}

@Composable
inline fun <reified VM : ViewModel> appViewModel(noinline create: CreationExtras.(AppGraph) -> VM): VM {
    val graph = LocalAppGraph.current
    return viewModel { create(graph) }
}
