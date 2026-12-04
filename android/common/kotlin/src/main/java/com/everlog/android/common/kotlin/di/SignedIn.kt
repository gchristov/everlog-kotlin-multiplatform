package com.everlog.android.common.kotlin.di

// Whether someone is signed in, for screens that need their data
interface SignedIn {
    fun hasUser(): Boolean
}
