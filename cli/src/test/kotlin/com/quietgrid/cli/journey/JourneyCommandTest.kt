package com.quietgrid.cli.journey

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyCommandTest {
    @Test
    fun `arrowescape bank never reads the halloween file`() {
        val files = journeyBank("arrowescape").files
        assertTrue("halloween file in $files", files.none { "halloween" in it })
    }

    @Test
    fun `wordswap language tracks read their own bank and share the wordswap scale`() {
        val bank = journeyBank("wordswap_nl")
        assertEquals("wordswap_nl", bank.game)
        assertEquals("wordswap", bank.scale)
        assertEquals(listOf("wordswap_puzzles_nl.json"), bank.files)
        assertEquals("wordswap", journeyBank("wordswap").scale)
        assertTrue("wordswap_pt is not a track", "wordswap_pt" in JOURNEY_TRACKS)
        assertTrue("wordswap_en is a track", "wordswap_en" !in JOURNEY_TRACKS)
    }
}
