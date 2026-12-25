package com.nuvio.app.features.anilist

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal enum class AnimeSeason {
    WINTER, SPRING, SUMMER, FALL;

    companion object {
        fun forMonth(month: Int): AnimeSeason {
            require(month in 1..12)
            return entries[(month - 1) / 3]
        }
    }
}

// A null season requests the calendar year. AniList requires a season with seasonYear.
internal data class SeasonQuery(val year: Int, val season: AnimeSeason? = null, val page: Int = 1) {
    init {
        require(year in 1000..9999)
        require(page > 0)
    }

    fun variables() = buildJsonObject {
        if (season == null) {
            put("start", "$year%")
        } else {
            put("year", year)
            put("season", season.name)
        }
        put("page", page)
    }
}

internal data class SeasonPage(
    val items: List<AniListMedia>,
    val hasNextPage: Boolean,
    val fromCache: Boolean = false,
)

internal fun decodeSeasonPage(data: JsonObject): SeasonPage {
    val page = data["Page"] as? JsonObject ?: throw AniListApiException(502)
    val info = page["pageInfo"] as? JsonObject
    val hasNext = (info?.get("hasNextPage") as? JsonPrimitive)?.booleanOrNull
        ?: throw AniListApiException(502)
    val media = page["media"] as? JsonArray ?: throw AniListApiException(502)
    val items = media.mapNotNull { item ->
        val fields = item as? JsonObject ?: return@mapNotNull null
        if ((fields["isAdult"] as? JsonPrimitive)?.booleanOrNull != false) return@mapNotNull null
        runCatching { aniListJson.decodeFromJsonElement(AniListMedia.serializer(), fields) }
            .getOrNull()?.takeIf { it.id > 0 }
    }.distinctBy { it.id }
    return SeasonPage(items, hasNext)
}

// Only public pages. Coalesce simultaneous opens from Home and Explore without a disk index.
internal class SeasonCatalog(
    private val now: () -> Long,
    private val fetch: suspend (SeasonQuery) -> SeasonPage,
) {
    private val mutex = Mutex()
    private val pages = linkedMapOf<SeasonQuery, Pair<Long, SeasonPage>>()

    suspend fun load(query: SeasonQuery, refresh: Boolean = false): SeasonPage = mutex.withLock {
        val cached = pages[query]
        if (!refresh && cached != null && now() - cached.first in 0L until TTL_MS) {
            return@withLock cached.second.copy(fromCache = true)
        }
        val page = fetch(query)
        pages.remove(query)
        if (pages.size >= MAX_PAGES) pages.remove(pages.keys.first())
        pages[query] = now() to page
        page
    }

    private companion object {
        const val MAX_PAGES = 12
        const val TTL_MS = 15 * 60_000L
    }
}
