package com.quietgrid.app.ui.screens

import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.completion_play_again
import com.quietgrid.shared.resources.mix_next_puzzle
import org.junit.Assert.assertEquals
import org.junit.Test

class MixAwareButtonsTest {

    @Test
    fun `returns the default label when no mix is active`() {
        assertEquals(Res.string.completion_play_again, mixAwarePrimaryLabel(isMixActive = false, defaultLabelRes = Res.string.completion_play_again))
    }

    @Test
    fun `returns the shared next-puzzle label when a mix is active`() {
        assertEquals(Res.string.mix_next_puzzle, mixAwarePrimaryLabel(isMixActive = true, defaultLabelRes = Res.string.completion_play_again))
    }
}
