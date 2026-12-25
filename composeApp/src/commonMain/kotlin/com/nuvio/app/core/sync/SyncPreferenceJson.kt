package com.nuvio.app.core.sync

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.put

private const val TYPE_KEY = "type"
private const val VALUE_KEY = "value"
private const val TYPE_STRING = "string"
private const val TYPE_BOOLEAN = "boolean"
private const val TYPE_INT = "int"
private const val TYPE_FLOAT = "float"
private const val TYPE_STRING_SET = "string_set"

internal fun encodeSyncString(value: String): JsonObject = buildJsonObject {
    put(TYPE_KEY, TYPE_STRING)
    put(VALUE_KEY, value)
}

internal fun encodeSyncBoolean(value: Boolean): JsonObject = buildJsonObject {
    put(TYPE_KEY, TYPE_BOOLEAN)
    put(VALUE_KEY, value)
}

internal fun encodeSyncInt(value: Int): JsonObject = buildJsonObject {
    put(TYPE_KEY, TYPE_INT)
    put(VALUE_KEY, value)
}

internal fun encodeSyncFloat(value: Float): JsonObject = buildJsonObject {
    put(TYPE_KEY, TYPE_FLOAT)
    put(VALUE_KEY, value)
}

internal fun encodeSyncStringSet(values: Set<String>): JsonObject = buildJsonObject {
    put(TYPE_KEY, TYPE_STRING_SET)
    put(VALUE_KEY, JsonArray(values.sorted().map(::JsonPrimitive)))
}

private fun JsonObject.preference(key: String, type: String): JsonElement? {
    val entry = get(key) as? JsonObject ?: return null
    if ((entry[TYPE_KEY] as? JsonPrimitive)?.contentOrNull != type) return null
    return entry[VALUE_KEY]
}

internal fun JsonObject.decodeSyncString(key: String): String? =
    when (val value = preference(key, TYPE_STRING)) {
        null -> null
        is JsonPrimitive -> value.contentOrNull
        else -> value.toString()
    }

internal fun JsonObject.decodeSyncBoolean(key: String): Boolean? =
    (preference(key, TYPE_BOOLEAN) as? JsonPrimitive)?.booleanOrNull

internal fun JsonObject.decodeSyncInt(key: String): Int? =
    (preference(key, TYPE_INT) as? JsonPrimitive)?.intOrNull

internal fun JsonObject.decodeSyncFloat(key: String): Float? =
    (preference(key, TYPE_FLOAT) as? JsonPrimitive)?.floatOrNull?.takeIf { it.isFinite() }

internal fun JsonObject.decodeSyncStringSet(key: String): Set<String>? =
    (preference(key, TYPE_STRING_SET) as? JsonArray)
        ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim() }
        ?.filter(String::isNotBlank)
        ?.toSet()
