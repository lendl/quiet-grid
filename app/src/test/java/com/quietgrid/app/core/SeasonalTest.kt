package com.quietgrid.app.core

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import org.junit.Test

class SeasonalTest {

    @Test
    fun halloweenIsOnlyTheThirtyFirstOfOctober() {
        assertFalse(isHalloween(LocalDate(2026, 10, 30)))
        assertTrue(isHalloween(LocalDate(2026, 10, 31)))
        assertFalse(isHalloween(LocalDate(2026, 11, 1)))
        assertFalse(isHalloween(LocalDate(2026, 3, 31)))
    }

    @Test
    fun halloweenRepeatsEveryYear() {
        assertTrue(isHalloween(LocalDate(2027, 10, 31)))
        assertTrue(isHalloween(LocalDate(2028, 10, 31)))
    }
}
