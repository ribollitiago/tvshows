package com.ribollitiago.tvshows

import android.app.Application
import com.ribollitiago.tvshows.di.DaggerAppComponent
import com.ribollitiago.tvshows.di.AppComponent

class TvShowsApp : Application() {
    val appComponent: AppComponent by lazy { DaggerAppComponent.create() }
}