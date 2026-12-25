package com.nuvio.app.features.discovery

import com.nuvio.app.features.anilist.AnimeSeason
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoveryPagerTest {
    private val spring = DiscoveryQuery(DiscoveryRange.Season(2024, AnimeSeason.SPRING))
    private val summer = DiscoveryQuery(DiscoveryRange.Season(2024, AnimeSeason.SUMMER))
    private val provider = SampleDiscoveryProvider()

    private fun TestScope.pager() = DiscoveryPager(provider, backgroundScope)
    private fun DiscoveryPager.ids() = state.value.cards.map { it.anilistId }
    private fun page(vararg ids: Long, more: Boolean) = DiscoveryPage(ids.map { sampleCard(it) }, more)

    @Test
    fun repeatedWorksAreShownOnceWithoutSkippingPages() = runTest {
        provider.pages = { _, page -> if (page == 1) page(1, 2, more = true) else page(2, 3, more = false) }
        val pager = pager()
        pager.open(spring)
        runCurrent()
        pager.loadMore()
        runCurrent()
        assertEquals(listOf(1L, 2L, 3L), pager.ids())
        assertEquals(listOf(1, 2), provider.requests.map { it.second })
        assertNull(pager.state.value.nextPage)
    }

    @Test
    fun aLateAnswerDoesNotReplaceTheCurrentQuery() = runTest {
        provider.pages = { query, _ ->
            if (query == spring) {
                withContext(NonCancellable) { delay(1_000) }
                page(1, more = false)
            } else {
                page(2, more = false)
            }
        }
        val pager = pager()
        pager.open(spring)
        runCurrent()
        pager.open(summer)
        advanceTimeBy(2_000)
        assertEquals(summer, pager.state.value.query)
        assertEquals(listOf(2L), pager.ids())
    }

    @Test
    fun goingBackToAQueryKeepsResultsAndScroll() = runTest {
        provider.pages = { query, _ -> if (query == spring) page(1, more = true) else page(2, more = false) }
        val pager = pager()
        pager.open(spring)
        runCurrent()
        pager.saveScroll(spring, DiscoveryScroll(7, 40))
        pager.open(summer)
        runCurrent()
        pager.open(spring)
        assertEquals(listOf(1L), pager.ids())
        assertEquals(2, pager.state.value.nextPage)
        assertEquals(DiscoveryScroll(7, 40), pager.scrollOf(spring))
        assertEquals(2, provider.requests.size)
    }

    @Test
    fun pagesWithoutMatchesPauseAfterAFewRequests() = runTest {
        val movies = spring.copy(formats = setOf(DiscoveryFormat.MOVIE))
        provider.pages = { _, page ->
            if (page < 5) {
                page(page.toLong(), more = true)
            } else {
                DiscoveryPage(listOf(sampleCard(5, format = DiscoveryFormat.MOVIE)), hasNextPage = false)
            }
        }
        val pager = pager()
        pager.open(movies)
        runCurrent()
        assertEquals(3, provider.requests.size)
        assertTrue(pager.state.value.isPaused)
        pager.loadMore()
        runCurrent()
        assertEquals(listOf(5L), pager.ids())
        assertEquals(DiscoveryActivity.IDLE, pager.state.value.activity)
    }

    @Test
    fun aFailedPageKeepsResultsAndCanBeRetried() = runTest {
        var online = false
        provider.pages = { _, page ->
            if (page == 1) {
                page(1, more = true)
            } else {
                if (!online) throw DiscoveryException(DiscoveryFailure.Offline)
                page(2, more = false)
            }
        }
        val pager = pager()
        pager.open(spring)
        runCurrent()
        pager.loadMore()
        runCurrent()
        assertEquals(listOf(1L), pager.ids())
        assertEquals(DiscoveryFailure.Offline, pager.state.value.failure)
        online = true
        pager.retry()
        runCurrent()
        assertEquals(listOf(1L, 2L), pager.ids())
        assertNull(pager.state.value.failure)
    }

    @Test
    fun aFailedFirstPageAndRefreshCanBeRetried() = runTest {
        var failure: Exception? = IllegalStateException("boom")
        provider.pages = { _, _ ->
            failure?.let { throw it }
            page(1, more = false)
        }
        val pager = pager()
        pager.open(spring)
        runCurrent()
        assertEquals(DiscoveryFailure.Unavailable, pager.state.value.failure)
        failure = null
        pager.retry()
        runCurrent()
        assertEquals(listOf(1L), pager.ids())

        failure = DiscoveryException(DiscoveryFailure.RateLimited(5_000))
        pager.refresh()
        assertEquals(DiscoveryActivity.REFRESHING, pager.state.value.activity)
        runCurrent()
        assertEquals(listOf(1L), pager.ids())
        assertEquals(DiscoveryFailure.RateLimited(5_000), pager.state.value.failure)
    }

    @Test
    fun theBrowserStartsInTheCurrentSeasonAndRestartsPagesPerFilter() = runTest {
        provider.pages = { _, _ -> page(1, more = true) }
        val browser = SeasonBrowser(provider, backgroundScope) { "2026-12-25" }
        assertEquals(SeasonSelection(2026, AnimeSeason.FALL), browser.selection.value)
        browser.select(browser.selection.value.copy(year = 2024, season = null, format = DiscoveryFormatFilter.MOVIES))
        runCurrent()
        assertEquals(DiscoveryRange.Year(2024), provider.requests.first().first.range)
        assertEquals(1, provider.requests.first().second)
        browser.select(browser.selection.value.copy(year = 9999))
        assertEquals(2031, browser.selection.value.year)
    }

    @Test
    fun upcomingWindowsMoveWithTheLocalDate() = runTest {
        var today = "2026-12-31"
        val browser = UpcomingBrowser(provider, backgroundScope) { today }
        browser.select(UpcomingSelection(UpcomingWindow.REST_OF_YEAR))
        today = "2027-01-01"
        browser.load()
        assertEquals(DiscoveryRange.Announced(2027, "2027-01-01"), browser.pager.state.value.query?.range)
    }
}
