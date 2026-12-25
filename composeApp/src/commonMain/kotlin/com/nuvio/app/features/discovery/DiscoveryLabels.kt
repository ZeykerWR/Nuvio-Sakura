package com.nuvio.app.features.discovery

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.intl.Locale
import com.nuvio.app.core.format.formatDateSkeleton
import com.nuvio.app.core.format.formatShortReleaseDate
import com.nuvio.app.core.time.isoEpochDay
import com.nuvio.app.features.anilist.AnimeSeason
import com.nuvio.app.features.calendar.relativeDayLabel
import com.nuvio.app.features.home.MetaPreview
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val AnimeSeason.label: StringResource
    get() = when (this) {
        AnimeSeason.WINTER -> Res.string.discovery_season_winter
        AnimeSeason.SPRING -> Res.string.discovery_season_spring
        AnimeSeason.SUMMER -> Res.string.discovery_season_summer
        AnimeSeason.FALL -> Res.string.discovery_season_fall
    }

internal val AnimeSeason.kanji: String
    get() = when (this) {
        AnimeSeason.WINTER -> "冬"
        AnimeSeason.SPRING -> "春"
        AnimeSeason.SUMMER -> "夏"
        AnimeSeason.FALL -> "秋"
    }

internal val AnimeSeason.art: DrawableResource
    get() = when (this) {
        AnimeSeason.WINTER -> Res.drawable.season_winter
        AnimeSeason.SPRING -> Res.drawable.season_spring
        AnimeSeason.SUMMER -> Res.drawable.season_summer
        AnimeSeason.FALL -> Res.drawable.season_fall
    }

internal val DiscoveryFormat.label: StringResource
    get() = when (this) {
        DiscoveryFormat.TV -> Res.string.discovery_format_tv
        DiscoveryFormat.TV_SHORT -> Res.string.discovery_format_tv_short
        DiscoveryFormat.MOVIE -> Res.string.discovery_format_movie
        DiscoveryFormat.OVA -> Res.string.discovery_format_ova
        DiscoveryFormat.ONA -> Res.string.discovery_format_ona
        DiscoveryFormat.SPECIAL -> Res.string.discovery_format_special
    }

internal val DiscoveryFormatFilter.label: StringResource
    get() = when (this) {
        DiscoveryFormatFilter.ALL -> Res.string.discovery_format_all
        DiscoveryFormatFilter.TV -> Res.string.discovery_format_tv
        DiscoveryFormatFilter.MOVIES -> Res.string.discovery_format_movies
        DiscoveryFormatFilter.OVA -> Res.string.discovery_format_ova
        DiscoveryFormatFilter.ONA -> Res.string.discovery_format_ona
        DiscoveryFormatFilter.SPECIALS -> Res.string.discovery_format_specials
    }

internal val UpcomingFilter.label: StringResource
    get() = when (this) {
        UpcomingFilter.ALL -> Res.string.discovery_format_all
        UpcomingFilter.MOVIES -> Res.string.discovery_format_movies
        UpcomingFilter.SEQUELS -> Res.string.discovery_filter_sequels
        UpcomingFilter.NO_KNOWN_PREQUEL -> Res.string.discovery_filter_no_known_prequel
    }

@Composable
internal fun upcomingWindowLabel(window: UpcomingWindow, today: String): String = when (window) {
    UpcomingWindow.NEXT_7_DAYS -> stringResource(Res.string.discovery_window_7_days)
    UpcomingWindow.NEXT_30_DAYS -> stringResource(Res.string.discovery_window_30_days)
    UpcomingWindow.REST_OF_YEAR -> stringResource(Res.string.discovery_window_rest_of_year, isoYear(today))
    UpcomingWindow.NEXT_YEAR -> (isoYear(today) + 1).toString()
    UpcomingWindow.UNDATED -> stringResource(Res.string.discovery_window_undated)
}

@Composable
internal fun upcomingGroupLabel(group: UpcomingGroup, today: String): String = when (group) {
    is UpcomingGroup.Day ->
        relativeDayLabel(isoEpochDay(group.isoDay), isoEpochDay(today)) ?: dateLabel(group.isoDay, "EEEEdMMMM")
    is UpcomingGroup.Month -> monthLabel(group.year, group.month)
    is UpcomingGroup.Season -> seasonWithYear(group.season, group.year)
    is UpcomingGroup.Year -> group.year.toString()
    UpcomingGroup.NoDay -> stringResource(Res.string.discovery_group_no_day)
    UpcomingGroup.NoSeason -> stringResource(Res.string.discovery_group_no_season)
    UpcomingGroup.NoYear -> stringResource(Res.string.discovery_group_no_year)
    UpcomingGroup.Ranking -> stringResource(Res.string.discovery_ranking_header)
}

@Composable
internal fun seasonWithYear(season: AnimeSeason, year: Int): String =
    stringResource(Res.string.discovery_season_with_year, stringResource(season.label), year)

@Composable
private fun monthLabel(year: Int, month: Int): String =
    dateLabel("${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-01", "MMMMy")

@Composable
private fun dateLabel(isoDay: String, skeleton: String): String =
    formatDateSkeleton(isoDay, Locale.current.toLanguageTag(), skeleton).replaceFirstChar { it.titlecase() }

/** Format, episodes and score. Unknown values are left out. */
@Composable
internal fun DiscoveryCard.catalogDetail(): String? = listOfNotNull(
    format?.let { stringResource(it.label) },
    episodes?.let { stringResource(Res.string.discovery_episodes_short, it) }.takeIf { format != DiscoveryFormat.MOVIE },
    averageScore?.let { "$it%" },
).joinToString(" · ").ifEmpty { null }

/** The premiere, as precise as the provider knows it. */
@Composable
internal fun DiscoveryCard.premiereDetail(today: String): String? {
    val year = premiereYear() ?: return format?.let { stringResource(it.label) }
    val day = startDate?.isoDay()
    val month = startDate?.month?.takeIf { it in 1..12 }
    val season = season
    return when {
        day != null -> formatShortReleaseDate(day, today)
        month != null -> monthLabel(year, month)
        season != null -> seasonWithYear(season, seasonYear ?: year)
        else -> year.toString()
    }
}

internal fun DiscoveryCard.toMetaPreview(detail: String?): MetaPreview = MetaPreview(
    id = "anilist:$anilistId",
    type = if (format == DiscoveryFormat.MOVIE) "movie" else "series",
    name = title.displayTitle() ?: "AniList $anilistId",
    poster = posterUrl,
    releaseInfo = detail,
    rawReleaseDate = startDate?.isoDay(),
    status = status,
)
