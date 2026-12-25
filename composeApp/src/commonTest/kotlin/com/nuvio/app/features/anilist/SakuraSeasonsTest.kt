package com.nuvio.app.features.anilist

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonObject
import kotlin.test.*

class SakuraSeasonsTest {
    @Test
    fun quartersAndAnnualQuery() {
        assertEquals(AnimeSeason.entries.flatMap { listOf(it, it, it) }, (1..12).map(AnimeSeason::forMonth))
        assertFailsWith<IllegalArgumentException> { AnimeSeason.forMonth(13) }
        assertFailsWith<IllegalArgumentException> { SeasonQuery(2024, page = 0) }
        assertEquals("""{"start":"1999%","page":1}""", SeasonQuery(1999).variables().toString())
        assertEquals("""{"year":2030,"season":"FALL","page":2}""",
            SeasonQuery(2030, AnimeSeason.FALL, 2).variables().toString())
    }

    @Test
    fun mixedFormatsPartialDatesAndProviderPagination() {
        val page = decodeSeasonPage(aniListJson.parseToJsonElement("""
            {"Page":{"pageInfo":{"hasNextPage":true},"media":[
              {"id":1,"isAdult":false,"format":"MOVIE","startDate":{"year":2024},"future":5},
              {"id":1,"isAdult":false},{"id":2,"isAdult":true},{"id":3},
              {"id":4,"isAdult":false,"format":"OVA"},{"id":5,"isAdult":false,"format":"ONA"},
              {"id":6,"isAdult":false,"format":"SPECIAL"},null]}}
        """).jsonObject)
        assertTrue(page.hasNextPage)
        assertEquals(listOf("MOVIE", "OVA", "ONA", "SPECIAL"), page.items.map { it.format })
        assertNull(page.items.first().startDate?.month)
        assertFailsWith<AniListApiException> { decodeSeasonPage(aniListJson.parseToJsonElement("{}").jsonObject) }
    }

    @Test
    fun cacheCoalescesAndSeparatesPageYearAndSeason() = runTest {
        var time = 0L
        var calls = 0
        val catalog = SeasonCatalog({ time }) {
            calls++
            delay(10)
            SeasonPage(emptyList(), false)
        }
        val q = SeasonQuery(2024, AnimeSeason.SPRING)
        val results = List(3) { async { catalog.load(q) } }.awaitAll()
        assertEquals(1, calls)
        assertEquals(2, results.count { it.fromCache })
        assertFalse(catalog.load(q.copy(page = 2)).fromCache)
        assertFalse(catalog.load(q.copy(year = 2025)).fromCache)
        assertFalse(catalog.load(q.copy(season = null)).fromCache)
        assertFalse(catalog.load(q, refresh = true).fromCache)
        time += 900_001
        assertFalse(catalog.load(q).fromCache)
    }

    @Test
    fun publicRequestsNeverUseProfileCredentialsAndRetryAfterRateLimit() = runTest {
        val store = newStore()
        assertTrue(store.authorize("fictional", null, store.scope()))
        assertNotNull(store.accessToken())
        var calls = 0
        val client = HttpClient(MockEngine { request ->
            assertNull(request.headers[HttpHeaders.Authorization])
            val body = aniListJson.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals(SeasonQuery(2024, AnimeSeason.SPRING).variables(), body["variables"])
            assertTrue(body["query"].toString().contains("isAdult: false"))
            if (++calls == 1) {
                respond("{}", HttpStatusCode.TooManyRequests, headersOf("Retry-After", "3"))
            } else {
                respond("""{"data":{"Page":{"pageInfo":{"hasNextPage":false},"media":[]}}}""")
            }
        })
        try {
            val api = AniListApiClient(store, client)
            assertFalse(api.seasons.load(SeasonQuery(2024, AnimeSeason.SPRING)).hasNextPage)
            assertEquals(2, calls)
        } finally {
            client.close()
        }
    }

    @Test
    fun guestYearUsesStartDateAndDoesNotCacheFailures() = runTest {
        var calls = 0
        val client = HttpClient(MockEngine { request ->
            assertNull(request.headers[HttpHeaders.Authorization])
            val body = aniListJson.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals(SeasonQuery(1999).variables(), body["variables"])
            val query = body["query"].toString()
            assertTrue("startDate_like:" in query)
            assertFalse("seasonYear:" in query)
            if (++calls == 1) respond("""{"data":{"Page":null}}""")
            else respond("""{"data":{"Page":{"pageInfo":{"hasNextPage":true},"media":[
                {"id":5,"isAdult":false,"startDate":{"year":1999}}]}}}""")
        })
        try {
            val catalog = AniListApiClient(newStore(), client).seasons
            assertFailsWith<AniListApiException> { catalog.load(SeasonQuery(1999)) }
            assertEquals(5L, catalog.load(SeasonQuery(1999)).items.single().id)
            assertTrue(catalog.load(SeasonQuery(1999)).fromCache)
            assertEquals(2, calls)
        } finally {
            client.close()
        }
    }

    @Test
    fun cacheEvictsOldPages() = runTest {
        val catalog = SeasonCatalog({ 0L }) { SeasonPage(emptyList(), false) }
        for (page in 1..13) catalog.load(SeasonQuery(2024, page = page))
        assertTrue(catalog.load(SeasonQuery(2024, page = 13)).fromCache)
        assertFalse(catalog.load(SeasonQuery(2024)).fromCache)
    }

    private fun newStore() = AniListAuthStore(object : AniListAuthPersistence {
        override fun read(profileId: Int): String? = null
        override fun write(profileId: Int, value: String?) = Unit
        override fun clear() = Unit
    })
}
