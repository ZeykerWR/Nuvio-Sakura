package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AnimeSeason
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A null [season] shows the whole year. */
internal data class SeasonSelection(
    val year: Int,
    val season: AnimeSeason?,
    val format: DiscoveryFormatFilter = DiscoveryFormatFilter.ALL,
) {
    internal fun toQuery() = DiscoveryQuery(
        range = if (season == null) DiscoveryRange.Year(year) else DiscoveryRange.Season(year, season),
        formats = format.formats,
    )
}

/** State of the Seasons screen. Keep one instance while a title opened from it is on top. */
internal class SeasonBrowser(
    provider: DiscoveryProvider,
    scope: CoroutineScope,
    private val today: () -> String = ::localToday,
) {
    internal val pager = DiscoveryPager(provider, scope)

    private val _selection = MutableStateFlow(seasonOn(today()).let { SeasonSelection(it.year, it.season) })
    val selection: StateFlow<SeasonSelection> = _selection.asStateFlow()

    val years: IntRange get() = discoveryYears(today())
    val current: SeasonOfYear get() = seasonOn(today())

    fun select(selection: SeasonSelection) {
        _selection.value = selection.copy(year = selection.year.coerceIn(years))
        load()
    }

    fun load() = pager.open(_selection.value.toQuery())
}
