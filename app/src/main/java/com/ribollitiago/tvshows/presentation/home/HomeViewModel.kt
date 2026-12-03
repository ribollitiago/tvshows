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

    // Séries já baixadas da API (cada página traz ~250) e quantas delas a tela exibe.
    private var loadedShows: List<Show> = emptyList()
    private var visibleCount = BATCH_SIZE
    private var nextPage = 0
    private var endReached = false
    private var isFetching = false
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

    /** Chamado a cada alteração do campo de busca; a consulta só sai após uma pausa na digitação. */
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

    /** Chamado pela tela quando o usuário chega perto do fim da lista (só vale para o catálogo). */
    fun loadMore() {
        if (isSearching || _uiState.value !is HomeUiState.Success || isFetching) return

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
                _uiState.value = if (shows.isEmpty()) {
                    HomeUiState.Empty
                } else {
                    HomeUiState.Success(shows)
                }
            }
            .onFailure { error ->
                _uiState.value = HomeUiState.Error(
                    error.message ?: "Erro ao buscar séries."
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
                            error.message ?: "Erro ao carregar séries."
                        )
                    } else {
                        // Mantém a lista já exibida; uma nova rolagem tenta de novo.
                        publish()
                    }
                }
        }
    }

    /** Publica o catálogo; durante uma busca o estado pertence aos resultados dela. */
    private fun publish() {
        if (isSearching) return

        _uiState.value = if (loadedShows.isEmpty()) {
            HomeUiState.Empty
        } else {
            HomeUiState.Success(
                shows = loadedShows.take(visibleCount),
                isLoadingMore = isFetching
            )
        }
    }

    private companion object {
        const val BATCH_SIZE = 30
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
