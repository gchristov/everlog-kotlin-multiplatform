package com.everlog.android.auth.data

import android.content.Intent
import com.everlog.android.auth.data.model.UserDto

// Signing in, up and out with Firebase Auth, and saving the signed-in user's profile
interface Authentication {
    // Someone finished signing in, and Firebase still has them
    val isLoggedIn: Boolean

    // Test Lab runs are redirected to this account on login
    val isTestLabAccount: Boolean

    // At launch: carries on with whoever is signed in, or signs out someone Firebase no longer has
    fun initialize(listener: AuthActionListener)

    fun login(email: String, password: String, listener: AuthActionListener)

    fun loginAnonymously(listener: AuthActionListener)

    // Google's account picker, whose result goes to loginWithGoogle
    fun googleSignInIntent(): Intent

    fun loginWithGoogle(result: Intent?, listener: AuthActionListener)

    fun register(fullName: String, email: String, password: String, listener: AuthActionListener)

    fun requestPasswordReset(email: String, listener: AuthActionListener)

    fun saveUser(user: UserDto)

    fun logout(listener: AuthActionListener)
}

// What only the app knows, which it binds
interface AuthConfig {
    // Google's web client id, which the google-services plugin generates into the app's resources
    val googleWebClientId: String

    // Debug builds log the user's profile in full
    val isDebugBuild: Boolean

    // A Firebase Test Lab device, by its system setting
    fun isTestLabDevice(): Boolean
}
