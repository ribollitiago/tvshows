package com.ribollitiago.tvshows.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SearchResultDto (
    val score: Double? = null,
    val show: ShowDto
)