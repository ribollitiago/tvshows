package com.ribollitiago.tvshows.presentation.details

import com.ribollitiago.tvshows.domain.model.AppError
import com.ribollitiago.tvshows.domain.model.Show

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(val show: Show) : DetailsUiState
    data class Error(val error: AppError) : DetailsUiState
}