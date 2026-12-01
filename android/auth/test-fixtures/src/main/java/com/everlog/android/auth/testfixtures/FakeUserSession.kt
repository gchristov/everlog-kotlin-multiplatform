package com.everlog.android.auth.testfixtures

import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.model.UserDto

class FakeUserSession(private var signedIn: UserDto? = UserDto(id = "user")) : UserSession {
    override fun user(): UserDto? = signedIn

    override fun updateUser(user: UserDto) {
        signedIn = user
    }

    override fun clearUser() {
        signedIn = null
    }
}
