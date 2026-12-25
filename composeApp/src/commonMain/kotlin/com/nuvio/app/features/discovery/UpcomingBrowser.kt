package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AnimeSeason
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class UpcomingWindow { NEXT_7_DAYS, NEXT_30_DAYS, REST_OF_YEAR, NEXT_YEAR, UNDATED }

internal enum class UpcomingFilter { ALL, MOVIES, SEQUELS, NO_KNOWN_PREQUEL }

internal data class UpcomingSelection(
    val window: UpcomingWindow = UpcomingWindow.NEXT_30_DAYS,
    val filter: UpcomingFilter = UpcomingFilter.ALL,
    /** Orders by popularity instead of date. */
    val mostAnticipated: Boolean = false,
) {
    internal fun toQuery(today: String): DiscoveryQuery {
        val year = isoYear(today)
        return DiscoveryQuery(
            range = when (window) {
                UpcomingWindow.NEXT_7_DAYS -> DiscoveryRange.Premieres(today, plusDays(today, 7))
                UpcomingWindow.NEXT_30_DAYS -> DiscoveryRange.Premieres(today, plusDays(today, 30))
                UpcomingWindow.REST_OF_YEAR -> DiscoveryRange.Announced(year, from = today)
                UpcomingWindow.NEXT_YEAR -> DiscoveryRange.Announced(year + 1)
                UpcomingWindow.UNDATED -> DiscoveryRange.Undated
            },
            formats = if (filter == UpcomingFilter.MOVIES) setOf(DiscoveryFormat.MOVIE) else emptySet(),
            lineage = when (filter) {
                UpcomingFilter.SEQUELS -> DiscoveryLineage.SEQUELS
                UpcomingFilter.NO_KNOWN_PREQUEL -> DiscoveryLineage.NO_KNOWN_PREQUEL
                UpcomingFilter.ALL, UpcomingFilter.MOVIES -> DiscoveryLineage.ANY
            },
            sort = if (mostAnticipated) DiscoverySort.POPULARITY else DiscoverySort.START_DATE,
        )
    }
}

/** State of the Upcoming screen. Keep one instance while a title opened from it is on top. */
internal class UpcomingBrowser(
    provider: DiscoveryProvider,
    scope: CoroutineScope,
    private val today: () -> String = ::localToday,
) {
    internal val pager = DiscoveryPager(provider, scope)

    private val _selection = MutableStateFlow(UpcomingSelection())
    val selection: StateFlow<UpcomingSelection> = _selection.asStateFlow()

    /** The day the current results were asked for. */
    internal var day: String = today()
        private set

    fun select(selection: UpcomingSelection) {
        _selection.value = selection
        load()
    }

    /** Call it when the screen is shown again: the windows move with the local date. */
    fun load() {
        day = today()
        pager.open(_selection.value.toQuery(day))
    }
}

internal sealed interface UpcomingGroup {
    data class Day(val isoDay: String) : UpcomingGroup
    data class Month(val year: Int, val month: Int) : UpcomingGroup
    data class Season(val year: Int, val season: AnimeSeason) : UpcomingGroup
    data class Year(val year: Int) : UpcomingGroup
    data object NoDay : UpcomingGroup
    data object NoSeason : UpcomingGroup
    data object NoYear : UpcomingGroup

    /** Ordered by popularity, without dates in between. */
    data object Ranking : UpcomingGroup
}

internal data class UpcomingSection(val group: UpcomingGroup, val cards: List<DiscoveryCard>)

internal fun upcomingSections(cards: List<DiscoveryCard>, selection: UpcomingSelection): List<UpcomingSection> {
    if (cards.isEmpty()) return emptyList()
    if (selection.mostAnticipated) return listOf(UpcomingSection(UpcomingGroup.Ranking, cards))
    return cards
        .groupBy { it.upcomingGroup(selection.window) }
        .map { (group, members) ->
            UpcomingSection(group, members.sortedBy { it.startDate?.isoDay() ?: UNKNOWN_DAY })
        }
        .sortedBy { it.group.sortKey() }
}

private fun DiscoveryCard.upcomingGroup(window: UpcomingWindow): UpcomingGroup {
    val day = startDate?.isoDay()
    val year = premiereYear()
    return when (window) {
        UpcomingWindow.NEXT_7_DAYS, UpcomingWindow.NEXT_30_DAYS ->
            if (day == null) UpcomingGroup.NoDay else UpcomingGroup.Day(day)
        UpcomingWindow.REST_OF_YEAR ->
            if (day == null) UpcomingGroup.NoDay else UpcomingGroup.Month(isoYear(day), day.substring(5, 7).toInt())
        UpcomingWindow.NEXT_YEAR ->
            if (year == null || season == null) UpcomingGroup.NoSeason else UpcomingGroup.Season(seasonYear ?: year, season)
        UpcomingWindow.UNDATED -> when {
            year == null -> UpcomingGroup.NoYear
            season == null -> UpcomingGroup.Year(year)
            else -> UpcomingGroup.Season(seasonYear ?: year, season)
        }
    }
}

private fun UpcomingGroup.sortKey(): String = when (this) {
    is UpcomingGroup.Day -> "0-$isoDay"
    is UpcomingGroup.Month -> "0-$year-${month.toString().padStart(2, '0')}"
    is UpcomingGroup.Season -> "0-$year-${season.ordinal}"
    is UpcomingGroup.Year -> "0-$year-9"
    UpcomingGroup.Ranking -> "0"
    UpcomingGroup.NoDay, UpcomingGroup.NoSeason, UpcomingGroup.NoYear -> "1"
}

private const val UNKNOWN_DAY = "9999-99-99"
