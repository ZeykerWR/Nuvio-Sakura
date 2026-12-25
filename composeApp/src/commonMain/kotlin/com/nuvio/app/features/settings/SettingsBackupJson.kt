package com.nuvio.app.features.settings

import kotlinx.serialization.json.*

internal class SettingsConfigImport(
    val settings: JsonObject,
    val includesSensitiveData: Boolean,
)

internal object SettingsBackupJson {
    private const val FORMAT = "nuvio_settings_config"
    private const val VERSION = 1

    fun encode(settings: JsonObject, appVersion: String, timestamp: String, sensitive: Boolean) =
        buildJsonObject {
            put("format", FORMAT)
            put("version", VERSION)
            put("app_version", appVersion)
            put("exported_at", timestamp)
            put("includes_sensitive_data", sensitive)
            put("settings", settings)
        }.toString()

    fun parse(content: String): SettingsConfigImport? {
        val root = runCatching {
            Json.parseToJsonElement(content.trim().removePrefix("\uFEFF")) as? JsonObject
        }.getOrNull() ?: return null
        if ((root["format"] as? JsonPrimitive)?.contentOrNull != FORMAT) return null
        if ("version" in root && (root["version"] as? JsonPrimitive)?.intOrNull !in 0..VERSION) return null
        val settings = root["settings"] as? JsonObject ?: return null
        return SettingsConfigImport(
            settings,
            (root["includes_sensitive_data"] as? JsonPrimitive)?.booleanOrNull
                ?: (root["includes_credentials"] as? JsonPrimitive)?.booleanOrNull
                ?: ("addons" in settings),
        )
    }
}

internal fun JsonElement.payloadOrNull(): String? = when (this) {
    is JsonPrimitive -> contentOrNull?.trim()?.takeIf(String::isNotEmpty)
    else -> toString()
}
