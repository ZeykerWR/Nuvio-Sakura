package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListMediaStatus

private val releasedStatuses = setOf(
    AniListMediaStatus.RELEASING,
    AniListMediaStatus.FINISHED,
    AniListMediaStatus.CANCELLED,
)

/** Checks what a provider may be unable to filter. Seasons are trusted as assigned by the provider. */
internal fun DiscoveryQuery.accepts(card: DiscoveryCard): Boolean {
    if (card.isAdult && !includeAdult) return false
    if (formats.isNotEmpty() && card.format !in formats) return false
    val lineageMatches = when (lineage) {
        DiscoveryLineage.ANY -> true
        DiscoveryLineage.SEQUELS -> card.hasPrequel == true
        DiscoveryLineage.NO_KNOWN_PREQUEL -> card.hasPrequel != true
    }
    return lineageMatches && range.accepts(card)
}

private fun DiscoveryRange.accepts(card: DiscoveryCard): Boolean {
    val day = card.startDate?.isoDay()
    return when (this) {
        is DiscoveryRange.Season, is DiscoveryRange.Year -> true
        is DiscoveryRange.Premieres ->
            card.isUnreleased() && day != null && day >= from && day < until
        is DiscoveryRange.Announced ->
            card.isUnreleased() && card.premiereYear() == year &&
                (from == null || card.latestPremiereDay().let { it != null && it >= from })
        DiscoveryRange.Undated -> card.isUnreleased() && day == null
    }
}

private fun DiscoveryCard.isUnreleased(): Boolean = status !in releasedStatuses

internal enum class DiscoveryFormatFilter(val formats: Set<DiscoveryFormat>) {
    ALL(emptySet()),
    TV(setOf(DiscoveryFormat.TV, DiscoveryFormat.TV_SHORT)),
    MOVIES(setOf(DiscoveryFormat.MOVIE)),
    OVA(setOf(DiscoveryFormat.OVA)),
    ONA(setOf(DiscoveryFormat.ONA)),
    SPECIALS(setOf(DiscoveryFormat.SPECIAL)),
}
