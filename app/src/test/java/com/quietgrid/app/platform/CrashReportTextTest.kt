package com.quietgrid.app.platform

import org.junit.Assert.assertEquals
import org.junit.Test

class CrashReportTextTest {

    @Test
    fun `a navigation route pattern is reduced to its route name`() {
        assertEquals("PlayRoute", crashScreenName("com.quietgrid.app.nav.PlayRoute/{gameId}/{difficulty}?resume={resume}"))
    }

    @Test
    fun `a missing route reads as unknown`() {
        assertEquals("unknown", crashScreenName(null))
    }
}
