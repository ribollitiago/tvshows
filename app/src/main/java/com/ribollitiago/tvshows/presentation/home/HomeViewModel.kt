package com.ribollitiago.tvshows.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeViewModel @Inject constructor(
    private val showRepository: ShowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filters = MutableStateFlow(HomeFilters())
    val filters: StateFlow<HomeFilters> = _filters.asStateFlow()

    private val _availableGenres = MutableStateFlow<List<String>>(emptyList())
    val availableGenres: StateFlow<List<String>> = _availableGenres.asStateFlow()

    // Séries já baixadas da API (cada página traz ~250) e quantas delas a tela exibe.
    private var loadedShows: List<Show> = emptyList()
    private var lastSearchResults: List<Show> = emptyList()
    private var lastSearchQuery: String = ""
    private var visibleCount = BATCH_SIZE
    private var nextPage = 0
    private var endReached = false
    private var isFetching = false
    private var isRefreshing = false
    private var searchJob: Job? = null

    private val isSearching: Boolean
        get() = _query.value.isNotBlank()

    init {
        loadShows()
    }

    fun retry() {
        if (isSearching) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch { search(_query.value.trim()) }
        } else {
            loadShows()
        }
    }

    fun refresh() {
        if (isRefreshing || isFetching) return

        if (isSearching) {
            val current = _uiState.value
            if (current is HomeUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            }
            isRefreshing = true
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                val query = _query.value.trim()
                try {
                    showRepository.searchShows(query)
                        .onSuccess { shows ->
                            lastSearchResults = shows
                            lastSearchQuery = query
                            isRefreshing = false
                            publishSearch()
                        }
                        .onFailure { error ->
                            isRefreshing = false
                            _uiState.value = HomeUiState.Error(
                                error.message ?: "Error searching shows."
                            )
                        }
                } finally {
                    isRefreshing = false
                }
            }
            return
        }

        if (loadedShows.isEmpty()) {
            loadShows()
            return
        }

        isRefreshing = true
        publish()

        viewModelScope.launch {
            try {
                val result = showRepository.getShows(0)
                isRefreshing = false

                if (isSearching) return@launch

                result
                    .onSuccess { page ->
                        if (page.isEmpty()) {
                            loadedShows = emptyList()
                            visibleCount = BATCH_SIZE
                            nextPage = 0
                            endReached = true
                        } else {
                            loadedShows = page
                            visibleCount = BATCH_SIZE
                            nextPage = 1
                            endReached = false
                        }
                        publish()
                    }
                    .onFailure {
                        publish()
                    }
            } finally {
                isRefreshing = false
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()

        val trimmed = newQuery.trim()
        if (trimmed.isEmpty()) {
            showCatalog()
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            search(trimmed)
        }
    }

    fun onToggleGenre(genre: String) {
        val current = _filters.value
        _filters.value = current.copy(
            selectedGenre = if (current.selectedGenre == genre) null else genre
        )
        republishCurrent()
    }

    fun onToggleTopRated() {
        val current = _filters.value
        _filters.value = current.copy(onlyTopRated = !current.onlyTopRated)
        republishCurrent()
    }

    fun onToggleSortByRating() {
        val current = _filters.value
        _filters.value = current.copy(sortByRating = !current.sortByRating)
        republishCurrent()
    }

    fun onClearFilters() {
        if (!_filters.value.hasActiveFilters) return
        _filters.value = HomeFilters()
        republishCurrent()
    }

    fun loadMore() {
        if (isSearching || _uiState.value !is HomeUiState.Success || isFetching || isRefreshing) return

        if (visibleCount < loadedShows.size) {
            visibleCount += BATCH_SIZE
            publish()
        } else if (!endReached) {
            fetchNextPage()
        }
    }

    private suspend fun search(query: String) {
        _uiState.value = HomeUiState.Loading
        showRepository.searchShows(query)
            .onSuccess { shows ->
                lastSearchResults = shows
                lastSearchQuery = query
                publishSearch()
            }
            .onFailure { error ->
                _uiState.value = HomeUiState.Error(
                    error.message ?: "Error searching shows."
                )
            }
    }

    private fun showCatalog() {
        when {
            loadedShows.isNotEmpty() -> publish()
            isFetching -> _uiState.value = HomeUiState.Loading
            else -> loadShows()
        }
    }

    private fun loadShows() {
        loadedShows = emptyList()
        visibleCount = BATCH_SIZE
        nextPage = 0
        endReached = false
        _uiState.value = HomeUiState.Loading
        fetchNextPage()
    }

    private fun fetchNextPage() {
        isFetching = true
        if (loadedShows.isNotEmpty()) publish() // mostra o indicador no rodapé

        viewModelScope.launch {
            try {
                val result = showRepository.getShows(nextPage)
                isFetching = false

                result
                    .onSuccess { page ->
                        if (page.isEmpty()) {
                            endReached = true
                        } else {
                            val previousSize = loadedShows.size
                            loadedShows = loadedShows + page
                            visibleCount = previousSize + BATCH_SIZE
                            nextPage++
                        }
                        publish()
                    }
                    .onFailure { error ->
                        if (isSearching) return@onFailure

                        if (loadedShows.isEmpty()) {
                            _uiState.value = HomeUiState.Error(
                                error.message ?: "Error loading shows."
                            )
                        } else {
                            publish()
                        }
                    }
            } finally {
                isFetching = false
            }
        }
    }

    private fun publish() {
        if (isSearching) return

        updateAvailableGenres(loadedShows)

        if (loadedShows.isEmpty()) {
            _uiState.value = HomeUiState.Empty
            return
        }

        val visible = if (_filters.value.hasActiveFilters) {
            applyFilters(loadedShows)
        } else {
            loadedShows.take(visibleCount)
        }

        _uiState.value = if (visible.isEmpty()) {
            HomeUiState.Empty
        } else {
            HomeUiState.Success(
                shows = visible,
                isLoadingMore = isFetching,
                isRefreshing = isRefreshing
            )
        }
    }

    private fun publishSearch() {
        if (!isSearching) return

        updateAvailableGenres(lastSearchResults)
        val filtered = applyFilters(lastSearchResults)

        _uiState.value = if (filtered.isEmpty()) {
            HomeUiState.Empty
        } else {
            HomeUiState.Success(
                shows = filtered,
                isRefreshing = isRefreshing
            )
        }
    }

    private fun republishCurrent() {
        if (isSearching) {
            if (lastSearchQuery == _query.value.trim() &&
                (_uiState.value is HomeUiState.Success || _uiState.value is HomeUiState.Empty)
            ) {
                publishSearch()
            }
        } else {
            if (loadedShows.isNotEmpty()) {
                publish()
            }
        }
    }

    private fun applyFilters(shows: List<Show>): List<Show> {
        val current = _filters.value
        val filtered = shows.filter { show ->
            val matchesGenre = current.selectedGenre == null || current.selectedGenre in show.genres
            val matchesRating = !current.onlyTopRated || (show.rating ?: 0.0) >= MIN_TOP_RATING
            matchesGenre && matchesRating
        }
        return if (current.sortByRating) {
            filtered.sortedByDescending { it.rating ?: -1.0 }
        } else {
            filtered
        }
    }

    private fun updateAvailableGenres(shows: List<Show>) {
        _availableGenres.value = shows
            .asSequence()
            .flatMap { it.genres }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(MAX_GENRE_CHIPS)
    }

    private companion object {
        const val BATCH_SIZE = 30
        const val SEARCH_DEBOUNCE_MS = 400L
        const val MIN_TOP_RATING = 8.0
        const val MAX_GENRE_CHIPS = 12
    }
}
