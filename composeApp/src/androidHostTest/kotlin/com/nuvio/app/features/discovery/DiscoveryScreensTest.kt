package com.nuvio.app.features.discovery

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.nuvio.app.features.anilist.AnimeSeason
import com.nuvio.app.features.home.MetaPreview
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w390dp-h844dp")
class DiscoveryScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val scope = CoroutineScope(Dispatchers.Main.immediate)
    private val provider = SampleDiscoveryProvider(
        (1L..60L).map { sampleCard(it, season = AnimeSeason.SPRING, seasonYear = 2024, score = 70) } +
            sampleCard(100, "Película de prueba", season = AnimeSeason.SPRING, seasonYear = 2024, format = DiscoveryFormat.MOVIE)
                .copy(posterUrl = "https://portadas.invalid/100.jpg"),
    )

    private fun showRow(opened: MutableList<Pair<Int, AnimeSeason?>> = mutableListOf()) {
        var year by mutableIntStateOf(2026)
        compose.setContent {
            MaterialTheme {
                SeasonsRow(
                    year = year,
                    years = 1900..2031,
                    current = SeasonOfYear(2026, AnimeSeason.WINTER),
                    onYearChange = { year = it },
                    onOpen = { openedYear, season -> opened += openedYear to season },
                )
            }
        }
    }

    @Test
    fun theRowMarksTheCurrentSeasonOnlyInItsYear() {
        showRow()
        compose.onNodeWithText("Current").assertIsDisplayed()
        compose.onNodeWithContentDescription("Previous year").performClick()
        compose.onNodeWithText("2025").assertIsDisplayed()
        compose.onAllNodesWithText("Current").assertCountEquals(0)
    }

    @Test
    fun theRowOpensASeasonOrTheWholeYear() {
        val opened = mutableListOf<Pair<Int, AnimeSeason?>>()
        showRow(opened)
        compose.onNodeWithText("Winter").performClick()
        compose.onNodeWithText("Whole year").performClick()
        assertEquals(listOf(2026 to AnimeSeason.WINTER, 2026 to null), opened)
    }

    @Test
    fun theYearPickerReachesOldDecades() {
        var picked = 0
        compose.setContent { MaterialTheme { YearGrid(2026, 1900..2031, onPick = { picked = it }) } }
        compose.onNodeWithText("2026").assertIsSelected()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("1963"))
        compose.onNodeWithText("1963").performClick()
        assertEquals(1963, picked)
    }

    @Test
    fun returningFromATitleKeepsFiltersAndPosition() {
        val browser = SeasonBrowser(provider, scope) { "2026-12-25" }
        browser.select(SeasonSelection(2024, AnimeSeason.SPRING, DiscoveryFormatFilter.TV))
        var isListShown by mutableStateOf(true)
        var opened: MetaPreview? = null
        compose.setContent {
            MaterialTheme {
                if (isListShown) {
                    SeasonsScreen(browser, DiscoveryPosterActions(onClick = { opened = it }), onBack = {})
                }
            }
        }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Obra 40"))
        compose.onNodeWithText("Obra 40").assertIsDisplayed()
        val before = browser.pager.scrollOf(browser.selection.value.toQuery())

        isListShown = false
        compose.waitForIdle()
        isListShown = true

        compose.onNodeWithText("Obra 40").assertIsDisplayed()
        assertEquals(before, browser.pager.scrollOf(browser.selection.value.toQuery()))
        assertEquals(DiscoveryFormatFilter.TV, browser.selection.value.format)
        assertEquals(null, opened)
    }

    @Test
    fun moviesOpenAsMovies() {
        val browser = SeasonBrowser(provider, scope) { "2026-12-25" }
        browser.select(SeasonSelection(2024, AnimeSeason.SPRING))
        var opened: MetaPreview? = null
        compose.setContent {
            MaterialTheme { SeasonsScreen(browser, DiscoveryPosterActions(onClick = { opened = it }), onBack = {}) }
        }
        compose.onNodeWithText("Movies").performClick()
        compose.onNodeWithText("Película de prueba").assertIsDisplayed()
        compose.onNodeWithContentDescription("Película de prueba").performClick()
        assertEquals("anilist:100" to "movie", opened?.let { it.id to it.type })
    }

    @Test
    fun aFutureYearWithoutAnnouncementsKeepsTheChosenYear() {
        val browser = SeasonBrowser(provider, scope) { "2026-12-25" }
        browser.select(SeasonSelection(2030, null))
        compose.setContent { MaterialTheme { SeasonsScreen(browser, DiscoveryPosterActions(onClick = {}), onBack = {}) } }
        compose.onNodeWithText("Nothing has been announced for this selection yet.").assertIsDisplayed()
        compose.onNodeWithText("2030").assertIsDisplayed()
    }

    @Test
    fun beingOfflineOffersARetry() {
        var online = false
        provider.pages = { _, _ -> if (online) null else throw DiscoveryException(DiscoveryFailure.Offline) }
        val browser = SeasonBrowser(provider, scope) { "2026-12-25" }
        browser.select(SeasonSelection(2024, AnimeSeason.SPRING))
        compose.setContent { MaterialTheme { SeasonsScreen(browser, DiscoveryPosterActions(onClick = {}), onBack = {}) } }
        online = true
        compose.onNodeWithText("Retry").performClick()
        compose.onNodeWithText("Obra 1").assertIsDisplayed()
    }

    @Test
    fun upcomingSeparatesDatedAndUndatedWorks() {
        val upcoming = SampleDiscoveryProvider(
            listOf(
                sampleCard(1, "Con fecha", year = 2026, month = 12, day = 26),
                sampleCard(2, "Sin día", year = 2026),
            ),
        )
        val browser = UpcomingBrowser(upcoming, scope) { "2026-12-25" }
        compose.setContent { MaterialTheme { UpcomingScreen(browser, DiscoveryPosterActions(onClick = {}), onBack = {}) } }
        compose.onNodeWithText("Tomorrow").assertIsDisplayed()
        compose.onAllNodesWithText("Sin día").assertCountEquals(0)
        compose.onNodeWithText("Rest of 2026").performClick()
        compose.onNodeWithText("December 2026").assertIsDisplayed()
        compose.onNodeWithText("Day not confirmed").assertIsDisplayed()
        compose.onNodeWithText("Sin día").assertIsDisplayed()
    }
}
