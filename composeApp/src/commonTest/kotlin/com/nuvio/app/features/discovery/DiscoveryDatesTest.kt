package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListFuzzyDate
import com.nuvio.app.features.anilist.AnimeSeason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiscoveryDatesTest {
    @Test
    fun seasonsFollowTheirStartingMonths() {
        assertEquals(SeasonOfYear(2024, AnimeSeason.WINTER), seasonOn("2024-01-01"))
        assertEquals(SeasonOfYear(2024, AnimeSeason.WINTER), seasonOn("2024-03-31"))
        assertEquals(SeasonOfYear(2024, AnimeSeason.SPRING), seasonOn("2024-04-01"))
        assertEquals(SeasonOfYear(2024, AnimeSeason.SUMMER), seasonOn("2024-09-30"))
        assertEquals(SeasonOfYear(2024, AnimeSeason.FALL), seasonOn("2024-12-31"))
    }

    @Test
    fun decadesAreNewestFirstAndCoverEveryYearOnce() {
        val years = 1988..2031
        val decades = decadesOf(years)
        assertEquals(listOf(2030, 2020, 2010, 2000, 1990, 1980), decades.map { it.firstYear })
        assertEquals((1999 downTo 1990).toList(), decades.first { it.firstYear == 1990 }.years)
        assertEquals(years.reversed().toList(), decades.flatMap { it.years })
    }

    @Test
    fun incompleteOrImpossibleDatesHaveNoDay() {
        assertEquals("2024-02-29", AniListFuzzyDate(2024, 2, 29).isoDay())
        assertNull(AniListFuzzyDate(2023, 2, 29).isoDay())
        assertNull(AniListFuzzyDate(2024, 2, null).isoDay())
        assertNull(AniListFuzzyDate(2024, null, null).isoDay())
    }

    @Test
    fun latestPremiereDayDependsOnThePrecision() {
        assertEquals("2027-02-28", sampleCard(1, year = 2027, month = 2).latestPremiereDay())
        assertEquals("2027-12-31", sampleCard(1, year = 2027).latestPremiereDay())
        assertEquals("2027-06-30", sampleCard(1, season = AnimeSeason.SPRING, seasonYear = 2027).latestPremiereDay())
        assertNull(sampleCard(1).latestPremiereDay())
    }

    @Test
    fun thirtyDaysCrossTheYear() {
        assertEquals("2027-01-24", plusDays("2026-12-25", 30))
    }
}
