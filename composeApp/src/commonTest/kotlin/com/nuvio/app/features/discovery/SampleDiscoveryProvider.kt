package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListFuzzyDate
import com.nuvio.app.features.anilist.AniListMediaStatus
import com.nuvio.app.features.anilist.AniListTitle
import com.nuvio.app.features.anilist.AnimeSeason

internal fun sampleCard(
    id: Long,
    name: String = "Obra $id",
    year: Int? = null,
    month: Int? = null,
    day: Int? = null,
    season: AnimeSeason? = null,
    seasonYear: Int? = null,
    format: DiscoveryFormat = DiscoveryFormat.TV,
    status: String = AniListMediaStatus.NOT_YET_RELEASED,
    hasPrequel: Boolean? = null,
    isAdult: Boolean = false,
    score: Int? = null,
    episodes: Int? = null,
) = DiscoveryCard(
    anilistId = id,
    title = AniListTitle(romaji = name),
    format = format,
    status = status,
    startDate = if (year == null) null else AniListFuzzyDate(year, month, day),
    season = season,
    seasonYear = seasonYear,
    averageScore = score,
    episodes = episodes,
    hasPrequel = hasPrequel,
    isAdult = isAdult,
)

/** Invented works. Pages come from [pages], or from [catalog] when a query has none. */
internal class SampleDiscoveryProvider(
    private val catalog: List<DiscoveryCard> = emptyList(),
    private val pageSize: Int = 30,
) : DiscoveryProvider {
    val requests = mutableListOf<Pair<DiscoveryQuery, Int>>()
    var pages: suspend (DiscoveryQuery, Int) -> DiscoveryPage? = { _, _ -> null }

    override suspend fun page(query: DiscoveryQuery, page: Int): DiscoveryPage {
        requests += query to page
        pages(query, page)?.let { return it }
        val matches = catalog.filter { card ->
            when (val range = query.range) {
                is DiscoveryRange.Season -> card.seasonYear == range.year && card.season == range.season
                is DiscoveryRange.Year -> card.premiereYear() == range.year
                else -> true
            } && query.accepts(card)
        }
        val from = (page - 1) * pageSize
        return DiscoveryPage(matches.drop(from).take(pageSize), hasNextPage = matches.size > from + pageSize)
    }
}
