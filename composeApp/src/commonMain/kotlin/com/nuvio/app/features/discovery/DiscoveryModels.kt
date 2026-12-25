package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListFuzzyDate
import com.nuvio.app.features.anilist.AniListTitle
import com.nuvio.app.features.anilist.AnimeSeason

/** Names match the values AniList uses for `MediaFormat`. */
internal enum class DiscoveryFormat { TV, TV_SHORT, MOVIE, OVA, ONA, SPECIAL }

internal enum class DiscoverySort { POPULARITY, START_DATE }

internal enum class DiscoveryLineage {
    ANY,

    /** Only works whose prequel is confirmed by the provider. */
    SEQUELS,

    /** Works without a confirmed prequel. It does not prove that none exists. */
    NO_KNOWN_PREQUEL,
}

/** Dates are local ISO days (`yyyy-MM-dd`). */
internal sealed interface DiscoveryRange {
    /** The provider decides which season a work belongs to. */
    data class Season(val year: Int, val season: AnimeSeason) : DiscoveryRange

    /** Includes works with a known year and no season yet. */
    data class Year(val year: Int) : DiscoveryRange

    /** Unreleased works with a full date in `[from, until)`. */
    data class Premieres(val from: String, val until: String) : DiscoveryRange

    /** Unreleased works announced for [year], with or without a day. [from] skips what has already passed. */
    data class Announced(val year: Int, val from: String? = null) : DiscoveryRange

    /** Unreleased works without a full date. */
    data object Undated : DiscoveryRange
}

internal data class DiscoveryQuery(
    val range: DiscoveryRange,
    val formats: Set<DiscoveryFormat> = emptySet(),
    val lineage: DiscoveryLineage = DiscoveryLineage.ANY,
    val sort: DiscoverySort = DiscoverySort.POPULARITY,
    val includeAdult: Boolean = false,
)

/** Null always means that the provider does not know the value. */
internal data class DiscoveryCard(
    val anilistId: Long,
    val title: AniListTitle,
    val format: DiscoveryFormat? = null,
    /** One of `AniListMediaStatus`. */
    val status: String? = null,
    val posterUrl: String? = null,
    val startDate: AniListFuzzyDate? = null,
    val season: AnimeSeason? = null,
    val seasonYear: Int? = null,
    /** From 0 to 100. */
    val averageScore: Int? = null,
    val episodes: Int? = null,
    val hasPrequel: Boolean? = null,
    val isAdult: Boolean = false,
)

internal data class DiscoveryPage(
    val cards: List<DiscoveryCard>,
    val hasNextPage: Boolean,
    val fromCache: Boolean = false,
)

internal sealed interface DiscoveryFailure {
    data object Offline : DiscoveryFailure
    data class RateLimited(val retryAtEpochMs: Long? = null) : DiscoveryFailure
    data object Unavailable : DiscoveryFailure
}

internal class DiscoveryException(val failure: DiscoveryFailure) : Exception(failure.toString())

internal fun interface DiscoveryProvider {
    /**
     * Pages start at 1. Return provider pages as they come: [DiscoveryPager] removes duplicates and
     * applies the filters the provider cannot, so page numbers stay aligned with the provider.
     * Throw [DiscoveryException] to say why a page could not be loaded.
     */
    suspend fun page(query: DiscoveryQuery, page: Int): DiscoveryPage
}

internal fun AniListTitle.displayTitle(): String? =
    listOf(romaji, english, native, userPreferred).firstOrNull { !it.isNullOrBlank() }?.trim()
