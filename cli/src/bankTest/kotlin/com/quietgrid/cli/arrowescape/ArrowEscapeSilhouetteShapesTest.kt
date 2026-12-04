package com.quietgrid.cli.arrowescape

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class ArrowEscapeSilhouetteShapesTest {
    private val silhouettes = loadArrowEscapeSilhouettes()

    @Test
    fun `bundled silhouettes have unique ids`() {
        assertEquals(emptyList(), silhouettes.groupBy { it.id }.filterValues { it.size > 1 }.keys.toList())
    }

    @Test
    fun `each silhouette keeps its declared parts apart at its minimum size`() {
        for (silhouette in silhouettes) {
            val mask = rasterizeSilhouette(silhouette, silhouette.minRows)
            assertTrue(connectedComponents(mask.active).size >= silhouette.parts, "${silhouette.id} merges its parts at ${silhouette.minRows} rows")
        }
    }

    @Test
    fun `each silhouette keeps its declared parts dominant at its minimum size`() {
        for (silhouette in silhouettes) {
            val mask = rasterizeSilhouette(silhouette, silhouette.minRows)
            val dominant = connectedComponents(mask.active).map { it.size }.sortedDescending().take(silhouette.parts).sum()
            assertTrue(dominant >= mask.active.size * 0.85, "${silhouette.id} too fragmented at ${silhouette.minRows} rows")
        }
    }
}
