package com.quietgrid.app.core.daily

import com.quietgrid.app.core.Difficulty
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Test

private const val BANK = """[
    {"id":"a","difficulty":"easy","givens":[[1,2],[3,4]]},
    {"id":"b","difficulty":"easy","locale":"de","answer":"apfel"},
    {"id":"c","difficulty":"hard"},
    {"id":"d","difficulty":"easy"}
]"""

class DailyPoolCountTest {
    private val counts = countPoolTags(Buffer().writeUtf8(BANK))

    @Test
    fun `entries without a locale are counted per tier`() {
        assertEquals(2, poolTagCount(counts, Difficulty.EASY))
    }

    @Test
    fun `entries with a locale are counted for that locale only`() {
        assertEquals(1, poolTagCount(counts, Difficulty.EASY, "de"))
    }

    @Test
    fun `a tier with no entries counts zero`() {
        assertEquals(0, poolTagCount(counts, Difficulty.MEDIUM))
    }
}
