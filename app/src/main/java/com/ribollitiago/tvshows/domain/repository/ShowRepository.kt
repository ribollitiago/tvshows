package com.ribollitiago.tvshows.domain.repository

import com.ribollitiago.tvshows.domain.model.Show

interface ShowRepository{
    suspend fun searchShows(query: String): List<Show>
    suspend fun getShow(id: Int): Show
}