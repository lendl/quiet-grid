package com.quietgrid.app.ui.journey

import com.quietgrid.app.platform.BundledFiles
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.journey.JourneyMilestone
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.core.journey.loadJourneyFile
import com.quietgrid.app.data.JourneyProgressStore
import com.quietgrid.app.data.PlayHistoryStore
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.data.journeyTrack
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class JourneyState(val rows: List<JourneyStopRow>, val summary: JourneySummary, val mastered: Boolean = false)

class JourneyViewModel(
    private val files: BundledFiles,
    private val store: JourneyProgressStore,
    private val history: PlayHistoryStore,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val pendingByGame = mutableMapOf<GameId, List<JourneyMilestone>>()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun state(gameId: GameId): Flow<JourneyState?> = settings.journeyTrack(gameId).flatMapLatest { track ->
        flow {
            val file = loadJourneyFile(files, track)
            if (file == null) {
                emit(null)
                return@flow
            }
            emitAll(
                combine(store.progressFor(gameId), store.isMastered(gameId)) { progress, mastered ->
                    JourneyState(journeyRows(file, progress), journeySummary(file, progress), mastered)
                },
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun activeJourney(enabledGameIds: Set<GameId>): Flow<ActiveJourney?> = history.journeyGameKeysByRecency()
        .map { keys -> journeyCandidates(keys, enabledGameIds) }
        .distinctUntilChanged()
        .flatMapLatest { candidates ->
            if (candidates.isEmpty()) {
                flowOf(null)
            } else {
                combine(candidates.map { gameId -> state(gameId).map { gameId to it?.summary } }) { firstActiveJourney(it.asList()) }
            }
        }
        .distinctUntilChanged()

    suspend fun pendingMilestones(gameId: GameId): List<JourneyMilestone> =
        pendingByGame[gameId] ?: store.pendingMilestones(gameId).also { pendingByGame[gameId] = it }

    fun markShown(gameId: GameId, milestones: List<JourneyMilestone>) {
        viewModelScope.launch { milestones.forEach { store.markShown(gameId, it) } }
    }

    suspend fun playSecondsByStop(gameId: GameId): Map<String, Int> = journeySecondsByStop(history.recordsFor(gameId).first())

    suspend fun playTarget(gameId: GameId, stopId: String): Pair<Difficulty, JourneyRequest>? =
        state(gameId).first()?.rows?.firstOrNull { it.stop.puzzleId == stopId }
            ?.let { Difficulty.fromKey(it.stop.difficulty) to journeyRequestFor(it) }

    fun skip(gameId: GameId, stopId: String) {
        viewModelScope.launch { store.skip(gameId, stopId) }
    }
}

@Composable
fun journeyViewModel(): JourneyViewModel = appViewModel { graph ->
    JourneyViewModel(graph.bundledFiles, graph.journeyProgressRepository, graph.playHistoryRepository, graph.settingsRepository)
}
