package com.ribollitiago.tvshows.domain.model

data class Show(
    val id: Int,
    val name: String,
    val genres: List<String>,
    val imageMediumUrl: String?,
    val imageOriginalUrl: String?,
    val rating: Double?,
    val summary: String?,
    val url: String?,
    val premiered: String?,
    val creator: String?
)
