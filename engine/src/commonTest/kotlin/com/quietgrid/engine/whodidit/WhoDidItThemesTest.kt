package com.quietgrid.engine.whodidit

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class WhoDidItThemesTest {
    private val traitCategories = listOf(WhoDidItCategory.SUSPECT, WhoDidItCategory.PLACE, WhoDidItCategory.ITEM)

    @Test fun `theme ids are unique`() {
        val duplicates = WHODIDIT_THEMES.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        assertEquals(emptySet(), duplicates)
    }

    @Test fun `whoDidItTheme looks a theme up by id`() {
        assertEquals("castle", whoDidItTheme("castle").id)
    }

    @Test fun `every pool has exactly WHODIDIT_POOL_SIZE entries for all four categories`() {
        for (theme in WHODIDIT_THEMES) {
            assertEquals(WhoDidItCategory.entries.toSet(), theme.pools.keys)
            for (pool in theme.pools.values) assertEquals(WHODIDIT_POOL_SIZE, pool.size)
        }
    }

    @Test fun `every suspect place and item entry has exactly one trait per dimension of its category and motives have none`() {
        for (theme in WHODIDIT_THEMES) {
            for (category in traitCategories) {
                val dimensions = WhoDidItTrait.entries.filter { it.category == category }.map { it.dimension }.toSet()
                for (traits in theme.pools.getValue(category)) {
                    assertTrue(traits.all { it.category == category })
                    assertEquals(dimensions, traits.map { it.dimension }.toSet())
                    assertEquals(dimensions.size, traits.size)
                }
            }
            assertTrue(theme.pools.getValue(WhoDidItCategory.MOTIVE).all { it.isEmpty() })
        }
    }

    @Test fun `every trait dimension is non-constant within each pool`() {
        for (theme in WHODIDIT_THEMES) for (category in traitCategories) {
            val pool = theme.pools.getValue(category)
            for (dimension in WhoDidItTrait.entries.filter { it.category == category }.map { it.dimension }.toSet()) {
                val values = pool.flatten().filter { it.dimension == dimension }.toSet()
                assertTrue(values.size >= 2, "${theme.id} $category $dimension")
            }
        }
    }

    @Test fun `caseCount is at least 1`() {
        assertTrue(WHODIDIT_THEMES.all { it.caseCount >= 1 })
    }
}
