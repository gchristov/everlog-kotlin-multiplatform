package com.everlog.android.auth.data

// What a module clears of the signed-in user's on signing out, run by SignOut. Each module contributes its own with
// @ContributesIntoSet(AppScope::class), so the order they run in doesn't matter.
interface SignOutHook {
    fun onSignedOut()
}
