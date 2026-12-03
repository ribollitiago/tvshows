package com.ribollitiago.tvshows.domain.repository

import com.ribollitiago.tvshows.domain.model.Show

interface ShowRepository{
    suspend fun searchShows(query: String): Result<List<Show>>
    suspend fun getShow(id: Int): Result<Show>
    suspend fun getShows(page: Int = 0): Result<List<Show>>
}