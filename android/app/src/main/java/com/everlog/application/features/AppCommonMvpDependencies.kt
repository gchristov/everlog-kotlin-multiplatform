package com.everlog.application.features

import com.everlog.application.EverlogApplication
import com.everlog.android.common.mvp.CommonMvpDependencies
import com.everlog.utils.device.DeviceUtils

class AppCommonMvpDependencies : CommonMvpDependencies {

    override fun screenViewed(name: String) = EverlogApplication.graph.analytics.screenViewed(name)

    override fun isTestLabRun(): Boolean = DeviceUtils.isFirebaseTestLabRun()
}
