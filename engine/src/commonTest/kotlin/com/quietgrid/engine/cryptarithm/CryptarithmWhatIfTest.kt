package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CryptarithmWhatIfTest {
    private val chain = listOf("C + D = F", "F + D = H", "H + D = K", "K + D = L", "L + D = M")
    private val one = mapOf('D' to 1)

    private fun whatIfStep(depth: Int) = CryptarithmStep(CryptarithmTechnique.WHAT_IF, whatIfDepth = depth)

    @Test
    fun `a break after three forced moves is depth three`() {
        val state = stateOf(chain, one, mapOf('L' to (0..9).toSet() - 6))
        val result = assertNotNull(cryptarithmWhatIf(state, 'C', 2, 5))
        assertEquals(CryptarithmWhatIfResult(3, listOf('F' to 3, 'H' to 4, 'K' to 5), 3), result)
    }

    @Test
    fun `a break after four forced moves is depth four`() {
        val state = stateOf(chain, one, mapOf('M' to (0..9).toSet() - 7))
        assertEquals(4, assertNotNull(cryptarithmWhatIf(state, 'C', 2, 5)).depth)
    }

    @Test
    fun `no break within the limit gives nothing`() {
        val state = stateOf(chain, one, mapOf('M' to (0..9).toSet() - 7))
        assertNull(cryptarithmWhatIf(state, 'C', 2, 3))
    }

    @Test
    fun `a break with no forced move is depth zero`() {
        val state = stateOf(listOf("C - D = F"), mapOf('F' to 1))
        assertEquals(0, assertNotNull(cryptarithmWhatIf(state, 'C', 0, 5)).depth)
    }

    @Test
    fun `depth three is hard and depth four is expert`() {
        assertEquals(listOf(2, 2, 3), listOf(0, 3, 4).map { cryptarithmStepTier(whatIfStep(it)) })
    }
}
