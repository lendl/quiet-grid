package com.quietgrid.app.games.arrowescape

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import org.junit.Test

class ArrowEscapeTryItTest {

    private val free = ARROW_ESCAPE_TRY_IT_STEP_PIECES[0]
    private val blocked = ARROW_ESCAPE_TRY_IT_STEP_PIECES[1]

    @Test
    fun `the walkthrough starts on the free arrow`() {
        assertEquals(free, arrowEscapeTryItCurrentStep(createArrowEscapeSession(ARROW_ESCAPE_TRY_IT_PUZZLE)))
    }

    @Test
    fun `tapping the blocked arrow first does not remove it`() {
        val result = assertNotNull(applyArrowEscapeAttempt(createArrowEscapeSession(ARROW_ESCAPE_TRY_IT_PUZZLE), blocked))

        assertFalse(result.removed)
    }

    @Test
    fun `clearing the free arrow then the other wins`() {
        val first = assertNotNull(applyArrowEscapeAttempt(createArrowEscapeSession(ARROW_ESCAPE_TRY_IT_PUZZLE), free))
        val second = assertNotNull(applyArrowEscapeAttempt(first.session, blocked))

        assertEquals(ArrowEscapeStatus.WON, second.session.status)
    }
}
