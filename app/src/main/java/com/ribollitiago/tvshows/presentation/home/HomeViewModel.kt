package com.ribollitiago.tvshows.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.domain.repository.ShowRepository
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

    // Séries já baixadas da API (cada página traz ~250) e quantas delas a tela exibe.
    private var loadedShows: List<Show> = emptyList()
    private var visibleCount = BATCH_SIZE
    private var nextPage = 0
    private var endReached = false
    private var isFetching = false

    init {
        loadShows()
    }

    fun retry() {
        loadShows()
    }

    /** Chamado pela tela quando o usuário chega perto do fim da lista. */
    fun loadMore() {
        if (_uiState.value !is HomeUiState.Success || isFetching) return

        if (visibleCount < loadedShows.size) {
            visibleCount += BATCH_SIZE
            publish()
        } else if (!endReached) {
            fetchNextPage()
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

    private fun publish() {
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
    }
}
