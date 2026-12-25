package com.nuvio.app.features.settings

import com.nuvio.app.core.sync.*
import com.nuvio.app.features.home.SyncHomeCatalogPayload
import kotlinx.serialization.json.*
import kotlin.test.*

class SakuraBackupTest {
    @Test
    fun enhanced110RestoresTypedValuesAndNestedSettings() {
        val input = """
            {"format":"nuvio_settings_config","version":1,"app_version":"1.1.0",
             "includes_credentials":true,"future":42,"settings":{
              "addons":[{"url":"https://example.invalid/manifest.json","enabled":false}],
              "home":{"catalogs":{"items":[
                  {"addon_id":"demo","catalog_id":"movies","type":"movie","custom_title":"Cine","order":1},
                  {"addon_id":"demo","catalog_id":"shows","type":"series","order":0,"future":2}]}},
              "player":{"bad":{"type":"int","value":{}},
                        "preferred_audio_language":{"type":"string","value":"ja"},
                        "options":{"type":"string","value":{"nested":[1,true]}}},
              "poster_card_style":{"size":2},"future":{"ignored":true}}}
        """.trimIndent()
        val backup = assertNotNull(SettingsBackupJson.parse("\uFEFF$input"))
        assertTrue(backup.includesSensitiveData)
        val catalogs = backup.settings.getValue("home").jsonObject.getValue("catalogs")
        val payload = Json { ignoreUnknownKeys = true }.decodeFromJsonElement<SyncHomeCatalogPayload>(catalogs)
        assertEquals(listOf("series", "movie"), payload.items.sortedBy { it.order }.map { it.type })
        assertEquals("Cine", payload.items.first().customTitle)
        val player = backup.settings.getValue("player").jsonObject
        assertNull(player.decodeSyncInt("bad"))
        assertEquals("ja", player.decodeSyncString("preferred_audio_language"))
        assertEquals("""{"nested":[1,true]}""", player.decodeSyncString("options"))
        assertEquals("""{"size":2}""", backup.settings.getValue("poster_card_style").payloadOrNull())
        val exported = SettingsBackupJson.encode(backup.settings, "1.1.0", "2026-01-01T00:00:00Z", true)
        assertEquals(backup.settings, assertNotNull(SettingsBackupJson.parse(exported)).settings)
    }

    @Test
    fun exportAndRestorePreferences() {
        val settings = buildJsonObject {
            put("speed", encodeSyncFloat(1.25f))
            put("enabled", encodeSyncBoolean(false))
            put("delay", encodeSyncInt(30))
            put("languages", encodeSyncStringSet(setOf("es", "ja")))
        }
        val text = SettingsBackupJson.encode(settings, "1.1.0", "2026-01-01T00:00:00Z", false)
        val restored = assertNotNull(SettingsBackupJson.parse(text)).settings
        assertEquals(1.25f, restored.decodeSyncFloat("speed"))
        assertEquals(false, restored.decodeSyncBoolean("enabled"))
        assertEquals(30, restored.decodeSyncInt("delay"))
        assertEquals(setOf("es", "ja"), restored.decodeSyncStringSet("languages"))
    }

    @Test
    fun invalidDocumentsDoNotStartRestore() {
        for (text in listOf("{", "[]", """{"format":"other","settings":{}}""",
            """{"format":"nuvio_settings_config","version":2,"settings":{}}""")) {
            assertNull(SettingsBackupJson.parse(text))
        }
    }
}
