package com.ribollitiago.tvshows.data.mapper

import com.ribollitiago.tvshows.data.remote.ShowDto
import com.ribollitiago.tvshows.domain.model.Show

fun ShowDto.toDomain() = Show(
    id = id,
    name = name,
    imageMediumUrl = image?.medium,
    imageOriginalUrl = image?.original,
    rating = rating?.average,
    genres = genres,
    summary = summary,
    url = url,
    premiered = premiered,
    creator = embedded?.crew
        ?.firstOrNull { it.type == "Creator" }
        ?.person?.name
)