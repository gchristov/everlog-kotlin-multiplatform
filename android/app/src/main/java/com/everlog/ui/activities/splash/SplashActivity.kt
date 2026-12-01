package com.everlog.ui.activities.splash

import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.everlog.R
import com.everlog.application.EverlogApplication
import com.everlog.managers.AppUsageReminderManager
import com.everlog.managers.analytics.AnalyticsConstants
import com.everlog.managers.analytics.AnalyticsManager
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter

class SplashActivity : BaseActivity(), MvpViewSplash {

    private var mPresenter: PresenterSplash? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition {
            mPresenter?.isReady == false
        }
        if (savedInstanceState == null) {
            trackAppUsageReminderOpened()
        }
    }

    private fun trackAppUsageReminderOpened() {
        val attempt = intent?.getIntExtra(AppUsageReminderManager.EXTRA_REMINDER_ATTEMPT, 0) ?: 0
        if (attempt > 0) {
            AnalyticsManager.manager.appUsageReminderOpened(attempt, intent?.getStringExtra(AppUsageReminderManager.EXTRA_REMINDER_TITLE))
        }
    }

    override fun isLaunchedOverApp(): Boolean {
        return !isTaskRoot && intent?.action == Intent.ACTION_MAIN && intent?.hasCategory(Intent.CATEGORY_LAUNCHER) == true
    }

    public override fun onActivityCreated() {
        // No-op
    }

    public override fun getAnalyticsScreenName(): String {
        return AnalyticsConstants.SCREEN_SPLASH
    }

    public override fun getLayoutResId(): Int {
        return 0
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    // Setup

    public override fun setupPresenter() {
        mPresenter = PresenterSplash(EverlogApplication.graph.navigator)
    }
}