package com.everlog.android.common.compose

import android.app.Activity
import timber.log.Timber

/** A Compose screen for the signed-in user's data. One opened without a user closes instead of crashing. */
abstract class SignedInComposeActivity : CommonComposeActivity() {
    override fun canOpen(): Boolean = super.canOpen() && hasUser()
}

// As with the required extras, a screen opened without a user records a non-fatal and closes
fun Activity.hasUser(): Boolean {
    if (!CommonCompose.dependencies.hasUser()) {
        Timber.tag(javaClass.simpleName).e("Closing screen opened without a logged in user")
        return false
    }
    return true
}
