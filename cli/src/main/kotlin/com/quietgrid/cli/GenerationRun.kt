package com.quietgrid.cli

import kotlinx.serialization.KSerializer
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

const val DEFAULT_SAVE_INTERVAL_SECONDS = 30L
private const val HEARTBEAT_MILLIS = 60_000L
private const val TICK_SECONDS = 5L
private val clockFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

class GenerationRun<T>(
    private val label: String,
    private val target: Int,
    private val bankPath: String,
    private val serializer: KSerializer<T>,
    private val maxAttempts: Int? = null,
    private val state: GenerationState? = null,
    private val saveIntervalSeconds: Long = DEFAULT_SAVE_INTERVAL_SECONDS,
    private val stallMillis: Long? = null,
    private val clock: () -> Long = System::currentTimeMillis,
    private val log: (String) -> Unit = ::println,
    private val dedupeKey: (T) -> String,
) {
    private val startedAt = clock()
    private val knownKeys = readPuzzleEntries(bankPath, serializer).mapTo(HashSet(), dedupeKey)
    private val unsaved = mutableListOf<T>()
    private val rejections = mutableMapOf<String, Int>()
    private var saved = 0
    private var lastSavedAt = startedAt
    private var lastLoggedAt = startedAt
    private var lastFoundAt: Long? = null
    private var finished = false
    private var stalled = false

    @get:Synchronized
    var attempts = 0
        private set

    @get:Synchronized
    var found = 0
        private set

    init {
        val cap = maxAttempts?.let { ", at most $it attempts" }.orEmpty()
        val saving = if (saveIntervalSeconds <= 0) "after every puzzle" else "every ${saveIntervalSeconds}s"
        val stopping = stallMillis?.let { ", stopping after ${formatDuration(it)} without a new puzzle" }.orEmpty()
        say(startedAt, "generating $target into $bankPath$cap, saving $saving$stopping")
    }

    @Synchronized
    fun nextAttempt(): Boolean {
        if (finished || stalled || found >= target || (maxAttempts != null && attempts >= maxAttempts)) return false
        if (stallMillis != null && clock() - (lastFoundAt ?: startedAt) >= stallMillis) {
            stalled = true
            return false
        }
        attempts++
        return true
    }

    @Synchronized
    fun countAttempt() {
        attempts++
    }

    @Synchronized
    fun reject(reason: String) {
        rejections.merge(reason, 1, Int::plus)
    }

    @Synchronized
    fun claim(key: String): Boolean {
        val tried = checkNotNull(state) { "claim needs a GenerationState" }
        if (tried.hasTried(key)) {
            reject("already tried")
            return false
        }
        tried.recordTried(key, "valid")
        return true
    }

    @Synchronized
    fun accept(entry: T, detail: String = ""): Boolean {
        if (finished || found >= target) return false
        if (!knownKeys.add(dedupeKey(entry))) {
            reject("already in bank")
            return false
        }
        val now = clock()
        found++
        lastFoundAt = now
        unsaved += entry
        val savedNote = if (saveIfDue(now)) ", saved" else ""
        val detailNote = if (detail.isEmpty()) "" else " $detail"
        say(now, "$found/$target$detailNote at attempt $attempts, ${formatDuration(now - startedAt)}${timeLeft(now)}$savedNote")
        return true
    }

    @Synchronized
    fun tick() {
        if (finished) return
        val now = clock()
        val pending = unsaved.size
        if (saveIfDue(now)) say(now, "saved $pending to bank, $saved so far")
        if (now - lastLoggedAt >= HEARTBEAT_MILLIS) say(now, status(now))
    }

    @Synchronized
    fun finish(): Int {
        if (finished) return found
        finished = true
        val now = clock()
        if (unsaved.isNotEmpty()) save(now) else state?.save()
        val capNote = when {
            stalled && stallMillis != null -> " (stopped: no new puzzle for ${formatDuration(stallMillis)})"
            found < target && maxAttempts != null && attempts >= maxAttempts -> " (attempt cap reached)"
            else -> ""
        }
        say(now, "Generated $found/$target puzzles in ${formatDuration(now - startedAt)} over $attempts attempts$capNote into $bankPath")
        if (rejections.isNotEmpty()) say(now, "rejected: ${rejectionSummary()}")
        return found
    }

    fun execute(block: GenerationRun<T>.() -> Unit): Int {
        val ticker = Executors.newSingleThreadScheduledExecutor { Thread(it, "generation-ticker").apply { isDaemon = true } }
        ticker.scheduleAtFixedRate(::tick, TICK_SECONDS, TICK_SECONDS, TimeUnit.SECONDS)
        try {
            block()
        } finally {
            ticker.shutdownNow()
            finish()
        }
        return found
    }

    private fun saveIfDue(now: Long): Boolean {
        if (unsaved.isEmpty() || now - lastSavedAt < saveIntervalSeconds * 1000) return false
        save(now)
        return true
    }

    private fun save(now: Long) {
        appendPuzzleEntries(bankPath, unsaved.toList(), serializer, dedupeKey)
        state?.save()
        saved += unsaved.size
        unsaved.clear()
        lastSavedAt = now
    }

    private fun status(now: Long): String {
        val last = lastFoundAt?.let { "last puzzle ${formatDuration(now - it)} ago" } ?: "no puzzle yet"
        val rejected = if (rejections.isEmpty()) "" else "; rejected: ${rejectionSummary()}"
        return "$found/$target at attempt $attempts, ${formatDuration(now - startedAt)}, $last$rejected"
    }

    private fun timeLeft(now: Long): String {
        if (found >= target) return ""
        return ", about ${formatDuration((now - startedAt) / found * (target - found))} left"
    }

    private fun rejectionSummary(): String =
        rejections.entries.sortedByDescending { it.value }.joinToString { "${it.key} ${it.value}" }

    private fun say(now: Long, message: String) {
        lastLoggedAt = now
        log("${LocalTime.ofInstant(Instant.ofEpochMilli(now), ZoneId.systemDefault()).format(clockFormat)} $label: $message")
    }
}

private fun formatDuration(millis: Long): String {
    val seconds = millis / 1000
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "%dm%02ds".format(seconds / 60, seconds % 60)
        else -> "%dh%02dm".format(seconds / 3600, seconds % 3600 / 60)
    }
}
