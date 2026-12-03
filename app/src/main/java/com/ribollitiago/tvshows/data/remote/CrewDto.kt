package com.ribollitiago.tvshows.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CrewDto(
    val type: String? = null,
    val person: PersonDto? = null
)
