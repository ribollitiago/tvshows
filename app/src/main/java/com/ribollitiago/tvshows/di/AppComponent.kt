package com.ribollitiago.tvshows.di

import com.ribollitiago.tvshows.domain.repository.ShowRepository
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [NetworkModule::class, RepositoryModule::class])
interface AppComponent {
    fun showRepository(): ShowRepository
}