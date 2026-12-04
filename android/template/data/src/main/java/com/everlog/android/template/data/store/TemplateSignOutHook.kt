package com.everlog.android.template.data.store

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The template stores stop listening
@ContributesIntoSet(AppScope::class)
@Inject
class TemplateSignOutHook(private val stores: TemplateStores) : SignOutHook {
    override fun onSignedOut() {
        stores.destroy()
    }
}
