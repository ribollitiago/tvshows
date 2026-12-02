package com.ribollitiago.tvshows.presentation.details

import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.presentation.home.HomeUiState

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(val show: Show) : DetailsUiState
    data class Error(val message: String) : DetailsUiState
}