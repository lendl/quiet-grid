package com.quietgrid.app.games.blockescape

import com.quietgrid.engine.blockescape.BLOCKESCAPE_KEY_BLOCK
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class BlockEscapeTryItTest {

    @Test
    fun `the walkthrough starts by moving the blocker`() {
        val step = assertNotNull(blockEscapeTryItCurrentStep(createBlockEscapeSession(BLOCK_ESCAPE_TRY_IT_PUZZLE)))

        assertEquals(1, step.block)
    }

    @Test
    fun `moving the blocker opens the way for the key block`() {
        val start = createBlockEscapeSession(BLOCK_ESCAPE_TRY_IT_PUZZLE)
        val cleared = assertNotNull(applyBlockEscapeSlide(start, assertNotNull(blockEscapeTryItCurrentStep(start))))

        assertEquals(BLOCKESCAPE_KEY_BLOCK, blockEscapeTryItCurrentStep(cleared)?.block)
    }

    @Test
    fun `following both steps frees the key block`() {
        var session = createBlockEscapeSession(BLOCK_ESCAPE_TRY_IT_PUZZLE)
        repeat(2) { session = assertNotNull(applyBlockEscapeSlide(session, assertNotNull(blockEscapeTryItCurrentStep(session)))) }

        assertEquals(BlockEscapeStatus.WON, session.status)
        assertNull(blockEscapeTryItCurrentStep(session))
    }
}
