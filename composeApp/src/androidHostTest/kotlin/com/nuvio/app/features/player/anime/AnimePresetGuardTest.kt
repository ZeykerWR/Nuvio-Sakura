package com.nuvio.app.features.player.anime

import com.nuvio.app.features.player.AnimeEnhancementLimit
import com.nuvio.app.features.player.anime.AnimePresetGuard.Decision
import com.nuvio.app.features.player.anime.AnimePresetGuard.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnimePresetGuardTest {
    private fun sample(
        dropped: Long? = 0,
        highResolution: Boolean = false,
        steady: Boolean = true,
        thermal: Int = 0,
    ) = Sample(highResolution, dropped, steady, thermal)

    @Test
    fun keepsTheRequestedPresetWhilePlaybackIsHealthy() {
        val guard = AnimePresetGuard(3)
        repeat(20) { assertEquals(Decision(3, null), guard.update(sample(dropped = it * 3L))) }
    }

    @Test
    fun usesFastAbove1080p() {
        assertEquals(Decision(1, AnimeEnhancementLimit.Resolution), AnimePresetGuard(3).update(sample(highResolution = true)))
        assertEquals(Decision(1, null), AnimePresetGuard(1).update(sample(highResolution = true)))
        assertFalse(AnimePresetGuard.isHighResolution(1920, 1080))
        assertFalse(AnimePresetGuard.isHighResolution(1080, 1920))
        assertTrue(AnimePresetGuard.isHighResolution(2560, 1440))
        assertTrue(AnimePresetGuard.isHighResolution(1440, 1080).not())
    }

    @Test
    fun lowersOneStepAfterSustainedDropsAndStaysThere() {
        val guard = AnimePresetGuard(3)
        assertEquals(3, guard.update(sample(dropped = 0)).preset)
        assertEquals(3, guard.update(sample(dropped = 10)).preset)
        assertEquals(Decision(2, AnimeEnhancementLimit.DroppedFrames), guard.update(sample(dropped = 20)))
        // The change itself drops frames; that sample is only a baseline.
        assertEquals(2, guard.update(sample(dropped = 60)).preset)
        repeat(20) { assertEquals(2, guard.update(sample(dropped = 60)).preset) }
    }

    @Test
    fun ignoresASingleSpikeSeeksAndCounterResets() {
        val guard = AnimePresetGuard(3)
        guard.update(sample(dropped = 0))
        guard.update(sample(dropped = 50))
        assertEquals(3, guard.update(sample(dropped = 50)).preset)
        guard.update(sample(dropped = 90))
        guard.update(sample(dropped = 130, steady = false))
        assertEquals(3, guard.update(sample(dropped = 170)).preset)
        assertEquals(3, guard.update(sample(dropped = 0)).preset)
    }

    @Test
    fun turnsOffWhenFastCannotKeepUp() {
        val guard = AnimePresetGuard(1)
        guard.update(sample(dropped = 0))
        guard.update(sample(dropped = 10))
        assertEquals(Decision(0, AnimeEnhancementLimit.DroppedFrames), guard.update(sample(dropped = 20)))
    }

    @Test
    fun lowersWithHeatAndRecoversAfterCoolingDown() {
        val guard = AnimePresetGuard(3)
        assertEquals(Decision(2, AnimeEnhancementLimit.Heat), guard.update(sample(thermal = 2)))
        assertEquals(Decision(0, AnimeEnhancementLimit.Heat), guard.update(sample(thermal = 3)))
        repeat(AnimePresetGuard.COOL_SAMPLES_TO_RECOVER - 1) {
            assertEquals(0, guard.update(sample()).preset)
        }
        assertEquals(Decision(3, null), guard.update(sample()))
    }
}
