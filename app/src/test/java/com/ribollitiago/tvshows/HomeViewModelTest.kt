package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.domain.model.AppError
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.presentation.home.HomeUiState
import com.ribollitiago.tvshows.presentation.home.HomeViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleShows = listOf(
        Show(
            id = 1,
            name = "Breaking Bad",
            genres = listOf("Drama", "Crime"),
            imageMediumUrl = null,
            imageOriginalUrl = null,
            rating = 9.5,
            summary = null,
            url = null,
            premiered = "2008-01-20",
            creator = "Vince Gilligan"
        ),
        Show(
            id = 2,
            name = "Friends",
            genres = listOf("Comedy"),
            imageMediumUrl = null,
            imageOriginalUrl = null,
            rating = 7.5,
            summary = null,
            url = null,
            premiered = "1994-09-22",
            creator = null

        )
    )

    @Test
    fun `init loads catalog successfully`() = runTest {
        val repository = FakeShowRepository().apply {
            showsResult = Result.success(sampleShows)
        }

        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        assertEquals(sampleShows, (state as HomeUiState.Success).shows)
    }

    @Test
    fun `init emits Empty when catalog is empty`() = runTest {
        val repository = FakeShowRepository().apply {
            showsResult = Result.success(emptyList())
        }

        val viewModel = HomeViewModel(repository)

        advanceUntilIdle()

        assertEquals(HomeUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `retry recovers from Error to Success`() = runTest {
        val repository = FakeShowRepository().apply {
            showsResult = Result.failure(AppError.NoConnection())
        }

        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        val errorState = viewModel.uiState.value

        assertTrue(errorState is HomeUiState.Error)
        assertTrue((errorState as HomeUiState.Error).error is AppError.NoConnection)

        repository.showsResult = Result.success(sampleShows)
        viewModel.retry()
        advanceUntilIdle()

        val successState = viewModel.uiState.value
        assertTrue(successState is HomeUiState.Success)
        assertEquals(sampleShows, (successState as HomeUiState.Success).shows)
    }
}
