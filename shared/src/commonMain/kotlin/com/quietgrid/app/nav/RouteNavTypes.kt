package com.quietgrid.app.nav

import androidx.navigation.NavType
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.write
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.session.LossReason
import kotlin.reflect.KType
import kotlin.reflect.typeOf

private class EnumNavType<E : Enum<E>>(private val values: List<E>) : NavType<E>(isNullableAllowed = false) {
    override fun put(bundle: SavedState, key: String, value: E) {
        bundle.write { putString(key, value.name) }
    }

    override fun get(bundle: SavedState, key: String): E? =
        bundle.read { if (contains(key)) parseValue(getString(key)) else null }

    override fun parseValue(value: String): E =
        values.firstOrNull { it.name == value } ?: throw IllegalArgumentException("Unknown route value $value")

    override fun serializeAsValue(value: E): String = value.name
}

val ROUTE_NAV_TYPES: Map<KType, NavType<*>> = mapOf(
    typeOf<GameId>() to EnumNavType(GameId.entries),
    typeOf<Difficulty>() to EnumNavType(Difficulty.entries),
    typeOf<LossReason>() to EnumNavType(LossReason.entries),
)
