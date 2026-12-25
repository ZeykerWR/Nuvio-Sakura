package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListApiException
import com.nuvio.app.features.anilist.AniListMedia
import com.nuvio.app.features.anilist.AniListTitle
import com.nuvio.app.features.anilist.AnimeSeason
import com.nuvio.app.features.anilist.SeasonCatalog
import com.nuvio.app.features.anilist.SeasonQuery
import com.nuvio.app.features.anilist.posterUrl
import kotlinx.io.IOException

/** Seasons and years only. Premieres need their own AniList query. */
internal class AniListSeasonProvider(private val catalog: SeasonCatalog) : DiscoveryProvider {
    override suspend fun page(query: DiscoveryQuery, page: Int): DiscoveryPage {
        val seasonQuery = when (val range = query.range) {
            is DiscoveryRange.Season -> SeasonQuery(range.year, range.season, page)
            is DiscoveryRange.Year -> SeasonQuery(range.year, page = page)
            is DiscoveryRange.Premieres, is DiscoveryRange.Announced, DiscoveryRange.Undated ->
                throw DiscoveryException(DiscoveryFailure.Unavailable)
        }
        val result = try {
            catalog.load(seasonQuery)
        } catch (error: AniListApiException) {
            throw DiscoveryException(
                if (error.status == 429) DiscoveryFailure.RateLimited(error.retryAtEpochMs) else DiscoveryFailure.Unavailable,
            )
        } catch (_: IOException) {
            throw DiscoveryException(DiscoveryFailure.Offline)
        }
        return DiscoveryPage(
            cards = result.items.filter { it.format != MUSIC_VIDEO }.map { it.toDiscoveryCard(seasonQuery.season) },
            hasNextPage = result.hasNextPage,
            fromCache = result.fromCache,
        )
    }

    private companion object {
        const val MUSIC_VIDEO = "MUSIC"
    }
}

internal fun AniListMedia.toDiscoveryCard(season: AnimeSeason?) = DiscoveryCard(
    anilistId = id,
    title = title ?: AniListTitle(),
    format = DiscoveryFormat.entries.firstOrNull { it.name == format },
    status = status,
    posterUrl = posterUrl(),
    startDate = startDate,
    season = season,
    seasonYear = seasonYear,
    averageScore = averageScore,
    episodes = episodes,
    isAdult = isAdult,
)
