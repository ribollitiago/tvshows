package com.ribollitiago.tvshows.data.reporting

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.ribollitiago.tvshows.domain.reporting.CrashReporter
import javax.inject.Inject

class FirebaseCrashReporter @Inject constructor() : CrashReporter {

    override fun log(message: String) {
        runCatching { FirebaseCrashlytics.getInstance().log(message) }
    }

    override fun recordException(throwable: Throwable) {
        runCatching { FirebaseCrashlytics.getInstance().recordException(throwable) }
    }
}
