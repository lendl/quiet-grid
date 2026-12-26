package com.quietgrid.cli.journey

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.journey.JourneyFile
import com.quietgrid.engine.journey.gridTransformById
import java.io.File
import kotlin.math.abs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

internal val SLOW_REPLAY_TRACKS = listOf("starbattle", "killersudoku")

internal fun readCommittedJourney(game: String): JourneyFile =
    Json.decodeFromString(JourneyFile.serializer(), File("$ASSETS_DIR/journey_$game.json").readText())

internal fun assertReplayTransformsHold(game: String) {
    val scale = readJourneyScales(DEFAULT_JOURNEY_SCALES).getValue(journeyBank(game).scale).scale
    val check = replayTransformCheck(game, ASSETS_DIR, scale)
    readCommittedJourney(game).chapters.flatMap { it.stops }.parallelStream().forEach { stop ->
        val ownRating = assertNotNull(check(stop.puzzleId, GridTransform.IDENTITY), "$game ${stop.puzzleId} unsolvable")
        stop.replayTransforms.forEach { id ->
            val name = "$game ${stop.puzzleId} transform $id"
            val rating = assertNotNull(check(stop.puzzleId, gridTransformById(id)), "$name unsolvable")
            assertTrue(abs(rating - ownRating) <= ownRating * 0.05, "$name rated $rating vs $ownRating")
        }
    }
}
