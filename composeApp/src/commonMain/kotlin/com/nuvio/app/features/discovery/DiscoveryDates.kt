package com.nuvio.app.features.discovery

import com.nuvio.app.core.time.EpisodeReleaseDatePlatform
import com.nuvio.app.core.time.isoDateFromEpochDay
import com.nuvio.app.core.time.isoEpochDay
import com.nuvio.app.core.time.parseIsoCalendarDate
import com.nuvio.app.features.anilist.AniListFuzzyDate
import com.nuvio.app.features.anilist.AnimeSeason

internal data class SeasonOfYear(val year: Int, val season: AnimeSeason)

internal data class Decade(val firstYear: Int, val years: List<Int>)

internal fun localToday(): String {
    val now = EpisodeReleaseDatePlatform.nowEpochMs()
    return EpisodeReleaseDatePlatform.localIsoDateAtEpochMs(now)
        ?: isoDateFromEpochDay(now.floorDiv(86_400_000L))
}

internal fun isoYear(day: String): Int = day.take(4).toInt()

internal fun plusDays(day: String, days: Int): String = isoDateFromEpochDay(isoEpochDay(day) + days)

internal fun seasonOn(day: String): SeasonOfYear {
    return SeasonOfYear(isoYear(day), AnimeSeason.forMonth(day.substring(5, 7).toInt()))
}

/** Goes back to before the earliest catalogued anime and leaves room for distant announcements. */
internal fun discoveryYears(today: String): IntRange = 1900..isoYear(today) + 5

/** Newest first. */
internal fun decadesOf(years: IntRange): List<Decade> =
    years.reversed().groupBy { it - it.mod(10) }.map { (firstYear, members) -> Decade(firstYear, members) }

/** The day, only when year, month and day are known and form a real date. */
internal fun AniListFuzzyDate.isoDay(): String? {
    val month = month ?: return null
    val day = day ?: return null
    return isoDay(year ?: return null, month, day)
}

private fun isoDay(year: Int, month: Int, day: Int): String? = parseIsoCalendarDate(
    "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}",
)

/** The last day a work could still premiere, given how precise its date is. */
internal fun DiscoveryCard.latestPremiereDay(): String? {
    val year = premiereYear() ?: return null
    startDate?.isoDay()?.let { return it }
    startDate?.month?.let { month ->
        (31 downTo 28).firstNotNullOfOrNull { isoDay(year, month, it) }?.let { return it }
    }
    val lastMonth = season?.let { (it.ordinal + 1) * 3 } ?: 12
    return (31 downTo 30).firstNotNullOfOrNull { isoDay(year, lastMonth, it) }
}

/** The start date wins, so a late December premiere of a winter season belongs to one year only. */
internal fun DiscoveryCard.premiereYear(): Int? = startDate?.year ?: seasonYear
