package com.quietgrid.app.games.hashi

import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import org.junit.Test

class HashiTryItTest {

    private fun build(session: HashiSession, step: HashiTryItStep): HashiSession {
        val edge = session.board.edgeIndex(step.bridge.from, step.bridge.to)
        var current = session
        repeat(step.bridge.count) { current = assertIs<HashiTapOutcome.Changed>(applyHashiTap(current, edge)).session }
        return current
    }

    @Test
    fun `building the single bridge moves to the double`() {
        val session = build(hashiTryItStart(), HASHI_TRY_IT_STEPS[0])

        assertEquals(HASHI_TRY_IT_STEPS[1], hashiTryItCurrentStep(session))
    }

    @Test
    fun `building both step bridges wins`() {
        val session = HASHI_TRY_IT_STEPS.fold(hashiTryItStart(), ::build)

        assertEquals(HashiStatus.WON, session.status)
        assertNull(hashiTryItCurrentStep(session))
    }
}
