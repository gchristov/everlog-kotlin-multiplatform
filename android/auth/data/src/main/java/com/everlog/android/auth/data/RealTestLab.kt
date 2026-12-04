package com.everlog.android.auth.data

import android.content.Context
import android.provider.Settings
import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.common.kotlin.di.TestLab
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

// On Play pre-launch devices the Test Lab flag can read false even after the run was logged in to the Test Lab
// account, so the account identifies those runs too
@ContributesBinding(AppScope::class)
@Inject
class RealTestLab(
    private val context: Context,
    // Lazily: signing out, which Authentication does, tears down stores that ask whether this is a Test Lab run
    private val authentication: Lazy<Authentication>,
) : TestLab {
    override fun isRun(): Boolean = isTestLabDevice(context) || authentication.value.isTestLabAccount
}

// The system setting Firebase Test Lab sets on its devices
internal fun isTestLabDevice(context: Context): Boolean =
    Settings.System.getString(context.contentResolver, "firebase.test.lab") == "true"

@ContributesBinding(AppScope::class)
@Inject
class RealSignedIn(private val session: UserSession) : SignedIn {
    override fun hasUser(): Boolean = session.user() != null
}
