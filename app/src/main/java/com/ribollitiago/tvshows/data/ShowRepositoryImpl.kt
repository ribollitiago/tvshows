package com.ribollitiago.tvshows.data

import com.ribollitiago.tvshows.data.mapper.toDomain
import com.ribollitiago.tvshows.data.remote.TvMazeApi
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import retrofit2.http.Path
import javax.inject.Inject

class ShowRepositoryImpl @Inject constructor(
    private val api: TvMazeApi
) : ShowRepository {
    override suspend fun searchShows(query: String): List<Show> =
        api.searchShows(query).map { it.show.toDomain() }

    override suspend fun getShow(id: Int): Show =
        api.getShow(id).toDomain()

}