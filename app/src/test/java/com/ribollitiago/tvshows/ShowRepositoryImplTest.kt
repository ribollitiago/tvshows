package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.data.ShowRepositoryImpl
import com.ribollitiago.tvshows.data.remote.SearchResultDto
import com.ribollitiago.tvshows.data.remote.ShowDto
import com.ribollitiago.tvshows.data.remote.TvMazeApi
import com.ribollitiago.tvshows.domain.model.AppError
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ShowRepositoryImplTest {

    private val crashReporter = FakeCrashReporter()

    private fun repositoryFailingWith(error: Throwable): ShowRepositoryImpl {
        val api = object : TvMazeApi {
            override suspend fun searchShows(query: String): List<SearchResultDto> = throw error
            override suspend fun getShow(id: Int, embed: String): ShowDto = throw error
            override suspend fun getShows(page: Int): List<ShowDto> = throw error
        }
        return ShowRepositoryImpl(api, crashReporter)
    }

    private fun httpError(code: Int) = HttpException(
        Response.error<Any>(code, "".toResponseBody("application/json".toMediaType()))
    )

    @Test
    fun `network failure becomes NoConnection and is not reported`() = runTest {
        val result = repositoryFailingWith(IOException()).getShows(0)

        assertTrue(result.exceptionOrNull() is AppError.NoConnection)
        assertTrue(crashReporter.recorded.isEmpty())
    }

    @Test
    fun `server failure becomes Server and is reported`() = runTest {
        val result = repositoryFailingWith(httpError(500)).getShow(1)

        val error = result.exceptionOrNull()
        assertTrue(error is AppError.Server)
        assertEquals(500, (error as AppError.Server).code)
        assertEquals(1, crashReporter.recorded.size)
    }

    @Test
    fun `unexpected failure becomes Unknown and is reported`() = runTest {
        val result = repositoryFailingWith(IllegalStateException("boom")).searchShows("dark")

        assertTrue(result.exceptionOrNull() is AppError.Unknown)
        assertEquals(1, crashReporter.recorded.size)
    }

    @Test
    fun `404 on catalog page means end of list and is not reported`() = runTest {
        val result = repositoryFailingWith(httpError(404)).getShows(99)

        assertEquals(emptyList<Any>(), result.getOrNull())
        assertTrue(crashReporter.recorded.isEmpty())
    }
}
