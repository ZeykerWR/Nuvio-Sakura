package com.nuvio.app.features.discovery

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class DiscoveryActivity { IDLE, LOADING, REFRESHING, LOADING_MORE }

internal data class DiscoveryUiState(
    val query: DiscoveryQuery? = null,
    val cards: List<DiscoveryCard> = emptyList(),
    val activity: DiscoveryActivity = DiscoveryActivity.IDLE,
    val nextPage: Int? = null,
    /** The last request found nothing new after several pages, so continuing is up to the person. */
    val isPaused: Boolean = false,
    val failure: DiscoveryFailure? = null,
) {
    val isBusy: Boolean get() = activity != DiscoveryActivity.IDLE
    val canLoadMore: Boolean get() = nextPage != null && !isBusy
}

internal data class DiscoveryScroll(val index: Int = 0, val offset: Int = 0)

/**
 * Keeps results and scroll positions per query, so it has to outlive the screen that shows it.
 * Call it from the thread [scope] dispatches to.
 */
internal class DiscoveryPager(
    private val provider: DiscoveryProvider,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(DiscoveryUiState())
    val state: StateFlow<DiscoveryUiState> = _state.asStateFlow()

    private val loaded = LinkedHashMap<DiscoveryQuery, DiscoveryUiState>()
    private val scrolls = HashMap<DiscoveryQuery, DiscoveryScroll>()
    private var job: Job? = null
    private var retry: () -> Unit = {}

    fun open(query: DiscoveryQuery) {
        if (_state.value.query == query) return
        job?.cancel()
        val known = loaded.remove(query)
        if (known != null) {
            loaded[query] = known
            _state.value = known
        } else {
            load(DiscoveryUiState(query = query), DiscoveryActivity.LOADING)
        }
    }

    fun refresh() {
        val current = _state.value
        if (current.query == null) return
        load(current, if (current.cards.isEmpty()) DiscoveryActivity.LOADING else DiscoveryActivity.REFRESHING)
    }

    fun loadMore() {
        val current = _state.value
        if (current.canLoadMore) load(current, DiscoveryActivity.LOADING_MORE)
    }

    fun retry() {
        if (_state.value.failure != null) retry.invoke()
    }

    fun scrollOf(query: DiscoveryQuery): DiscoveryScroll = scrolls[query] ?: DiscoveryScroll()

    fun saveScroll(query: DiscoveryQuery, scroll: DiscoveryScroll) {
        scrolls[query] = scroll
    }

    private fun load(from: DiscoveryUiState, activity: DiscoveryActivity) {
        val query = from.query ?: return
        val isMore = activity == DiscoveryActivity.LOADING_MORE
        job?.cancel()
        retry = if (isMore) ::loadMore else ::refresh
        _state.value = from.copy(activity = activity, failure = null, isPaused = false)
        job = scope.launch {
            var cards = if (isMore) from.cards else emptyList()
            val seen = cards.mapTo(HashSet()) { it.anilistId }
            var next: Int? = if (isMore) from.nextPage else 1
            var requests = 0
            var added = 0
            try {
                while (next != null && added == 0 && requests < MAX_REQUESTS) {
                    val page = provider.page(query, next)
                    ensureActive()
                    requests += 1
                    val fresh = page.cards.filter { query.accepts(it) && seen.add(it.anilistId) }
                    added = fresh.size
                    cards = cards + fresh
                    next = if (page.hasNextPage) next + 1 else null
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                val failure = (error as? DiscoveryException)?.failure ?: DiscoveryFailure.Unavailable
                _state.value = from.copy(
                    activity = DiscoveryActivity.IDLE,
                    nextPage = if (isMore) next else from.nextPage,
                    isPaused = false,
                    failure = failure,
                )
                return@launch
            }
            val result = DiscoveryUiState(
                query = query,
                cards = cards,
                nextPage = next,
                isPaused = added == 0 && next != null,
            )
            _state.value = result
            remember(query, result)
        }
    }

    private fun remember(query: DiscoveryQuery, result: DiscoveryUiState) {
        loaded.remove(query)
        loaded[query] = result
        while (loaded.size > MAX_QUERIES) {
            val oldest = loaded.keys.first()
            loaded.remove(oldest)
            scrolls.remove(oldest)
        }
    }

    private companion object {
        const val MAX_REQUESTS = 3
        const val MAX_QUERIES = 12
    }
}
