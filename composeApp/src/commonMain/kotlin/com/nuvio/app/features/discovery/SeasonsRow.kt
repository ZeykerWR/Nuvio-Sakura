package com.nuvio.app.features.discovery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.Chip
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.withVerticalBar
import com.nuvio.app.features.anilist.AnimeSeason
import com.nuvio.app.features.home.components.homeSectionHorizontalPaddingForWidth
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The four seasons of [year], for Home and Explore. [onOpen] receives null for the whole year. */
@Composable
internal fun SeasonsRow(
    year: Int,
    years: IntRange,
    current: SeasonOfYear,
    onYearChange: (Int) -> Unit,
    onOpen: (year: Int, season: AnimeSeason?) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val side = homeSectionHorizontalPaddingForWidth(maxWidth.value)
        val cardWidth = seasonCardWidth(maxWidth, side)
        Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = side),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.discovery_seasons_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.nuvio.colors.textPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    YearStepper(year, years, onYearChange)
                    Chip(
                        label = stringResource(Res.string.discovery_whole_year),
                        selected = false,
                        onClick = { onOpen(year, null) },
                        modifier = Modifier.padding(start = NuvioTokens.Space.s8),
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = side).withVerticalBar(),
                horizontalArrangement = Arrangement.spacedBy(CardGap),
            ) {
                items(AnimeSeason.entries, key = { it.name }) { season ->
                    SeasonCard(
                        season = season,
                        year = year,
                        isCurrent = current == SeasonOfYear(year, season),
                        onClick = { onOpen(year, season) },
                        modifier = Modifier.width(cardWidth),
                    )
                }
            }
        }
    }
}

/** Phones let the next card show. Four cards fit once each one stays readable. */
internal fun seasonCardWidth(available: Dp, side: Dp): Dp {
    val four = (available - side * 2 - CardGap * 3) / 4
    return if (four >= MinCardWidth) four else minOf((available - side) * 0.72f, 300.dp)
}

@Composable
private fun SeasonCard(
    season: AnimeSeason,
    year: Int,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(rememberPosterCardStyleUiState().cornerRadiusDp.dp)
    var isFocused by remember { mutableStateOf(false) }
    val spokenName = seasonWithYear(season, year)
    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(shape)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (isFocused) Modifier.border(NuvioTokens.Border.medium, SakuraPink, shape) else Modifier),
    ) {
        Image(
            painter = painterResource(season.art),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(Modifier.matchParentSize().background(CardScrim))
        if (isCurrent) {
            Text(
                text = stringResource(Res.string.discovery_current_season),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(NuvioTokens.Space.s10)
                    .background(SakuraPink, CircleShape)
                    .padding(horizontal = NuvioTokens.Space.s8, vertical = NuvioTokens.Space.s2),
                style = MaterialTheme.typography.labelMedium,
                color = OnSakuraPink,
            )
        }
        Row(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(NuvioTokens.Space.s12),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(season.label),
                modifier = Modifier.weight(1f).semantics { contentDescription = spokenName },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = season.kanji,
                modifier = Modifier.clearAndSetSemantics { },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

private val CardGap = 12.dp
private val MinCardWidth = 160.dp
private val SakuraPink = Color(0xFFF8AFC8)
private val OnSakuraPink = Color(0xFF3B0D1E)
private val CardScrim = Brush.verticalGradient(
    0f to Color.Transparent,
    0.4f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.78f),
)
