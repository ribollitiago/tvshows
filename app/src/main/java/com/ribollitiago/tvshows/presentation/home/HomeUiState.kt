package com.ribollitiago.tvshows.presentation.home

import com.ribollitiago.tvshows.domain.model.AppError
import com.ribollitiago.tvshows.domain.model.Show

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val shows: List<Show>,
        val isLoadingMore: Boolean = false,
        val isRefreshing: Boolean = false
    ) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val error: AppError) : HomeUiState
}

data class HomeFilters(
    val selectedGenre: String? = null,
    val onlyTopRated: Boolean = false,
    val sortByRating: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = selectedGenre != null || onlyTopRated || sortByRating
}