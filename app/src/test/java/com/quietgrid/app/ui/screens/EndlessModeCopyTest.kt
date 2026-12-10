package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.GameId
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_endless_label
import com.quietgrid.shared.resources.blockfill_multiplier_value
import com.quietgrid.shared.resources.completion_best_tile
import com.quietgrid.shared.resources.game2048_endless_label
import com.quietgrid.shared.resources.minesweeper_endless_label
import com.quietgrid.shared.resources.minesweeper_endless_stats_best_ring
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Assert.assertEquals
import org.junit.Test

class EndlessModeCopyTest {

    @Test
    fun `block fill has its endless row`() {
        val copy = endlessModeCopyFor(GameId.BLOCKFILL)!!
        assertEquals(Res.string.blockfill_endless_label, copy.label)
        assertEquals(Res.string.blockfill_multiplier_value, copy.bestLevelFormat)
    }

    @Test
    fun `minesweeper has its endless row`() {
        val copy = endlessModeCopyFor(GameId.MINESWEEPER)!!
        assertEquals(Res.string.minesweeper_endless_label, copy.label)
        assertEquals(Res.string.minesweeper_endless_stats_best_ring, copy.statsBestLevel)
        assertNull(copy.bestLevelFormat)
    }

    @Test
    fun `2048 has its endless row with best tile as level`() {
        val copy = assertNotNull(endlessModeCopyFor(GameId.GAME_2048))
        assertEquals(Res.string.game2048_endless_label, copy.label)
        assertEquals(Res.string.completion_best_tile, copy.statsBestLevel)
        assertNull(copy.bestLevelFormat)
    }

    @Test
    fun `other games have no endless row`() {
        for (gameId in GameId.entries - GameId.BLOCKFILL - GameId.MINESWEEPER - GameId.GAME_2048) {
            assertNull(endlessModeCopyFor(gameId))
        }
    }
}
