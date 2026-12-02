package com.ribollitiago.tvshows.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Route {

    @Serializable
    data object Home : Route

    @Serializable
    data class Details(val id: Int) : Route
}
