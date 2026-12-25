package com.nuvio.app.features.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.Chip
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.features.anilist.AnimeSeason
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SeasonsScreen(
    browser: SeasonBrowser,
    actions: DiscoveryPosterActions,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val selection by browser.selection.collectAsStateWithLifecycle()
    val state by browser.pager.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(browser) {
        browser.load()
        onPauseOrDispose { }
    }
    val isFuture = SeasonOfYear(selection.year, selection.season ?: AnimeSeason.FALL).isAfter(browser.current)
    DiscoveryScreenScaffold(
        title = stringResource(Res.string.discovery_seasons_title),
        pager = browser.pager,
        state = state,
        sections = if (state.cards.isEmpty()) emptyList() else listOf(DiscoverySection("season", null, state.cards)),
        emptyMessage = stringResource(
            if (isFuture) Res.string.discovery_empty_future else Res.string.discovery_empty_season,
        ),
        detail = { it.catalogDetail() },
        actions = actions,
        onBack = onBack,
        modifier = modifier,
    ) { side -> SeasonControls(selection, browser.years, browser::select, side) }
}

private fun SeasonOfYear.isAfter(other: SeasonOfYear): Boolean =
    compareValuesBy(this, other, { it.year }, { it.season }) > 0

@Composable
private fun SeasonControls(
    selection: SeasonSelection,
    years: IntRange,
    onSelect: (SeasonSelection) -> Unit,
    side: PaddingValues,
) {
    Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8)) {
        YearStepper(
            year = selection.year,
            years = years,
            onYearChange = { onSelect(selection.copy(year = it)) },
            modifier = Modifier.padding(side),
        )
        ChipRow(side) {
            Chip(
                label = stringResource(Res.string.discovery_whole_year),
                selected = selection.season == null,
                onClick = { onSelect(selection.copy(season = null)) },
            )
            AnimeSeason.entries.forEach { season ->
                Chip(
                    label = stringResource(season.label),
                    selected = selection.season == season,
                    onClick = { onSelect(selection.copy(season = season)) },
                )
            }
        }
        ChipRow(side) {
            DiscoveryFormatFilter.entries.forEach { format ->
                Chip(
                    label = stringResource(format.label),
                    selected = selection.format == format,
                    onClick = { onSelect(selection.copy(format = format)) },
                )
            }
        }
    }
}
