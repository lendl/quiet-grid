package com.quietgrid.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupedButtonsMathTest {

    @Test
    fun `without expanding every option gets the same width`() {
        val spans = groupedButtonSpans(width = 310f, gap = 10f, count = 3, expandSelected = false, position = 1f)

        spans.forEach { assertEquals(96.666f, it.end - it.start, 0.01f) }
    }

    @Test
    fun `when expanding the option at the position is the widest`() {
        val spans = groupedButtonSpans(width = 400f, gap = 4f, count = 4, expandSelected = true, position = 2f)
        val widths = spans.map { it.end - it.start }

        assertTrue("option 2 should be widest, widths were $widths", widths.withIndex().all { (index, width) -> index == 2 || width < widths[2] })
    }

    @Test
    fun `halfway through a swipe the indicator sits halfway between both options`() {
        val settledFrom = groupedButtonSpans(400f, 4f, 4, expandSelected = false, position = 0f)
        val halfway = groupedButtonIndicator(settledFrom, position = 0.5f)

        assertEquals((settledFrom[0].start + settledFrom[1].start) / 2, halfway.start, 0.01f)
        assertEquals((settledFrom[0].end + settledFrom[1].end) / 2, halfway.end, 0.01f)
    }

    @Test
    fun `the indicator never leaves the last option when the position overshoots`() {
        val spans = groupedButtonSpans(400f, 4f, 4, expandSelected = false, position = 3f)

        assertEquals(spans.last(), groupedButtonIndicator(spans, position = 3.4f))
    }
}
