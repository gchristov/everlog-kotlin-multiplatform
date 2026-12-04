package com.everlog.android.common.kotlin.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// A Firebase Test Lab or Play pre-launch run, which doesn't write data or show tips that block Robo scripts
interface TestLab {
    fun isRun(): Boolean
}

// Whether someone is signed in, for screens that need their data
interface SignedIn {
    fun hasUser(): Boolean
}

// What the common modules read from the app's graph, through appGraph<CommonGraph>()
@ContributesTo(AppScope::class)
interface CommonGraph {
    val testLab: TestLab

    val signedIn: SignedIn
}
