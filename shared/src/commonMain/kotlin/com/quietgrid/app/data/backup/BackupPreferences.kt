package com.quietgrid.app.data.backup

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

private const val TYPE_BOOLEAN = "boolean"
private const val TYPE_INT = "int"
private const val TYPE_LONG = "long"
private const val TYPE_FLOAT = "float"
private const val TYPE_DOUBLE = "double"
private const val TYPE_STRING = "string"
private const val TYPE_STRING_SET = "stringSet"

internal fun Preferences.toBackup(): List<BackupPreference> = asMap()
    .filterKeys { !isDeviceOnlyKey(it.name) }
    .map { (key, value) -> backupPreference(key.name, value) }
    .sortedBy { it.key }

private fun backupPreference(name: String, value: Any): BackupPreference = when (value) {
    is Boolean -> BackupPreference(name, TYPE_BOOLEAN, JsonPrimitive(value))
    is Int -> BackupPreference(name, TYPE_INT, JsonPrimitive(value))
    is Long -> BackupPreference(name, TYPE_LONG, JsonPrimitive(value))
    is Float -> BackupPreference(name, TYPE_FLOAT, JsonPrimitive(value))
    is Double -> BackupPreference(name, TYPE_DOUBLE, JsonPrimitive(value))
    is String -> BackupPreference(name, TYPE_STRING, JsonPrimitive(value))
    is Set<*> -> BackupPreference(name, TYPE_STRING_SET, JsonArray(value.map { JsonPrimitive(it.toString()) }.sortedBy { it.content }))
    else -> error("Preference $name has a type that backups do not support")
}

internal fun BackupPreference.toPair(): Preferences.Pair<*> = when (type) {
    TYPE_BOOLEAN -> booleanPreferencesKey(key) to value.jsonPrimitive.boolean
    TYPE_INT -> intPreferencesKey(key) to value.jsonPrimitive.int
    TYPE_LONG -> longPreferencesKey(key) to value.jsonPrimitive.long
    TYPE_FLOAT -> floatPreferencesKey(key) to value.jsonPrimitive.float
    TYPE_DOUBLE -> doublePreferencesKey(key) to value.jsonPrimitive.double
    TYPE_STRING -> stringPreferencesKey(key) to value.text()
    TYPE_STRING_SET -> stringSetPreferencesKey(key) to value.jsonArray.map { it.text() }.toSet()
    else -> throw SerializationException("Unknown preference type $type")
}

private fun JsonElement.text(): String {
    val primitive = jsonPrimitive
    if (!primitive.isString) throw SerializationException("Expected a string")
    return primitive.content
}

internal fun MutablePreferences.clearPlayerData() {
    asMap().keys.filterNot { it.name == REMINDER_PERMISSION_ASKED_KEY }.forEach { remove(it) }
}

internal fun MutablePreferences.replaceBackedUp(pairs: List<Preferences.Pair<*>>) {
    asMap().keys.filterNot { isDeviceOnlyKey(it.name) }.forEach { remove(it) }
    putAll(*pairs.toTypedArray())
}
