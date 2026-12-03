package com.everlog.android.common.logging

// Crash and error reports, which code sends through Timber
interface ErrorReports {
    // The signed-in user the reports are credited to, or null once signed out
    fun identify(userId: String?)
}
