package com.quietgrid.app.platform

import android.annotation.SuppressLint
import android.content.Context
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource

fun Context.getString(resource: StringResource, vararg formatArgs: Any): String {
    val id = androidId(resource.key, "string")
    return if (formatArgs.isEmpty()) getString(id) else getString(id, *formatArgs)
}

fun Context.getQuantityString(resource: PluralStringResource, quantity: Int, vararg formatArgs: Any): String {
    val id = androidId(resource.key, "plurals")
    return if (formatArgs.isEmpty()) resources.getQuantityString(id, quantity) else resources.getQuantityString(id, quantity, *formatArgs)
}

@SuppressLint("DiscouragedApi")
private fun Context.androidId(key: String, type: String): Int {
    val id = resources.getIdentifier(key, type, packageName)
    check(id != 0) { "No Android $type named $key" }
    return id
}
