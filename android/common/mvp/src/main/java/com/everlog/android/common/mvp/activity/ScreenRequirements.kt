package com.everlog.android.common.mvp.activity

import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.common.compose.hasUser
import android.app.Activity
import com.everlog.android.common.kotlin.hasRequiredExtras

fun Activity.canOpen(requiredExtras: List<String>, signedIn: SignedIn?): Boolean =
    hasRequiredExtras(requiredExtras) && (signedIn == null || hasUser(signedIn))
