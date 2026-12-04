package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.domain.model.AppError
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.presentation.details.DetailsUiState
import com.ribollitiago.tvshows.presentation.details.DetailsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleShow = Show(
        id = 1,
        name = "Breaking Bad",
        genres = listOf("Drama", "Crime"),
        imageMediumUrl = null,
        imageOriginalUrl = null,
        rating = 9.5,
        summary = "<p>A chemistry teacher.</p>",
        url = "https://www.tvmaze.com/shows/1/breaking-bad",
        premiered = "2008-01-20",
        creator = "Vince Gilligan"
    )

    @Test
    fun `init loads show details successfully`() = runTest {
        val repository = FakeShowRepository().apply {
            showDetailResult = Result.success(sampleShow)
        }

        val viewModel = DetailsViewModel(repository, id = 1)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DetailsUiState.Success)
        assertEquals(sampleShow, (state as DetailsUiState.Success).show)
    }

    @Test
    fun `retry recovers from Error to Success`() = runTest {
        val repository = FakeShowRepository().apply {
            showDetailResult = Result.failure(AppError.Server(500))
        }

        val viewModel = DetailsViewModel(repository, id = 1)
        advanceUntilIdle()

        val errorState = viewModel.uiState.value
        assertTrue(errorState is DetailsUiState.Error)
        val error = (errorState as DetailsUiState.Error).error
        assertTrue(error is AppError.Server)
        assertEquals(500, (error as AppError.Server).code)

        repository.showDetailResult = Result.success(sampleShow)
        viewModel.retry()
        advanceUntilIdle()

        val successState = viewModel.uiState.value
        assertTrue(successState is DetailsUiState.Success)
        assertEquals(sampleShow, (successState as DetailsUiState.Success).show)
    }
}
