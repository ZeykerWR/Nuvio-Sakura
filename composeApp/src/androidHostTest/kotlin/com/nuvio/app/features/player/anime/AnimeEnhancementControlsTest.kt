package com.nuvio.app.features.player.anime

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.nuvio.app.core.ui.NuvioTheme
import com.nuvio.app.features.player.AnimeEnhancementBadge
import com.nuvio.app.features.player.AnimeEnhancementLimit
import com.nuvio.app.features.player.AnimeEnhancementPanel
import com.nuvio.app.features.player.AnimeEnhancementStatus
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.PlayerSettingsStorage
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w891dp-h411dp")
class AnimeEnhancementControlsTest {
    @get:Rule
    val compose = createComposeRule()

    @BeforeTest
    fun initialize() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("nuvio_player_settings", Context.MODE_PRIVATE).edit().clear().commit()
        PlayerSettingsStorage.initialize(context)
        PlayerSettingsRepository.clearLocalState()
    }

    @AfterTest
    fun clearState() {
        PlayerSettingsRepository.clearLocalState()
    }

    @Test
    fun badgeShowsUpscaleAndSharpen() {
        compose.setContent {
            NuvioTheme {
                AnimeEnhancementBadge(status = AnimeEnhancementStatus(true, true, 1920, 1080, 2560, 1440))
            }
        }
        compose.onNodeWithText("Anime4K · 1080p → 1440p · Sharpen").assertIsDisplayed()
    }

    @Test
    fun badgeIsHiddenWhenNothingRuns() {
        compose.setContent {
            NuvioTheme {
                AnimeEnhancementBadge(status = null)
            }
        }
        compose.onNodeWithText("Anime4K", substring = true).assertDoesNotExist()
    }

    @Test
    fun panelChangesThePresetAndShowsStatus() {
        PlayerSettingsRepository.ensureLoaded()
        compose.setContent {
            NuvioTheme {
                val settings by PlayerSettingsRepository.uiState.collectAsState()
                AnimeEnhancementPanel(
                    visible = true,
                    settings = settings,
                    status = if (settings.animePresetIndex > 0) {
                        AnimeEnhancementStatus(false, true, 1280, 720, 2560, 1440)
                    } else {
                        null
                    },
                    onDismiss = {},
                )
            }
        }
        compose.onNodeWithText("Soft & Clear").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(2, PlayerSettingsRepository.uiState.value.animePresetIndex)
        assertEquals(2, PlayerSettingsStorage.loadAnimePresetIndex())
        compose.onNodeWithText("Active: 720p → 1440p").assertIsDisplayed()
        compose.onNodeWithText("Line sharpening mode").assertDoesNotExist()

        compose.onNodeWithText("No Anime4K processing").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(0, PlayerSettingsRepository.uiState.value.animePresetIndex)
        compose.onNodeWithText("Active: 720p → 1440p").assertDoesNotExist()
    }

    @Test
    fun panelExplainsWhyThePresetWasLowered() {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.setAnimePresetIndex(3)
        compose.setContent {
            NuvioTheme {
                AnimeEnhancementPanel(
                    visible = true,
                    settings = PlayerSettingsRepository.uiState.value,
                    status = null,
                    onDismiss = {},
                    limit = AnimeEnhancementLimit.Heat,
                )
            }
        }
        compose.onNodeWithText("Lowered while the device is hot.").assertIsDisplayed()
    }
}
