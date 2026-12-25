package com.nuvio.app.features.player.anime

import com.nuvio.app.features.player.AnimeEnhancementStatus
import com.nuvio.app.features.player.AnimeSharpenModeQuality
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MpvUserShaderTest {
    private fun shader(name: String): List<MpvUserShaderPass> =
        MpvUserShaderParser.parse(File("src/androidMain/assets/anime4k/$name").readText())

    private val upscale = MpvUserShaderParser.parse(
        AnimeShaders.withMinimumUpscaleTarget(
            File("src/androidMain/assets/anime4k/Anime4K_Upscale_CNN_x2_S.glsl").readText(),
        ),
    )
    private val restore = shader("Anime4K_Restore_CNN_S.glsl")
    private val finalSharpen = shader("Nuvio_Line_Sharpen.glsl")
    private val darken = shader("Anime4K_Darken_HQ.glsl")
    private val thin = shader("Anime4K_Thin_HQ.glsl")

    @Test
    fun parsesBundledAnime4kShaders() {
        assertEquals(5, upscale.size)
        assertEquals(4, restore.size)
        assertEquals(listOf("MAIN", "conv2d_last_tf"), upscale.last().binds)
        assertEquals("MAIN", upscale.last().save)
        assertEquals("conv2d_last_tf.w 2 *", upscale.last().width)
        assertTrue(upscale.all { it.condition.orEmpty().endsWith("* + 1440 MAIN.w / 1.200 > 2560 MAIN.h / 1.200 > * + 0 >") })
        assertTrue(upscale.all { it.hook == "MAIN" && it.body.contains("vec4 hook()") })
        assertTrue(restore.none { it.body.contains("//!") })
    }

    @Test
    fun upscalesSmallVideoTwiceWhenTheScreenIsLarger() {
        val plan = AnimeShaderEffect.planFor(restore + upscale, 1280, 720, 2400, 1080)
        assertEquals(9, plan.passes.size)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
        assertEquals("MAIN", plan.passes[3].target)
        assertEquals(MpvTextureSize(1280, 720), plan.passes[3].size)
    }

    @Test
    fun upscales1080pTo1440pOnA1080pScreen() {
        val upscaleOnly = AnimeShaderEffect.planFor(upscale, 1920, 1080, 2400, 1080)
        assertEquals(5, upscaleOnly.passes.size)
        assertEquals(MpvTextureSize(3840, 2160), upscaleOnly.passes.last().size)
        assertEquals(MpvTextureSize(2560, 1440), upscaleOnly.outputSize)

        val withRestore = AnimeShaderEffect.planFor(restore + upscale, 1920, 1080, 2400, 1080)
        assertEquals(9, withRestore.passes.size)
        assertEquals(MpvTextureSize(2560, 1440), withRestore.outputSize)
    }

    @Test
    fun upscales1080pTo1440pOnA1440pScreen() {
        val plan = AnimeShaderEffect.planFor(upscale, 1920, 1080, 3200, 1440)
        assertEquals(5, plan.passes.size)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
    }

    @Test
    fun keepsScreenSizedUpscaleOnLargerDisplays() {
        val plan = AnimeShaderEffect.planFor(upscale, 1280, 720, 3840, 2160)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
        val fullHd = AnimeShaderEffect.planFor(upscale, 1920, 1080, 3840, 2160)
        assertEquals(MpvTextureSize(3840, 2160), fullHd.outputSize)
    }

    @Test
    fun skipsUpscaleAt1440pAndAbove() {
        val qhd = AnimeShaderEffect.planFor(upscale, 2560, 1440, 2400, 1080)
        assertTrue(qhd.passes.isEmpty())
        assertEquals(MpvTextureSize(2560, 1440), qhd.outputSize)

        val uhdSharpenOnly = AnimeShaderEffect.planFor(restore + upscale, 3840, 2160, 2400, 1080)
        assertEquals(4, uhdSharpenOnly.passes.size)
        assertEquals(MpvTextureSize(3840, 2160), uhdSharpenOnly.outputSize)
    }

    @Test
    fun upscalesPortrait1080pTo1440p() {
        val plan = AnimeShaderEffect.planFor(upscale, 1080, 1920, 2400, 1080)
        assertEquals(5, plan.passes.size)
        assertEquals(MpvTextureSize(1440, 2560), plan.outputSize)
    }

    @Test
    fun keepsVideoOpaqueOnlyForPassesThatWriteMain() {
        val plan = AnimeShaderEffect.planFor(upscale, 1280, 720, 2400, 1080)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
        assertTrue(animePassFragmentShader(plan.passes.first()).contains("nuvioFragColor = hook();"))
        assertTrue(animePassFragmentShader(plan.passes.last()).contains("nuvioFragColor = vec4(hook().rgb, 1.0);"))
        assertTrue(animePassFragmentShader(plan.passes.last()).contains("#define MAIN_tex(pos) texture(MAIN_raw, vec2((pos).x, 1.0 - (pos).y))"))
    }

    @Test
    fun reportsWhatActuallyRuns() {
        val both = AnimeShaderEffect.planFor(restore + upscale, 1920, 1080, 2400, 1080)
            .toAnimeEnhancementStatus(MpvTextureSize(1920, 1080), restore, upscale)
        assertEquals(AnimeEnhancementStatus(true, true, 1920, 1080, 2560, 1440), both)

        val sharpenOnly = AnimeShaderEffect.planFor(restore + upscale, 2560, 1440, 2400, 1080)
            .toAnimeEnhancementStatus(MpvTextureSize(2560, 1440), restore, upscale)
        assertEquals(AnimeEnhancementStatus(true, false, 2560, 1440, 2560, 1440), sharpenOnly)

        val nothing = AnimeShaderEffect.planFor(upscale, 2560, 1440, 2400, 1080)
            .toAnimeEnhancementStatus(MpvTextureSize(2560, 1440), emptyList(), upscale)
        assertNull(nothing)
    }

    @Test
    fun ignoresStatusClearsFromReplacedPrograms() {
        val updates = mutableListOf<AnimeEnhancementStatus?>()
        val tracker = AnimeShaderStatusTracker { updates += it }
        val oldProgram = Any()
        val newProgram = Any()
        val status = AnimeEnhancementStatus(true, false, 1920, 1080, 1920, 1080)
        tracker.publish(oldProgram, status)
        tracker.publish(newProgram, status)
        tracker.clear(oldProgram)
        assertEquals(listOf<AnimeEnhancementStatus?>(status), updates)
        tracker.clear(newProgram)
        assertEquals(listOf(status, null), updates)
    }

    @Test
    fun runsTheLineSharpenerAfterTheUpscaler() {
        assertEquals(1, finalSharpen.size)
        assertEquals(listOf("HOOKED"), finalSharpen.single().binds)
        val plan = AnimeShaderEffect.planFor(restore + upscale + finalSharpen, 1920, 1080, 2400, 1080)
        assertEquals(10, plan.passes.size)
        assertEquals(finalSharpen.single(), plan.passes.last().pass)
        assertEquals(listOf("MAIN"), plan.passes.last().binds)
        assertEquals(MpvTextureSize(3840, 2160), plan.passes.last().size)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
        assertTrue(animePassFragmentShader(plan.passes.last()).contains("nuvioFragColor = vec4(hook().rgb, 1.0);"))

        val sharpenOnly = AnimeShaderEffect.planFor(restore + finalSharpen, 1920, 1080, 2400, 1080)
        assertEquals(5, sharpenOnly.passes.size)
        assertEquals(MpvTextureSize(1920, 1080), sharpenOnly.outputSize)
        assertEquals(
            AnimeEnhancementStatus(true, false, 1920, 1080, 1920, 1080),
            sharpenOnly.toAnimeEnhancementStatus(MpvTextureSize(1920, 1080), restore + finalSharpen, emptyList()),
        )
    }

    @Test
    fun runsTheFullLineSharpenChainAroundTheUpscaler() {
        assertEquals(5, darken.size)
        assertEquals(8, thin.size)
        val chain = restore + darken + thin + upscale + finalSharpen
        val plan = AnimeShaderEffect.planFor(chain, 1920, 1080, 2400, 1080)
        assertEquals(chain.size, plan.passes.size)
        assertEquals(MpvTextureSize(1920, 1080), plan.passes[restore.size + darken.size + thin.size - 1].size)
        assertEquals(MpvTextureSize(3840, 2160), plan.passes.last().size)
        assertEquals(MpvTextureSize(2560, 1440), plan.outputSize)
        assertEquals(
            AnimeEnhancementStatus(true, true, 1920, 1080, 2560, 1440),
            plan.toAnimeEnhancementStatus(MpvTextureSize(1920, 1080), restore + darken + thin + finalSharpen, upscale),
        )
    }

    private fun chainPlan(preset: Int, width: Int, height: Int, outputWidth: Int, outputHeight: Int): MpvShaderPlan {
        val passes = AnimeShaders.chain(preset, AnimeSharpenModeQuality).flatMap { shader ->
            val source = File("src/androidMain/assets/anime4k/${shader.asset}").readText()
            MpvUserShaderParser.parse(if (shader.minimumTarget) AnimeShaders.withMinimumUpscaleTarget(source) else source)
        }
        return MpvUserShaderParser.plan(passes, MpvTextureSize(width, height), MpvTextureSize(outputWidth, outputHeight))
    }

    private fun MpvShaderPlan.sizesOf(description: String): List<MpvTextureSize> =
        passes.filter { it.pass.description.contains(description, ignoreCase = true) }.map { it.size }

    @Test
    fun sharpPresetRestoresAtScreenSizeInsteadOf4k() {
        // 1080p on a 2772x1280 phone: the screen is only 1.19 times larger than the video.
        val plan = chainPlan(preset = 3, width = 1920, height = 1080, outputWidth = 2276, outputHeight = 1280)
        assertEquals(listOf(MpvTextureSize(2276, 1280)), plan.sizesOf("Nuvio-Downscale-Output"))
        assertEquals(MpvTextureSize(2276, 1280), plan.outputSize)
        val afterDownscale = plan.passes.dropWhile { it.pass.description != "Nuvio-Downscale-Output" }
        assertEquals(1 + restore.size + finalSharpen.size, afterDownscale.size)
        assertTrue(afterDownscale.all { it.size == MpvTextureSize(2276, 1280) })
    }

    @Test
    fun mediumPresetsUpscaleOnceForSmallerRatiosAndTwiceForLargeOnes() {
        val hd = chainPlan(preset = 2, width = 1280, height = 720, outputWidth = 2276, outputHeight = 1280)
        assertEquals(MpvTextureSize(2276, 1280), hd.outputSize)
        assertTrue(hd.passes.none { it.size.width > 2560 })

        val sd = chainPlan(preset = 3, width = 854, height = 480, outputWidth = 2277, outputHeight = 1280)
        assertEquals(1, sd.sizesOf("AutoDownscalePre-x4").size)
        assertTrue(sd.sizesOf("Nuvio-Downscale-Output").isEmpty())
        assertTrue(sd.outputSize.width in 2276..2278)
    }

    @Test
    fun mediumPresetsDoNotUpscaleAgainOnA1080pScreen() {
        listOf(2, 3).forEach { preset ->
            val plan = chainPlan(preset, width = 1920, height = 1080, outputWidth = 1920, outputHeight = 1080)
            assertEquals(MpvTextureSize(1920, 1080), plan.outputSize)
            assertEquals(1, plan.passes.count { it.size == MpvTextureSize(3840, 2160) })
        }
    }

    @Test
    fun presetsUseDistinctFilesForDistinctSources() {
        (0..3).forEach { preset ->
            val chain = AnimeShaders.chain(preset, AnimeSharpenModeQuality)
            assertEquals(chain.size, chain.map { it.fileName }.distinct().size)
        }
        assertTrue(AnimeShaders.chain(0, AnimeSharpenModeQuality).isEmpty())
    }

    @Test
    fun fitsPortraitVideoToTheDisplay() {
        assertEquals(
            MpvTextureSize(1080, 1920),
            AnimeShaderEffect.fitToDisplay(MpvTextureSize(540, 960), 2400, 1080),
        )
    }

    @Test
    fun evaluatesMpvExpressions() {
        val sizes = mapOf("MAIN" to (1280f to 720f), "OUTPUT" to (2560f to 1440f))
        val lookup = { name: String, dimension: Char ->
            sizes[name]?.let { if (dimension == 'w') it.first else it.second }
        }
        assertEquals(1f, MpvUserShaderParser.evaluate("OUTPUT.w MAIN.w / 1.200 > OUTPUT.h MAIN.h / 1.200 > *", lookup))
        assertEquals(2560f, MpvUserShaderParser.evaluate("MAIN.width 2 *", lookup))
        assertEquals(0f, MpvUserShaderParser.evaluate("1 !", lookup))
        assertNull(MpvUserShaderParser.evaluate("MISSING.w", lookup))
        assertNull(MpvUserShaderParser.evaluate("1 +", lookup))
    }

    @Test
    fun rejectsUnsupportedDirectives() {
        assertFailsWith<IllegalArgumentException> {
            MpvUserShaderParser.parse("//!TEXTURE LUT\n//!SIZE 4 4\n//!HOOK MAIN\nvec4 hook() { return vec4(0.0); }\n")
        }
    }
}
