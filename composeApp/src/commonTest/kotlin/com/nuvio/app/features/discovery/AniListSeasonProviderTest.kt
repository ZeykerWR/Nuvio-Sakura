package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AniListApiException
import com.nuvio.app.features.anilist.AniListMedia
import com.nuvio.app.features.anilist.AnimeSeason
import com.nuvio.app.features.anilist.SeasonCatalog
import com.nuvio.app.features.anilist.SeasonPage
import com.nuvio.app.features.anilist.SeasonQuery
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AniListSeasonProviderTest {
    private val spring = DiscoveryQuery(DiscoveryRange.Season(2024, AnimeSeason.SPRING))

    @Test
    fun seasonsAndYearsUseTheAniListCatalog() = runTest {
        val requests = mutableListOf<SeasonQuery>()
        val provider = AniListSeasonProvider(
            SeasonCatalog({ 0L }) {
                requests += it
                SeasonPage(
                    listOf(AniListMedia(id = 1, format = "MOVIE"), AniListMedia(id = 2, format = "MUSIC")),
                    hasNextPage = true,
                )
            },
        )
        val page = provider.page(spring, 2)
        provider.page(DiscoveryQuery(DiscoveryRange.Year(2024)), 1)

        assertEquals(listOf(SeasonQuery(2024, AnimeSeason.SPRING, 2), SeasonQuery(2024)), requests)
        assertEquals(listOf(1L to DiscoveryFormat.MOVIE), page.cards.map { it.anilistId to it.format })
        assertEquals(AnimeSeason.SPRING, page.cards.single().season)
        assertEquals(true, page.hasNextPage)
    }

    @Test
    fun failuresSayWhatHappened() = runTest {
        suspend fun failureOf(error: Exception): DiscoveryFailure {
            val provider = AniListSeasonProvider(SeasonCatalog({ 0L }) { throw error })
            return assertFailsWith<DiscoveryException> { provider.page(spring, 1) }.failure
        }
        assertEquals(DiscoveryFailure.RateLimited(9_000), failureOf(AniListApiException(429, retryAtEpochMs = 9_000)))
        assertEquals(DiscoveryFailure.Unavailable, failureOf(AniListApiException(502)))
        assertEquals(DiscoveryFailure.Offline, failureOf(IOException("sin red")))
    }
}
