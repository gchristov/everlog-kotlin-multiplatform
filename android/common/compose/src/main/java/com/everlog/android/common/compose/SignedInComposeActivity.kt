package com.everlog.android.common.compose

import android.app.Activity
import com.everlog.android.common.kotlin.di.SignedIn
import timber.log.Timber

/** A Compose screen for the signed-in user's data. One opened without a user closes instead of crashing. */
abstract class SignedInComposeActivity : CommonComposeActivity() {
    // From the screen's feature graph
    protected abstract val signedIn: SignedIn

    override fun canOpen(): Boolean = super.canOpen() && hasUser(signedIn)
}

// As with the required extras, a screen opened without a user records a non-fatal and closes
fun Activity.hasUser(signedIn: SignedIn): Boolean {
    if (!signedIn.hasUser()) {
        Timber.tag(javaClass.simpleName).e("Closing screen opened without a logged in user")
        return false
    }
    return true
}
