package com.ribollitiago.tvshows.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class RatingDto(
    val average: Double? = null
)
