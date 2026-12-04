package com.ribollitiago.tvshows.data

import com.ribollitiago.tvshows.data.mapper.toDomain
import com.ribollitiago.tvshows.data.remote.TvMazeApi
import com.ribollitiago.tvshows.domain.model.AppError
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.domain.reporting.CrashReporter
import com.ribollitiago.tvshows.domain.repository.ShowRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class ShowRepositoryImpl @Inject constructor(
    private val api: TvMazeApi,
    private val crashReporter: CrashReporter
) : ShowRepository {

    override suspend fun searchShows(query: String): Result<List<Show>> =
        safeCall("searchShows") {
            api.searchShows(query).map { it.show.toDomain() }
        }

    override suspend fun getShow(id: Int): Result<Show> =
        safeCall("getShow") {
            api.getShow(id).toDomain()
        }

    override suspend fun getShows(page: Int): Result<List<Show>> =
        safeCall("getShows") {
            try {
                api.getShows(page).map { it.toDomain() }
            } catch (e: HttpException) {
                if (e.code() == 404) emptyList() else throw e
            }
        }

    private suspend fun <T> safeCall(operation: String, block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(AppError.NoConnection(e))
        } catch (e: HttpException) {
            report(operation, e)
            Result.failure(AppError.Server(e.code(), e))
        } catch (e: Exception) {
            report(operation, e)
            Result.failure(AppError.Unknown(e))
        }

    private fun report(operation: String, error: Exception) {
        crashReporter.log("$operation failed: ${error.javaClass.simpleName}")
        crashReporter.recordException(error)
    }
}