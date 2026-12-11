package com.quietgrid.app.games.starbattle

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class StarBattleTryItTest {

    private fun open(session: StarBattleSession, cell: Pair<Int, Int>): StarBattleOpenResult =
        assertNotNull(applyStarBattleOpen(session, cell.first, cell.second))

    @Test
    fun `opening the first step cell moves to the second`() {
        val result = open(starBattleTryItStart(), STARBATTLE_TRY_IT_STEPS[0].cell)

        assertEquals(STARBATTLE_TRY_IT_STEPS[1], starBattleTryItCurrentStep(result.session))
    }

    @Test
    fun `opening both step cells wins`() {
        val session = STARBATTLE_TRY_IT_STEPS.fold(starBattleTryItStart()) { current, step -> open(current, step.cell).session }

        assertEquals(StarBattleStatus.WON, session.status)
        assertNull(starBattleTryItCurrentStep(session))
    }

    @Test
    fun `opening a cell touching a star is wrong`() {
        assertFalse(open(starBattleTryItStart(), 1 to 1).wasCorrect)
    }
}
