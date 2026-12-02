package com.ribollitiago.tvshows.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class DetailsViewModel @Inject constructor(
    private val showRepository: ShowRepository,
    @Assisted private val id: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)


    private fun loadShow() {
        viewModelScope.launch {
            _uiState.value = DetailsUiState.Loading
            showRepository.getShow(id)
                .onSuccess { _uiState.value = DetailsUiState.Success(it) }
                .onFailure { _uiState.value = DetailsUiState.Error( it.message ?: "Erro ao carregar detalhes da série" )}
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(id: Int): DetailsViewModel
    }
}