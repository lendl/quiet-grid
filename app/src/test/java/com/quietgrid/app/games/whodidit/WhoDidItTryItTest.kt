package com.quietgrid.app.games.whodidit

import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class WhoDidItTryItTest {

    private fun markUntil(session: WhoDidItSession, step: WhoDidItTryItStep): WhoDidItSession {
        val (block, row, col) = step.cell
        var current = session
        while (current.blocks[block][row][col] != step.mark) {
            current = assertNotNull(applyWhoDidItTap(current, block, row, col, checkPicks = true)).session
        }
        return current
    }

    @Test
    fun `marking the clue square moves to the circle`() {
        val session = markUntil(createWhoDidItSession(WHO_DID_IT_TRY_IT_PUZZLE), WHO_DID_IT_TRY_IT_STEPS[0])

        assertEquals(WHO_DID_IT_TRY_IT_STEPS[1], whoDidItTryItCurrentStep(session))
    }

    @Test
    fun `following every step solves the case`() {
        val session = WHO_DID_IT_TRY_IT_STEPS.fold(createWhoDidItSession(WHO_DID_IT_TRY_IT_PUZZLE), ::markUntil)

        assertEquals(WhoDidItStatus.WON, session.status)
        assertNull(whoDidItTryItCurrentStep(session))
    }
}
