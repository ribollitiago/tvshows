package com.ribollitiago.tvshows.domain.model

sealed class AppError(cause: Throwable? = null) : Exception(cause) {
    class NoConnection(cause: Throwable? = null) : AppError(cause)
    class Server(val code: Int, cause: Throwable? = null) : AppError(cause)
    class Unknown(cause: Throwable? = null) : AppError(cause)
}

fun Throwable.toAppError(): AppError = this as? AppError ?: AppError.Unknown(this)
