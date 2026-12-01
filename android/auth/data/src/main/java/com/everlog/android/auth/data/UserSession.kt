package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto

// The signed-in user, kept on the device between launches
interface UserSession {
    // Null when signed out
    fun user(): UserDto?

    fun updateUser(user: UserDto)

    fun clearUser()
}

// For what only happens while signed in
fun UserSession.requireUser(): UserDto = user() ?: throw IllegalStateException("User missing or invalid")

fun UserSession.requireUserId(): String = requireUser().id ?: throw IllegalStateException("User missing or invalid")
