package com.ribollitiago.tvshows.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    init {
        loadShows()
    }

    fun retry() {
        loadShows()
    }

    private fun loadShows() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            showRepository.getShows()
                .onSuccess { shows ->
                    _uiState.value = if (shows.isEmpty()) {
                        HomeUiState.Empty
                    } else {
                        HomeUiState.Success(shows)
                    }
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error(
                        error.message ?: "Erro ao carregar séries."
                    )
                }
        }
    }
}