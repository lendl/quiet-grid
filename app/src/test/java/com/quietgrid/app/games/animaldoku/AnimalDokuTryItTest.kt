package com.quietgrid.app.games.animaldoku

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class AnimalDokuTryItTest {

    private fun open(session: AnimalDokuSession, cell: Pair<Int, Int>): AnimalDokuOpenResult =
        assertNotNull(applyAnimalDokuOpen(session, cell.first, cell.second))

    @Test
    fun `opening the first step cell moves to the second`() {
        val result = open(animalDokuTryItStart(), ANIMALDOKU_TRY_IT_STEPS[0].cell)

        assertEquals(ANIMALDOKU_TRY_IT_STEPS[1], animalDokuTryItCurrentStep(result.session))
    }

    @Test
    fun `opening both step cells wins`() {
        val session = ANIMALDOKU_TRY_IT_STEPS.fold(animalDokuTryItStart()) { current, step -> open(current, step.cell).session }

        assertEquals(AnimalDokuStatus.WON, session.status)
        assertNull(animalDokuTryItCurrentStep(session))
    }

    @Test
    fun `opening a cell beside an animal is wrong`() {
        assertFalse(open(animalDokuTryItStart(), 1 to 0).wasCorrect)
    }
}
