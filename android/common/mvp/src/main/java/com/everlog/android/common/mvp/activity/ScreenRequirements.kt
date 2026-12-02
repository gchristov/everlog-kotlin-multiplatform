package com.everlog.android.common.mvp.activity

import com.everlog.android.common.compose.hasUser
import android.app.Activity
import com.everlog.android.common.kotlin.hasRequiredExtras

fun Activity.canOpen(requiredExtras: List<String>, requiresUser: Boolean): Boolean =
    hasRequiredExtras(requiredExtras) && (!requiresUser || hasUser())
