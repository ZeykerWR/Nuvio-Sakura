package com.nuvio.app.features.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.network.NetworkCondition
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import com.nuvio.app.core.ui.NuvioNetworkOfflineCard
import com.nuvio.app.core.ui.NuvioScreenHeader
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import com.nuvio.app.core.ui.withVerticalBar
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.HomeEmptyStateCard
import com.nuvio.app.features.home.components.PosterGridRow
import com.nuvio.app.features.home.components.PosterGridSkeletonRow
import com.nuvio.app.features.home.components.homeSectionHorizontalPaddingForWidth
import com.nuvio.app.features.home.components.rememberPosterGridColumnCount
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

internal data class DiscoverySection(val key: String, val title: String?, val cards: List<DiscoveryCard>)

/** What the host already knows about the library. The same values `CatalogScreen` reads. */
internal data class DiscoveryPosterActions(
    val watchedKeys: Set<String> = emptySet(),
    val fullyWatchedSeriesKeys: Set<String> = emptySet(),
    val onClick: (MetaPreview) -> Unit,
    val onLongClick: ((MetaPreview) -> Unit)? = null,
)

@Composable
internal fun DiscoveryScreenScaffold(
    title: String,
    pager: DiscoveryPager,
    state: DiscoveryUiState,
    sections: List<DiscoverySection>,
    emptyMessage: String,
    detail: @Composable (DiscoveryCard) -> String?,
    actions: DiscoveryPosterActions,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    controls: @Composable (horizontalPadding: PaddingValues) -> Unit,
) {
    val query = state.query
    val listState = remember(query) {
        val scroll = query?.let(pager::scrollOf) ?: DiscoveryScroll()
        LazyListState(scroll.index, scroll.offset)
    }
    if (query != null) {
        LaunchedEffect(listState) {
            snapshotFlow { DiscoveryScroll(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) }
                .collect { pager.saveScroll(query, it) }
        }
    }
    val loadsAhead = state.canLoadMore && !state.isPaused && state.failure == null
    LaunchedEffect(listState, state.nextPage, loadsAhead) {
        if (!loadsAhead) return@LaunchedEffect
        snapshotFlow {
            val layout = listState.layoutInfo
            (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) >= layout.totalItemsCount - ROWS_AHEAD
        }.distinctUntilChanged().filter { it }.collect { pager.loadMore() }
    }

    BoxWithConstraints(modifier.fillMaxSize().background(MaterialTheme.nuvio.colors.background)) {
        val columns = rememberPosterGridColumnCount(maxWidth)
        val sidePadding = homeSectionHorizontalPaddingForWidth(maxWidth.value)
        val side = PaddingValues(horizontal = sidePadding)
        Column(Modifier.fillMaxSize()) {
            NuvioScreenHeader(title = title, modifier = Modifier.padding(horizontal = sidePadding), onBack = onBack)
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = NuvioTokens.Space.s8,
                    bottom = nuvioSafeBottomPadding(NuvioTokens.Space.s28),
                ).withVerticalBar(),
                verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s18),
            ) {
                item(key = "controls") { controls(side) }
                sections.forEach { section ->
                    section.title?.let { heading ->
                        item(key = "title:${section.key}", contentType = "title") {
                            Text(
                                text = heading,
                                modifier = Modifier.padding(side).semantics { heading() },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.nuvio.colors.textPrimary,
                            )
                        }
                    }
                    items(
                        count = (section.cards.size + columns - 1) / columns,
                        key = { row -> "${section.key}:$row" },
                        contentType = { "posters" },
                    ) { row ->
                        val from = row * columns
                        val cards = section.cards.subList(from, minOf(from + columns, section.cards.size))
                        PosterGridRow(
                            items = cards.map { it.toMetaPreview(detail(it)) },
                            columns = columns,
                            modifier = Modifier.padding(side),
                            watchedKeys = actions.watchedKeys,
                            fullyWatchedSeriesKeys = actions.fullyWatchedSeriesKeys,
                            onPosterClick = actions.onClick,
                            onPosterLongClick = actions.onLongClick,
                        )
                    }
                }
                when {
                    state.activity == DiscoveryActivity.LOADING -> items(3, contentType = { "skeleton" }) {
                        PosterGridSkeletonRow(columns = columns, modifier = Modifier.padding(side))
                    }
                    state.activity == DiscoveryActivity.LOADING_MORE -> item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(NuvioTokens.Space.s12), Alignment.Center) {
                            NuvioLoadingIndicator(modifier = Modifier.size(22.dp))
                        }
                    }
                    state.failure != null -> item(key = "failure") {
                        FailureCard(state.failure, onRetry = pager::retry, modifier = Modifier.padding(side))
                    }
                    state.isPaused -> item(key = "paused") {
                        HomeEmptyStateCard(
                            title = stringResource(Res.string.discovery_paused_title),
                            message = stringResource(Res.string.discovery_paused_message),
                            modifier = Modifier.padding(side),
                            actionLabel = stringResource(Res.string.discovery_load_more),
                            onActionClick = pager::loadMore,
                        )
                    }
                    query != null && state.cards.isEmpty() -> item(key = "empty") {
                        HomeEmptyStateCard(
                            title = stringResource(Res.string.discovery_empty_title),
                            message = emptyMessage,
                            modifier = Modifier.padding(side),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FailureCard(failure: DiscoveryFailure, onRetry: () -> Unit, modifier: Modifier) {
    if (failure == DiscoveryFailure.Offline) {
        NuvioNetworkOfflineCard(NetworkCondition.NoInternet, modifier, onRetry)
        return
    }
    HomeEmptyStateCard(
        title = stringResource(Res.string.discovery_error_title),
        message = stringResource(
            if (failure is DiscoveryFailure.RateLimited) {
                Res.string.discovery_error_rate_limited
            } else {
                Res.string.discovery_error_message
            },
        ),
        modifier = modifier,
        actionLabel = stringResource(Res.string.action_retry),
        onActionClick = onRetry,
    )
}

@Composable
internal fun ChipRow(contentPadding: PaddingValues, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

private const val ROWS_AHEAD = 4
