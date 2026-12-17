package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.cryptarithm.parseCryptarithmEquation
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private fun giveAway(line: String, vararg digits: Pair<Char, Int>): Boolean =
    isCryptarithmGiveAway(parseCryptarithmEquation(line), digits.toMap())

class CryptarithmGiveAwayTest {
    @Test
    fun `a word taken away from itself is a give-away`() {
        assertTrue(giveAway("W - W = V", 'W' to 3, 'V' to 0))
    }

    @Test
    fun `a word divided by itself is a give-away`() {
        assertTrue(giveAway("KD / KD = C", 'K' to 2, 'D' to 4, 'C' to 1))
    }

    @Test
    fun `a word added and taken away in one chain is a give-away`() {
        assertTrue(giveAway("CD + K - K = CD", 'C' to 2, 'D' to 4, 'K' to 7))
    }

    @Test
    fun `a product with a zero factor is a give-away`() {
        assertTrue(giveAway("VF * FD * C = C", 'V' to 4, 'F' to 9, 'D' to 6, 'C' to 0))
    }

    @Test
    fun `a factor of one inside a longer line is a give-away`() {
        assertTrue(giveAway("KD * C + F = KH", 'K' to 2, 'D' to 4, 'C' to 1, 'F' to 3, 'H' to 7))
    }

    @Test
    fun `a zero-and-one identity line is not a give-away`() {
        assertFalse(giveAway("R + J = R", 'R' to 4, 'J' to 0))
    }

    @Test
    fun `a times-one identity line is not a give-away`() {
        assertFalse(giveAway("KD * C = KD", 'K' to 2, 'D' to 4, 'C' to 1))
    }

    @Test
    fun `an ordinary line is not a give-away`() {
        assertFalse(giveAway("CD + DC = FF", 'C' to 3, 'D' to 4, 'F' to 7))
    }
}
