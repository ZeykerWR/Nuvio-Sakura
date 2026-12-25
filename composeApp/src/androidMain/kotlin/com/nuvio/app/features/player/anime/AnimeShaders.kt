package com.nuvio.app.features.player.anime

import android.content.Context
import android.os.Build
import android.util.Log
import android.view.WindowManager
import androidx.media3.common.Effect
import androidx.media3.common.util.UnstableApi
import com.nuvio.app.features.player.AnimeEnhancementStatus
import com.nuvio.app.features.player.AnimeSharpenModeBalanced
import com.nuvio.app.features.player.AnimeSharpenModePerformance
import com.nuvio.app.features.player.AnimeUpscalerPreset
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal object AnimeShaders {
    private const val TAG = "AnimeShaders"
    private const val ASSET_DIR = "anime4k"
    private const val CLAMP_SHADER = "Anime4K_Clamp_Highlights.glsl"
    private const val RESTORE_SHADER = "Anime4K_Restore_CNN_S.glsl"
    private const val RESTORE_MEDIUM_SHADER = "Anime4K_Restore_CNN_M.glsl"
    private const val DARKEN_SHADER = "Anime4K_Darken_HQ.glsl"
    private const val THIN_SHADER = "Anime4K_Thin_HQ.glsl"
    private const val UPSCALE_SHADER = "Anime4K_Upscale_CNN_x2_S.glsl"
    private const val UPSCALE_MEDIUM_SHADER = "Anime4K_Upscale_CNN_x2_M.glsl"
    private const val DOWNSCALE_OUTPUT_SHADER = "Nuvio_Downscale_Output.glsl"
    private const val DOWNSCALE_X4_SHADER = "Anime4K_AutoDownscalePre_x4.glsl"
    private const val FINAL_SHARPEN_SHADER = "Nuvio_Line_Sharpen.glsl"
    private const val UPSCALE_CONDITION = "//!WHEN OUTPUT.w MAIN.w / 1.200 > OUTPUT.h MAIN.h / 1.200 > *"
    const val MINIMUM_UPSCALE_LONG_SIDE = 2560
    const val MINIMUM_UPSCALE_SHORT_SIDE = 1440

    enum class Role { Sharpen, Upscale, Helper }

    /** [minimumTarget] makes the upscaler run up to 1440p even on a smaller screen. */
    data class ChainShader(val asset: String, val role: Role, val minimumTarget: Boolean = false) {
        val fileName: String
            get() = if (minimumTarget) asset.removeSuffix(".glsl") + "_min1440.glsl" else asset
    }

    /** The shaders of [preset] in the order they run. */
    fun chain(preset: Int, sharpenMode: Int): List<ChainShader> = when (preset) {
        AnimeUpscalerPreset.Fast.ordinal -> fastSharpenChain(sharpenMode) + listOf(
            ChainShader(UPSCALE_SHADER, Role.Upscale, minimumTarget = true),
            ChainShader(FINAL_SHARPEN_SHADER, Role.Sharpen),
        )
        AnimeUpscalerPreset.SoftClear.ordinal -> mediumChain + ChainShader(UPSCALE_SHADER, Role.Upscale)
        AnimeUpscalerPreset.SharpDetailed.ordinal -> mediumChain + listOf(
            ChainShader(RESTORE_SHADER, Role.Sharpen),
            ChainShader(UPSCALE_SHADER, Role.Upscale),
            ChainShader(FINAL_SHARPEN_SHADER, Role.Sharpen),
        )
        else -> emptyList()
    }

    private fun fastSharpenChain(sharpenMode: Int): List<ChainShader> =
        when (sharpenMode) {
            AnimeSharpenModePerformance -> emptyList()
            AnimeSharpenModeBalanced -> listOf(RESTORE_SHADER)
            else -> listOf(RESTORE_SHADER, DARKEN_SHADER, THIN_SHADER)
        }.map { ChainShader(it, Role.Sharpen) }

    // The first upscale is reduced to the screen size before anything else runs. Without that, 1080p
    // on a screen up to 1.2 times larger would keep the following passes working on a 4K image.
    private val mediumChain = listOf(
        ChainShader(CLAMP_SHADER, Role.Helper),
        ChainShader(RESTORE_MEDIUM_SHADER, Role.Sharpen),
        ChainShader(UPSCALE_MEDIUM_SHADER, Role.Upscale, minimumTarget = true),
        ChainShader(DOWNSCALE_OUTPUT_SHADER, Role.Helper),
        ChainShader(DOWNSCALE_X4_SHADER, Role.Helper),
    )

    fun mpvShaderPaths(context: Context, preset: Int, sharpenMode: Int): List<String> {
        val chain = chain(preset, sharpenMode)
        if (chain.isEmpty()) return emptyList()
        val directory = File(context.filesDir, ASSET_DIR)
        return runCatching {
            directory.mkdirs()
            chain.map { shader ->
                val bytes = shaderSource(context, shader).toByteArray()
                val file = File(directory, shader.fileName)
                if (!file.exists() || !file.readBytes().contentEquals(bytes)) {
                    file.writeBytes(bytes)
                }
                file.absolutePath
            }
        }.onFailure { error ->
            Log.w(TAG, "Unable to prepare anime shaders for libmpv", error)
        }.getOrDefault(emptyList())
    }

    @UnstableApi
    fun exoVideoEffects(
        context: Context,
        sharpenMode: Int,
        statusTracker: AnimeShaderStatusTracker? = null,
    ): List<Effect> {
        return runCatching {
            val (longSide, shortSide) = displaySize(context)
            val passes = orderedPasses(context, AnimeUpscalerPreset.Fast.ordinal, sharpenMode)
            listOf<Effect>(
                AnimeShaderEffect(
                    passes = passes.ordered,
                    sharpenPasses = passes.sharpen,
                    upscalePasses = passes.upscale,
                    displayLongSide = longSide,
                    displayShortSide = shortSide,
                    statusTracker = statusTracker,
                ),
            )
        }.onFailure { error ->
            Log.w(TAG, "Unable to prepare anime shaders for ExoPlayer", error)
        }.getOrDefault(emptyList())
    }

    fun mpvStatus(
        context: Context,
        preset: Int,
        sharpenMode: Int,
        videoWidth: Int,
        videoHeight: Int,
        outputWidth: Int,
        outputHeight: Int,
    ): AnimeEnhancementStatus? {
        if (preset <= 0) return null
        if (videoWidth <= 0 || videoHeight <= 0 || outputWidth <= 0 || outputHeight <= 0) return null
        return runCatching {
            val passes = orderedPasses(context, preset, sharpenMode)
            val input = MpvTextureSize(videoWidth, videoHeight)
            MpvUserShaderParser
                .plan(passes.ordered, input, fitToOutput(input, outputWidth, outputHeight))
                .toAnimeEnhancementStatus(input, passes.sharpen, passes.upscale)
        }.getOrNull()
    }

    private fun fitToOutput(input: MpvTextureSize, outputWidth: Int, outputHeight: Int): MpvTextureSize {
        val scale = min(outputWidth.toFloat() / input.width, outputHeight.toFloat() / input.height)
        return MpvTextureSize((input.width * scale).roundToInt(), (input.height * scale).roundToInt())
    }

    private class OrderedPasses(
        val ordered: List<MpvUserShaderPass>,
        val sharpen: List<MpvUserShaderPass>,
        val upscale: List<MpvUserShaderPass>,
    )

    private fun orderedPasses(context: Context, preset: Int, sharpenMode: Int): OrderedPasses {
        val passes = chain(preset, sharpenMode).map { shader -> shader.role to parsedShader(context, shader) }
        fun ofRole(role: Role) = passes.filter { it.first == role }.flatMap { it.second }
        return OrderedPasses(
            ordered = passes.flatMap { it.second },
            sharpen = ofRole(Role.Sharpen),
            upscale = ofRole(Role.Upscale),
        )
    }

    private val parsedShaders = mutableMapOf<ChainShader, List<MpvUserShaderPass>>()

    @Synchronized
    private fun parsedShader(context: Context, shader: ChainShader): List<MpvUserShaderPass> =
        parsedShaders.getOrPut(shader) { MpvUserShaderParser.parse(shaderSource(context, shader)) }

    private fun shaderSource(context: Context, shader: ChainShader): String {
        val source = context.assets.open("$ASSET_DIR/${shader.asset}").bufferedReader().use { it.readText() }
        return if (shader.minimumTarget) withMinimumUpscaleTarget(source) else source
    }

    fun withMinimumUpscaleTarget(source: String): String {
        val long = MINIMUM_UPSCALE_LONG_SIDE
        val short = MINIMUM_UPSCALE_SHORT_SIDE
        val condition = "$UPSCALE_CONDITION " +
            "$long MAIN.w / 1.200 > $short MAIN.h / 1.200 > * + " +
            "$short MAIN.w / 1.200 > $long MAIN.h / 1.200 > * + 0 >"
        return source.replace(UPSCALE_CONDITION + "\n", condition + "\n")
    }

    private fun displaySize(context: Context): Pair<Int, Int> {
        val (width, height) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = context.getSystemService(WindowManager::class.java)?.maximumWindowMetrics?.bounds
            if (bounds != null) {
                bounds.width() to bounds.height()
            } else {
                context.resources.displayMetrics.let { it.widthPixels to it.heightPixels }
            }
        } else {
            context.resources.displayMetrics.let { it.widthPixels to it.heightPixels }
        }
        return max(width, height) to min(width, height)
    }
}
