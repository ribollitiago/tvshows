package com.ribollitiago.tvshows.di

import com.ribollitiago.tvshows.domain.repository.ShowRepository
import com.ribollitiago.tvshows.presentation.details.DetailsViewModel
import com.ribollitiago.tvshows.presentation.home.HomeViewModel
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [NetworkModule::class, RepositoryModule::class])
interface AppComponent {
    fun showRepository(): ShowRepository
    fun homeViewModel(): HomeViewModel
    fun detailsViewModelFactory(): DetailsViewModel.Factory
}