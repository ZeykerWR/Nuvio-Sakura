package com.nuvio.app.features.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.Chip
import com.nuvio.app.core.ui.NuvioTokens
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun UpcomingScreen(
    browser: UpcomingBrowser,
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
    val today = browser.day
    val sections = remember(state.cards, selection) { upcomingSections(state.cards, selection) }
    DiscoveryScreenScaffold(
        title = stringResource(Res.string.discovery_upcoming_title),
        pager = browser.pager,
        state = state,
        sections = sections.map { DiscoverySection(it.group.toString(), upcomingGroupLabel(it.group, today), it.cards) },
        emptyMessage = stringResource(Res.string.discovery_empty_future),
        detail = { it.premiereDetail(today) },
        actions = actions,
        onBack = onBack,
        modifier = modifier,
    ) { side ->
        Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8)) {
            ChipRow(side) {
                UpcomingWindow.entries.forEach { window ->
                    Chip(
                        label = upcomingWindowLabel(window, today),
                        selected = selection.window == window,
                        onClick = { browser.select(selection.copy(window = window)) },
                    )
                }
            }
            ChipRow(side) {
                Chip(
                    label = stringResource(Res.string.discovery_most_anticipated),
                    selected = selection.mostAnticipated,
                    onClick = { browser.select(selection.copy(mostAnticipated = !selection.mostAnticipated)) },
                )
                UpcomingFilter.entries.forEach { filter ->
                    Chip(
                        label = stringResource(filter.label),
                        selected = selection.filter == filter,
                        onClick = { browser.select(selection.copy(filter = filter)) },
                    )
                }
            }
        }
    }
}
