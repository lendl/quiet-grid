package com.quietgrid.app.nav

import androidx.navigation.NavType
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.session.LossReason
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.reflect.KType
import kotlin.reflect.typeOf

class RouteNavTypesTest {

    @Test
    fun `every route enum value survives the route string round trip`() {
        assertRoundTrip(typeOf<GameId>(), GameId.entries)
        assertRoundTrip(typeOf<Difficulty>(), Difficulty.entries)
        assertRoundTrip(typeOf<LossReason>(), LossReason.entries)
    }

    @Test
    fun `route enum values are written as their names`() {
        assertEquals("RULE_FAILURE", navTypeFor<LossReason>(typeOf<LossReason>()).serializeAsValue(LossReason.RULE_FAILURE))
    }

    private fun <E : Enum<E>> assertRoundTrip(key: KType, entries: List<E>) {
        val type = navTypeFor<E>(key)
        entries.forEach { assertEquals(it, type.parseValue(type.serializeAsValue(it))) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <E> navTypeFor(key: KType): NavType<E> = ROUTE_NAV_TYPES.getValue(key) as NavType<E>
}
