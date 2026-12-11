package com.quietgrid.app.games.circuit

import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import org.junit.Test

class CircuitTryItTest {

    private fun rotate(session: CircuitSession, cell: Int): CircuitSession =
        assertIs<CircuitTapOutcome.Changed>(applyCircuitRotate(session, cell)).session

    @Test
    fun `the walkthrough starts on the corner tile`() {
        assertEquals(CIRCUIT_TRY_IT_STEP_CELLS[0], circuitTryItCurrentStep(createCircuitSession(CIRCUIT_TRY_IT_PUZZLE)))
    }

    @Test
    fun `one turn of the corner moves to the last tile`() {
        val session = rotate(createCircuitSession(CIRCUIT_TRY_IT_PUZZLE), CIRCUIT_TRY_IT_STEP_CELLS[0])

        assertEquals(CIRCUIT_TRY_IT_STEP_CELLS[1], circuitTryItCurrentStep(session))
    }

    @Test
    fun `one turn of each step tile solves the circuit`() {
        val session = CIRCUIT_TRY_IT_STEP_CELLS.fold(createCircuitSession(CIRCUIT_TRY_IT_PUZZLE), ::rotate)

        assertEquals(CircuitStatus.WON, session.status)
        assertNull(circuitTryItCurrentStep(session))
    }
}
