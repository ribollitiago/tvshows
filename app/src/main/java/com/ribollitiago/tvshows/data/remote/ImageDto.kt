package com.ribollitiago.tvshows.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ImageDto(
    val medium: String? = null,
    val original: String? = null
)
