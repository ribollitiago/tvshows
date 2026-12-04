package com.ribollitiago.tvshows.domain.reporting

interface CrashReporter {
    fun log(message: String)
    fun recordException(throwable: Throwable)
}
