package com.ribollitiago.tvshows.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribollitiago.tvshows.domain.model.toAppError
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailsViewModel @AssistedInject constructor(
    private val showRepository: ShowRepository,
    @Assisted private val id: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)

    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        loadShow()
    }

    fun retry() {
        loadShow()
    }
    
    private fun loadShow() {
        viewModelScope.launch {
            _uiState.value = DetailsUiState.Loading
            showRepository.getShow(id)
                .onSuccess { _uiState.value = DetailsUiState.Success(it) }
                .onFailure { _uiState.value = DetailsUiState.Error(it.toAppError())}
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(id: Int): DetailsViewModel
    }
}