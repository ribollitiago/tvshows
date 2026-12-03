package com.ribollitiago.tvshows.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TvMazeApi {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<SearchResultDto>

    @GET("shows/{id}")
    suspend fun getShow(
        @Path("id") id: Int,
        @Query("embed") embed: String = "crew"
    ): ShowDto

    @GET("shows")
    suspend fun getShows(@Query("page") page: Int = 0): List<ShowDto>
}