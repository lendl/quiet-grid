package com.quietgrid.app.nav

import kotlinx.serialization.serializerOrNull
import kotlin.test.Test
import kotlin.test.assertTrue

class RouteNavTypesSerializerTest {

    @Test
    fun `every route nav type can be matched to its serializer`() {
        val missing = ROUTE_NAV_TYPES.keys.filter { serializerOrNull(it) == null }
        assertTrue(missing.isEmpty(), "navigation cannot match $missing to a serializer on iOS; mark the type @Serializable")
    }
}
