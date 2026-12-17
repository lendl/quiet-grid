package com.quietgrid.app.games.cryptarithm

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class CryptarithmDockTest {

    @Test
    fun `ten letters on a phone split into two bands of five`() {
        assertEquals(listOf(5, 5), cryptarithmTableBands(10, 360.dp))
    }

    @Test
    fun `six letters on a phone stay in one band`() {
        assertEquals(listOf(6), cryptarithmTableBands(6, 360.dp))
    }
}
