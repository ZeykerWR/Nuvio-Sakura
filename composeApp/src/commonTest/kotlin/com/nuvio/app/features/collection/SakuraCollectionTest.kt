package com.nuvio.app.features.collection

import kotlinx.serialization.json.*
import kotlin.test.*

class SakuraCollectionTest {
    @Test
    fun coversAndFolderOrderSurviveIndependentExport() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val raw = json.parseToJsonElement("""
            [{"id":"c","title":"Festivales","folders":[
                {"id":"b","title":"OVA","coverImageUrl":"https://example.invalid/ova.png","extra":{"n":3},
                 "catalogSources":[{"addonId":"demo","catalogId":"ova","type":"series"}]},
                {"id":"a","title":"Cine","catalogSources":[{"addonId":"demo","catalogId":"films","type":"movie"}]}
            ]}]
        """)
        val collections = json.decodeFromJsonElement<List<Collection>>(raw)
        val exported = CollectionJsonPreserver.merge(json, raw, collections)
        val restored = json.decodeFromString<List<Collection>>(exported.toString()).single()
        assertEquals(listOf("b", "a"), restored.folders.map { it.id })
        assertEquals("https://example.invalid/ova.png", restored.folders.first().coverImageUrl)
        assertEquals("movie", restored.folders.last().catalogSources.single().type)
        val first = exported.single().jsonObject.getValue("folders").jsonArray.first().jsonObject
        assertEquals(3, first.getValue("extra").jsonObject.getValue("n").jsonPrimitive.int)
    }
}
