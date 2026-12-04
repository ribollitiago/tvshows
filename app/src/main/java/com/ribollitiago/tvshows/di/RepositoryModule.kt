package com.ribollitiago.tvshows.di

import com.ribollitiago.tvshows.data.ShowRepositoryImpl
import com.ribollitiago.tvshows.data.reporting.FirebaseCrashReporter
import com.ribollitiago.tvshows.domain.reporting.CrashReporter
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import dagger.Binds
import dagger.Module

@Module
abstract class RepositoryModule {
    @Binds
    abstract fun bindShowRepository(impl: ShowRepositoryImpl): ShowRepository

    @Binds
    abstract fun bindCrashReporter(impl: FirebaseCrashReporter): CrashReporter
}