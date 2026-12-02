package com.ribollitiago.tvshows.presentation.home

import com.ribollitiago.tvshows.domain.model.Show

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val shows: List<Show>) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message: String) : HomeUiState
}