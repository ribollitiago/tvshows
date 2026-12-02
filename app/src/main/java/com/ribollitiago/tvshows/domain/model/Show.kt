package com.ribollitiago.tvshows.domain.model

data class Show(
    val id: Int,
    val name: String,
    val genres: List<String>,
    val imageUrl: String?,
    val rating: Double?,
    val summary: String?,
    val url: String?
)