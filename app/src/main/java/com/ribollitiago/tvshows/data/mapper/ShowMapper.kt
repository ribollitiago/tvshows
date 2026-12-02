package com.ribollitiago.tvshows.data.mapper

import com.ribollitiago.tvshows.data.remote.ShowDto
import com.ribollitiago.tvshows.domain.model.Show

fun ShowDto.toDomain() = Show(
    id = id,
    name = name,
    imageUrl = image?.medium,
    rating = rating?.average,
    genres = genres,
    summary = summary,
    url = url
)