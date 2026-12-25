package com.nuvio.app.features.player.anime

import com.nuvio.app.features.player.AnimeEnhancementLimit

/**
 * Decides which Anime4K preset really runs. It lowers the requested preset when the video is above
 * 1080p, when frames are being dropped, or when the device is hot. The saved setting never changes.
 *
 * Call [update] once per [SAMPLE_INTERVAL_MS].
 */
internal class AnimePresetGuard(private val requested: Int) {
    data class Sample(
        val highResolution: Boolean,
        /** Frames dropped since the file was opened, or null when unknown. */
        val droppedFrames: Long?,
        /** Playing normally, so a dropped frame means the device cannot keep up. */
        val steady: Boolean,
        /** A `PowerManager.THERMAL_STATUS_*` value. */
        val thermalStatus: Int,
    )

    data class Decision(val preset: Int, val limit: AnimeEnhancementLimit?)

    private var dropCeiling = PRESET_SHARP
    private var thermalCeiling = PRESET_SHARP
    private var coolSamples = 0
    private var lastDroppedFrames: Long? = null
    private var badSamples = 0
    private var decision = Decision(requested, null)

    fun update(sample: Sample): Decision {
        updateThermalCeiling(sample.thermalStatus)
        updateDropCeiling(sample)

        val resolutionCeiling = if (sample.highResolution) PRESET_FAST else PRESET_SHARP
        val preset = minOf(requested, resolutionCeiling, minOf(dropCeiling, thermalCeiling))
        val limit = when {
            preset >= requested -> null
            thermalCeiling == preset -> AnimeEnhancementLimit.Heat
            dropCeiling == preset -> AnimeEnhancementLimit.DroppedFrames
            else -> AnimeEnhancementLimit.Resolution
        }
        if (preset != decision.preset) resetDropBaseline()
        decision = Decision(preset, limit)
        return decision
    }

    private fun updateThermalCeiling(status: Int) {
        val ceiling = when {
            status >= THERMAL_SEVERE -> PRESET_OFF
            status == THERMAL_MODERATE -> maxOf(PRESET_FAST, requested - 1)
            else -> PRESET_SHARP
        }
        if (ceiling <= thermalCeiling) {
            thermalCeiling = ceiling
            coolSamples = 0
        } else if (++coolSamples >= COOL_SAMPLES_TO_RECOVER) {
            thermalCeiling = ceiling
            coolSamples = 0
        }
    }

    private fun updateDropCeiling(sample: Sample) {
        val dropped = sample.droppedFrames
        if (!sample.steady || dropped == null || decision.preset == PRESET_OFF) {
            resetDropBaseline()
            return
        }
        val previous = lastDroppedFrames
        lastDroppedFrames = dropped
        // The first sample after a change only sets the baseline: compiling shaders drops frames.
        if (previous == null || dropped < previous) return
        if (dropped - previous < DROPPED_FRAMES_PER_SAMPLE) {
            badSamples = 0
        } else if (++badSamples >= BAD_SAMPLES_TO_LOWER) {
            dropCeiling = decision.preset - 1
        }
    }

    private fun resetDropBaseline() {
        lastDroppedFrames = null
        badSamples = 0
    }

    companion object {
        const val SAMPLE_INTERVAL_MS = 5_000L

        const val PRESET_OFF = 0
        const val PRESET_FAST = 1
        const val PRESET_SHARP = 3

        /** About 3% of the frames of a 24 fps video in one sample. */
        const val DROPPED_FRAMES_PER_SAMPLE = 4L
        const val BAD_SAMPLES_TO_LOWER = 2
        const val COOL_SAMPLES_TO_RECOVER = 12

        private const val THERMAL_MODERATE = 2
        private const val THERMAL_SEVERE = 3

        fun isHighResolution(width: Int, height: Int): Boolean =
            maxOf(width, height) > 1920 || minOf(width, height) > 1080
    }
}
