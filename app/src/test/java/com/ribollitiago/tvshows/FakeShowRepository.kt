package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.domain.repository.ShowRepository

class FakeShowRepository : ShowRepository {

    var showsResult: Result<List<Show>> = Result.success(emptyList())
    var searchHandler: suspend (String) -> Result<List<Show>> = { Result.success(emptyList()) }
    var showDetailResult: Result<Show> = Result.failure(Exception("Not configured"))

    override suspend fun searchShows(query: String): Result<List<Show>> = searchHandler(query)

    override suspend fun getShow(id: Int): Result<Show> = showDetailResult

    override suspend fun getShows(page: Int): Result<List<Show>> = showsResult
}
