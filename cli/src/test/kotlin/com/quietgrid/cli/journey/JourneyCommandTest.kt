package com.quietgrid.cli.journey

import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class JourneyCommandTest {
    @Test
    fun `arrowescape bank never reads the halloween file`() {
        assertTrue(journeyBank("arrowescape").files.none { "halloween" in it })
    }

    @Test
    fun `a wordswap language track reads only its own bank`() {
        assertEquals(listOf("wordswap_puzzles_nl.json"), journeyBank("wordswap_nl").files)
    }

    @Test
    fun `a wordswap language track rates on the shared wordswap scale`() {
        assertEquals("wordswap", journeyBank("wordswap_nl").scale)
    }

    @Test
    fun `non-english wordswap languages are journey tracks`() {
        assertContains(JOURNEY_TRACKS, "wordswap_pt")
    }

    @Test
    fun `english wordswap is the base track, not a language track`() {
        assertFalse("wordswap_en" in JOURNEY_TRACKS)
    }
}
