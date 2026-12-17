package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.engine.cryptarithm.CryptarithmStep
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_technique_reversal
import com.quietgrid.shared.resources.cryptarithm_technique_what_if
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CryptarithmHintTextTest {

    @Test
    fun `a derived step names the trick and the derived equation`() {
        val hint = CryptarithmHint.Step(
            CryptarithmStep(
                CryptarithmTechnique.REVERSAL,
                equationIndex = 0,
                removed = mapOf('F' to setOf(1)),
                derivedText = "C + D = F",
            ),
        )

        val copy = cryptarithmHintMessage(hint, CRYPTARITHM_MEDIUM_ENTRY)

        assertEquals(Res.string.cryptarithm_technique_reversal, copy.titleRes)
        assertTrue("C + D = F" in copy.args)
    }

    @Test
    fun `a what-if names the test and the broken equation`() {
        val hint = CryptarithmHint.Step(
            CryptarithmStep(
                CryptarithmTechnique.WHAT_IF,
                removed = mapOf('D' to setOf(6)),
                testedLetter = 'D',
                testedDigit = 6,
                forced = listOf('F' to 9),
                brokenEquationIndex = 1,
            ),
        )

        val copy = cryptarithmHintMessage(hint, CRYPTARITHM_MEDIUM_ENTRY)

        assertEquals(Res.string.cryptarithm_technique_what_if, copy.titleRes)
        assertEquals(listOf("D", 6, "F = 9", "F × C = KH"), copy.args)
    }
}
