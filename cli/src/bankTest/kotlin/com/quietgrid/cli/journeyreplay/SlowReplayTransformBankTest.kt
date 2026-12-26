package com.quietgrid.cli.journeyreplay

import com.quietgrid.cli.journey.SLOW_REPLAY_TRACKS
import com.quietgrid.cli.journey.assertReplayTransformsHold
import org.junit.Test

class SlowReplayTransformBankTest {
    @Test
    fun `every listed replay transform of the slow tracks keeps the stop solvable and within five percent`() {
        SLOW_REPLAY_TRACKS.forEach { assertReplayTransformsHold(it) }
    }
}
