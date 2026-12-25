package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.player_anime_sharpen_mode_quality
import nuvio.composeapp.generated.resources.player_anime_sharpen_mode_balanced
import nuvio.composeapp.generated.resources.player_anime_sharpen_mode_performance
import nuvio.composeapp.generated.resources.player_anime_sharpen_mode_desc
import nuvio.composeapp.generated.resources.player_anime_sharpen_mode_title
import nuvio.composeapp.generated.resources.action_close
import nuvio.composeapp.generated.resources.player_anime4k_badge_sharpen
import nuvio.composeapp.generated.resources.player_anime4k_badge_upscale
import nuvio.composeapp.generated.resources.player_anime4k_status_active
import nuvio.composeapp.generated.resources.player_anime4k_status_inactive
import nuvio.composeapp.generated.resources.player_anime4k_status_off
import nuvio.composeapp.generated.resources.player_anime4k_title
import nuvio.composeapp.generated.resources.player_anime_limit_dropped_frames
import nuvio.composeapp.generated.resources.player_anime_limit_exoplayer
import nuvio.composeapp.generated.resources.player_anime_limit_heat
import nuvio.composeapp.generated.resources.player_anime_limit_resolution
import nuvio.composeapp.generated.resources.player_anime_preset_title
import nuvio.composeapp.generated.resources.player_anime_scope_all_media
import nuvio.composeapp.generated.resources.player_anime_scope_all_media_desc
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min

@Composable
internal fun animeEnhancementSummary(status: AnimeEnhancementStatus): String {
    val parts = buildList {
        if (status.upscale) {
            add(
                stringResource(
                    Res.string.player_anime4k_badge_upscale,
                    min(status.sourceWidth, status.sourceHeight),
                    min(status.outputWidth, status.outputHeight),
                ),
            )
        }
        if (status.lineSharpen) add(stringResource(Res.string.player_anime4k_badge_sharpen))
    }
    return parts.joinToString(" · ")
}

@Composable
internal fun AnimeEnhancementBadge(
    status: AnimeEnhancementStatus?,
    modifier: Modifier = Modifier,
) {
    if (status == null) return
    Text(
        text = "${stringResource(Res.string.player_anime4k_title)} · ${animeEnhancementSummary(status)}",
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
internal fun AnimeEnhancementPanel(
    visible: Boolean,
    settings: PlayerSettingsUiState,
    status: AnimeEnhancementStatus?,
    onDismiss: () -> Unit,
    limit: AnimeEnhancementLimit? = null,
    modifier: Modifier = Modifier,
) {
    PlayerSidePanel(
        visible = visible,
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            PlayerPanelHeader(
                title = stringResource(Res.string.player_anime4k_title),
            ) {
                PlayerDialogButton(
                    label = stringResource(Res.string.action_close),
                    onClick = onDismiss,
                )
            }

            Spacer(Modifier.height(8.dp))

            val preset = AnimeUpscalerPreset.entries[settings.animePresetIndex]
            Text(
                text = when {
                    status != null -> stringResource(Res.string.player_anime4k_status_active, animeEnhancementSummary(status))
                    preset != AnimeUpscalerPreset.Off -> stringResource(Res.string.player_anime4k_status_inactive)
                    else -> stringResource(Res.string.player_anime4k_status_off)
                },
                color = if (status != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            )
            if (limit != null && preset != AnimeUpscalerPreset.Off) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(limit.messageRes),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OptionGroup(
                    title = stringResource(Res.string.player_anime_preset_title),
                    options = AnimeUpscalerPreset.entries,
                    selected = preset,
                    label = { it.localizedLabel() },
                    description = { it.localizedDescription() },
                    onSelect = { PlayerSettingsRepository.setAnimePresetIndex(it.ordinal) },
                )
                if (preset == AnimeUpscalerPreset.Fast) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(Res.string.player_anime_sharpen_mode_title),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(Res.string.player_anime_sharpen_mode_desc),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf(
                                AnimeSharpenModePerformance to Res.string.player_anime_sharpen_mode_performance,
                                AnimeSharpenModeBalanced to Res.string.player_anime_sharpen_mode_balanced,
                                AnimeSharpenModeQuality to Res.string.player_anime_sharpen_mode_quality,
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.androidAnimeSharpenMode == mode,
                                    onClick = { PlayerSettingsRepository.setAndroidAnimeSharpenMode(mode) },
                                    label = { Text(stringResource(label)) },
                                )
                            }
                        }
                    }
                }
                ToggleRow(
                    title = stringResource(Res.string.player_anime_scope_all_media),
                    description = stringResource(Res.string.player_anime_scope_all_media_desc),
                    checked = settings.animeAllMedia,
                    onCheckedChange = PlayerSettingsRepository::setAnimeAllMedia,
                )
            }
        }
    }
}

private val AnimeEnhancementLimit.messageRes: StringResource
    get() = when (this) {
        AnimeEnhancementLimit.Resolution -> Res.string.player_anime_limit_resolution
        AnimeEnhancementLimit.DroppedFrames -> Res.string.player_anime_limit_dropped_frames
        AnimeEnhancementLimit.Heat -> Res.string.player_anime_limit_heat
        AnimeEnhancementLimit.ExoPlayer -> Res.string.player_anime_limit_exoplayer
    }
