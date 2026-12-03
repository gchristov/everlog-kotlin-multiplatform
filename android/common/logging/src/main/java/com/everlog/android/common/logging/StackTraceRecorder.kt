package com.everlog.android.common.logging

import timber.log.Timber

/**
 * Where an error logged without an exception came from: its stack trace starts at the code that called Timber,
 * without the frames of the trees and Timber itself.
 */
class StackTraceRecorder(detailMessage: String?) : Throwable(detailMessage) {

    override fun fillInStackTrace(): Throwable {
        super.fillInStackTrace()
        val frames = stackTrace.toList()
        val firstTimber = frames.indexOfFirst(::isTimber)
        // Recorded other than through Timber, so there's nothing to trim
        if (firstTimber < 0) return this
        stackTrace = frames.drop(firstTimber).dropWhile(::isTimber).toTypedArray()
        return this
    }

    // Timber's own frames are in its nested classes too, e.g. Timber$Forest
    private fun isTimber(frame: StackTraceElement): Boolean = frame.className.startsWith(Timber::class.java.name)
}
