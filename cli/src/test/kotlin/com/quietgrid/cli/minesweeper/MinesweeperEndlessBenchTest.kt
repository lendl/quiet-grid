package com.quietgrid.cli.minesweeper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MinesweeperEndlessBenchTest {

    @Test
    fun `a seeded two-run bench reports both runs and every section they cleared`() {
        val report = runMinesweeperEndlessBench(sections = 40, runLength = 20, threads = 1, seed = 1)

        assertEquals(2, report.runs)
        assertTrue("only ${report.sectionsCleared} sections cleared", report.sectionsCleared >= 40)
    }

    @Test
    fun `the report prints one line per bucket of ten levels`() {
        val report = EndlessBenchReport(
            runs = 2,
            sectionsCleared = 40,
            stuckRuns = 0,
            mineHitRuns = 0,
            lastPathHits = 1,
            strandedSections = 2,
            passRateByLevel = mapOf(1 to 1.0, 9 to 0.5, 12 to 0.25),
            settleP50Millis = 1.5,
            settleP99Millis = 12.0,
            lastPathByLevel = mapOf(12 to 1),
            largestOpening = 28,
            runsOverOpeningCap = 0,
            maxBuildsPerSettle = 3,
        )

        val text = formatEndlessBenchReport(report)

        listOf(
            "largest opening: 28",
            "runs over opening cap: 0",
            "max builds per settle: 3",
            "settle per tap",
            "last-path hits: 1",
            "stranded sections: 2",
            "levels 1-10",
            "levels 11-20: pass rate 0.250, last path 1",
            "p99",
        ).forEach { line -> assertTrue("report lacks '$line':\n$text", text.contains(line)) }
    }
}
