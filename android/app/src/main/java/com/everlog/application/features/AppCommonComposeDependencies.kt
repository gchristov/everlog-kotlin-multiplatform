package com.everlog.application.features

import com.everlog.android.common.compose.CommonComposeDependencies
import com.everlog.application.EverlogApplication

class AppCommonComposeDependencies : CommonComposeDependencies {
    override fun hasUser(): Boolean = EverlogApplication.graph.userSession.user() != null
}
