package com.everlog.android.common.kotlin

// What a module does as the app comes to the front or goes to the back, whichever screen is showing. Each module
// contributes its own with @ContributesIntoSet(AppScope::class). A process started for an alarm or a push runs none of it.
interface AppVisibilityHook {
    fun onForeground() = Unit

    fun onBackground() = Unit
}
