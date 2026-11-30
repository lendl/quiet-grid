package com.quietgrid.app.notifications

import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.daily.DailyPools
import com.quietgrid.app.core.daily.PlannedReminder
import com.quietgrid.app.core.daily.REMINDER_DAYS_AHEAD
import com.quietgrid.app.core.daily.dailyEligibleGames
import com.quietgrid.app.core.daily.gamesNeedingReminder
import com.quietgrid.app.core.daily.plannedReminders
import com.quietgrid.app.core.isHalloween
import com.quietgrid.app.data.DailyRepository
import com.quietgrid.app.data.PlayHistoryRepository
import com.quietgrid.app.data.SessionRepository
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.daily_reminder_text
import com.quietgrid.shared.resources.daily_reminder_text_halloween
import com.quietgrid.shared.resources.daily_reminder_title
import com.quietgrid.shared.resources.daily_reminder_title_halloween
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSDateComponents
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.time.Clock

private const val IDENTIFIER_PREFIX = "daily-reminder-"
private const val DEBOUNCE_MILLIS = 500L

internal fun isDailyReminderIdentifier(identifier: String): Boolean = identifier.startsWith(IDENTIFIER_PREFIX)

class IosDailyReminderScheduler(
    private val settings: SettingsRepository,
    private val daily: DailyRepository,
    private val history: PlayHistoryRepository,
    private val sessions: SessionRepository,
    private val files: BundledFiles,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val foregroundTicks = MutableStateFlow(0)
    private var started = false
    private var lastPlan: List<PlannedReminder>? = null
    private var lastTick = -1

    @OptIn(FlowPreview::class)
    fun start() {
        if (started) return
        started = true
        NSNotificationCenter.defaultCenter.addObserverForName(
            UIApplicationDidBecomeActiveNotification,
            null,
            NSOperationQueue.mainQueue,
        ) { foregroundTicks.value += 1 }
        scope.launch {
            combine(
                settings.settings,
                daily.subscriptions,
                history.allRecords(),
                sessions.activeSession,
                foregroundTicks,
            ) { _, _, _, _, _ -> }
                .debounce(DEBOUNCE_MILLIS)
                .collectLatest {
                    try {
                        replan()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                    }
                }
        }
    }

    private suspend fun replan() {
        val current = settings.settings.first()
        val subscriptions = daily.subscriptions.first()
        val planned = if (!current.dailyReminderEnabled || subscriptions.isEmpty()) {
            emptyList()
        } else {
            val eligible = dailyEligibleGames()
            val poolSizes = eligible.associateWith { DailyPools.poolSizes(files, it, current.puzzleLanguage) }
            val records = history.allRecords().first()
            val envelope = sessions.activeSession.first()
            plannedReminders(
                now = Clock.System.now(),
                zone = TimeZone.currentSystemDefault(),
                time = current.dailyReminderTime,
                days = REMINDER_DAYS_AHEAD,
                gamesOn = { date -> gamesNeedingReminder(subscriptions, eligible, poolSizes, records, envelope, date) },
                halloweenOn = { date -> current.seasonalTouchesEnabled && isHalloween(date) },
            )
        }
        val tick = foregroundTicks.value
        if (planned == lastPlan && tick == lastTick) return
        val requests = planned.map { buildRequest(it) }
        val center = UNUserNotificationCenter.currentNotificationCenter()
        removePendingReminders(center)
        requests.forEach { center.addNotificationRequest(it, withCompletionHandler = null) }
        lastPlan = planned
        lastTick = tick
    }

    private suspend fun removePendingReminders(center: UNUserNotificationCenter) {
        val identifiers = suspendCancellableCoroutine { continuation ->
            center.getPendingNotificationRequestsWithCompletionHandler { requests ->
                val ids = requests.orEmpty().mapNotNull { (it as? UNNotificationRequest)?.identifier }
                continuation.resume(ids.filter(::isDailyReminderIdentifier))
            }
        }
        if (identifiers.isNotEmpty()) center.removePendingNotificationRequestsWithIdentifiers(identifiers)
    }

    private suspend fun buildRequest(reminder: PlannedReminder): UNNotificationRequest {
        val titles = reminder.games.map { getString(GameCatalog.get(it).titleRes) }.joinToString(", ")
        val content = UNMutableNotificationContent()
        if (reminder.halloween) {
            content.setTitle(getString(Res.string.daily_reminder_title_halloween))
            content.setBody(getString(Res.string.daily_reminder_text_halloween, titles))
        } else {
            content.setTitle(getString(Res.string.daily_reminder_title))
            content.setBody(getString(Res.string.daily_reminder_text, titles))
        }
        content.setSound(UNNotificationSound.defaultSound)
        val components = NSDateComponents()
        components.year = reminder.fireAt.year.toLong()
        components.month = (reminder.fireAt.month.ordinal + 1).toLong()
        components.day = reminder.fireAt.day.toLong()
        components.hour = reminder.fireAt.hour.toLong()
        components.minute = reminder.fireAt.minute.toLong()
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
        return UNNotificationRequest.requestWithIdentifier("$IDENTIFIER_PREFIX${reminder.fireAt.date}", content, trigger)
    }
}
