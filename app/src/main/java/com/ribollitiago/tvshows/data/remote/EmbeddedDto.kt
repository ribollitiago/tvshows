package com.ribollitiago.tvshows.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class EmbeddedDto(
    val crew: List<CrewDto> = emptyList()
)
