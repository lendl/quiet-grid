package com.quietgrid.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.quietgrid.app.core.shouldAskForReview
import kotlinx.coroutines.flow.first

class ReviewAskRepository(
    private val dataStore: DataStore<Preferences>,
    private val historyStore: PlayHistoryStore,
) {
    private object Keys {
        val PLAY_SECONDS = longPreferencesKey("review_ask_play_seconds")
        val ASKED = booleanPreferencesKey("review_ask_shown")
    }

    suspend fun addPlaySeconds(seconds: Long) {
        val seed = startingSeconds()
        dataStore.edit { prefs -> prefs[Keys.PLAY_SECONDS] = (prefs[Keys.PLAY_SECONDS] ?: seed) + seconds }
    }

    suspend fun claimAsk(beQuiet: Boolean): Boolean {
        val seed = startingSeconds()
        var claimed = false
        dataStore.edit { prefs ->
            claimed = shouldAskForReview(prefs.playSeconds(seed), prefs[Keys.ASKED] ?: false, beQuiet)
            if (claimed) prefs[Keys.ASKED] = true
        }
        return claimed
    }

    private suspend fun startingSeconds(): Long {
        if (dataStore.data.first()[Keys.PLAY_SECONDS] != null) return 0L
        return historyStore.allRecords().first().sumOf { it.elapsedSeconds.toLong() }
    }

    private fun MutablePreferences.playSeconds(seed: Long): Long = this[Keys.PLAY_SECONDS] ?: seed
}
