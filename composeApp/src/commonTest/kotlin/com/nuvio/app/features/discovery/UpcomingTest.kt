package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListMediaStatus
import com.nuvio.app.features.anilist.AnimeSeason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UpcomingTest {
    private val today = "2026-12-25"

    private fun visible(selection: UpcomingSelection, vararg cards: DiscoveryCard): List<Long> {
        val query = selection.toQuery(today)
        return cards.filter(query::accepts).map { it.anilistId }
    }

    @Test
    fun windowsIncludeTodayAndExcludeTheirLastDay() {
        val cards = arrayOf(
            sampleCard(1, year = 2026, month = 12, day = 24),
            sampleCard(2, year = 2026, month = 12, day = 25),
            sampleCard(3, year = 2026, month = 12, day = 31),
            sampleCard(4, year = 2027, month = 1, day = 1),
            sampleCard(5, year = 2027, month = 1, day = 23),
            sampleCard(6, year = 2027, month = 1, day = 24),
            sampleCard(7, year = 2027, month = 1),
        )
        assertEquals(listOf(2L, 3L), visible(UpcomingSelection(UpcomingWindow.NEXT_7_DAYS), *cards))
        assertEquals(listOf(2L, 3L, 4L, 5L), visible(UpcomingSelection(UpcomingWindow.NEXT_30_DAYS), *cards))
    }

    @Test
    fun releasedAndCancelledWorksAreNotUpcoming() {
        val statuses = listOf(
            AniListMediaStatus.RELEASING,
            AniListMediaStatus.FINISHED,
            AniListMediaStatus.CANCELLED,
        )
        val cards = statuses.mapIndexed { index, status ->
            sampleCard(index.toLong(), year = 2026, month = 12, day = 28, status = status)
        }
        UpcomingWindow.entries.forEach { window ->
            assertEquals(emptyList(), visible(UpcomingSelection(window), *cards.toTypedArray()))
        }
    }

    @Test
    fun restOfYearKeepsUndatedAnnouncementsApartAndDropsThePast() {
        val selection = UpcomingSelection(UpcomingWindow.REST_OF_YEAR)
        val cards = listOf(
            sampleCard(1, year = 2026),
            sampleCard(2, year = 2026, month = 12, day = 30),
            sampleCard(3, year = 2026, month = 11),
            sampleCard(4, season = AnimeSeason.SPRING, seasonYear = 2026),
            sampleCard(5, year = 2026, month = 12, day = 26),
        ).filter(selection.toQuery(today)::accepts)

        assertEquals(
            listOf(
                UpcomingSection(UpcomingGroup.Month(2026, 12), listOf(cards[2], cards[1])),
                UpcomingSection(UpcomingGroup.NoDay, listOf(cards[0])),
            ),
            upcomingSections(cards, selection),
        )
    }

    @Test
    fun aDecemberPremiereOfAWinterSeasonAppearsInOneYear() {
        val card = sampleCard(1, year = 2026, month = 12, day = 28, season = AnimeSeason.WINTER, seasonYear = 2027)
        assertEquals(listOf(1L), visible(UpcomingSelection(UpcomingWindow.REST_OF_YEAR), card))
        assertEquals(emptyList(), visible(UpcomingSelection(UpcomingWindow.NEXT_YEAR), card))
    }

    @Test
    fun nextYearGroupsBySeasonInOrder() {
        val selection = UpcomingSelection(UpcomingWindow.NEXT_YEAR)
        val cards = listOf(
            sampleCard(1, year = 2027),
            sampleCard(2, season = AnimeSeason.FALL, seasonYear = 2027),
            sampleCard(3, year = 2027, month = 1, day = 9, season = AnimeSeason.WINTER, seasonYear = 2027),
        )
        assertEquals(
            listOf(
                UpcomingGroup.Season(2027, AnimeSeason.WINTER),
                UpcomingGroup.Season(2027, AnimeSeason.FALL),
                UpcomingGroup.NoSeason,
            ),
            upcomingSections(cards, selection).map { it.group },
        )
    }

    @Test
    fun undatedSeparatesWhatIsKnown() {
        val selection = UpcomingSelection(UpcomingWindow.UNDATED)
        val cards = listOf(
            sampleCard(1),
            sampleCard(2, year = 2028),
            sampleCard(3, season = AnimeSeason.SUMMER, seasonYear = 2027),
            sampleCard(4, year = 2027, month = 5, day = 2),
        ).filter(selection.toQuery(today)::accepts)
        assertEquals(
            listOf(
                UpcomingGroup.Season(2027, AnimeSeason.SUMMER),
                UpcomingGroup.Year(2028),
                UpcomingGroup.NoYear,
            ),
            upcomingSections(cards, selection).map { it.group },
        )
    }

    @Test
    fun sequelsNeedAConfirmedPrequel() {
        val confirmed = sampleCard(1, hasPrequel = true)
        val none = sampleCard(2, hasPrequel = false)
        val unknown = sampleCard(3, hasPrequel = null)
        val undated = UpcomingSelection(UpcomingWindow.UNDATED)
        assertEquals(
            listOf(1L),
            visible(undated.copy(filter = UpcomingFilter.SEQUELS), confirmed, none, unknown),
        )
        assertEquals(
            listOf(2L, 3L),
            visible(undated.copy(filter = UpcomingFilter.NO_KNOWN_PREQUEL), confirmed, none, unknown),
        )
    }

    @Test
    fun mostAnticipatedKeepsTheProviderOrder() {
        val cards = listOf(
            sampleCard(1, year = 2027, month = 1, day = 9),
            sampleCard(2, year = 2026, month = 12, day = 26),
        )
        val selection = UpcomingSelection(mostAnticipated = true)
        assertEquals(DiscoverySort.POPULARITY, selection.toQuery(today).sort)
        assertEquals(
            listOf(UpcomingSection(UpcomingGroup.Ranking, cards)),
            upcomingSections(cards, selection),
        )
    }

    @Test
    fun adultWorksAreHiddenUnlessAsked() {
        val query = UpcomingSelection(UpcomingWindow.UNDATED).toQuery(today)
        val card = sampleCard(1, isAdult = true)
        assertFalse(query.accepts(card))
        assertTrue(query.copy(includeAdult = true).accepts(card))
    }
}
