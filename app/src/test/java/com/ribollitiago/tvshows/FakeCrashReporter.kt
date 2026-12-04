package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.domain.reporting.CrashReporter

class FakeCrashReporter : CrashReporter {
    val logs = mutableListOf<String>()
    val recorded = mutableListOf<Throwable>()

    override fun log(message: String) {
        logs += message
    }

    override fun recordException(throwable: Throwable) {
        recorded += throwable
    }
}
