package com.everlog.android.common.test

import com.everlog.android.common.logging.ErrorReports

class FakeErrorReports : ErrorReports {
    val userIds = mutableListOf<String?>()

    override fun identify(userId: String?) {
        userIds += userId
    }
}
