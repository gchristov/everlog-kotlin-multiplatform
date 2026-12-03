package com.everlog.android.auth.data

// What a module changes when the signed-in user's Pro subscription ends, e.g. a setting only Pro allows. Each module
// contributes its own with @ContributesIntoSet(AppScope::class).
interface ProLostHook {
    fun onProLost()
}
