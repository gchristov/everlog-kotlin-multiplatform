package com.everlog.ui.activities.splash

import com.everlog.android.reminder.data.UsageReminderExtras
import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.everlog.R
import com.everlog.application.EverlogApplication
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
        val attempt = intent?.getIntExtra(UsageReminderExtras.ATTEMPT, 0) ?: 0
        if (attempt > 0) {
            EverlogApplication.graph.analytics.log(
                "app_usage_reminder_opened",
                "attempt" to attempt,
                "title" to intent?.getStringExtra(UsageReminderExtras.TITLE),
            )
        }
    }

    override fun isLaunchedOverApp(): Boolean {
        return !isTaskRoot && intent?.action == Intent.ACTION_MAIN && intent?.hasCategory(Intent.CATEGORY_LAUNCHER) == true
    }

    public override fun onActivityCreated() {
        // No-op
    }

    public override fun getAnalyticsScreenName(): String {
        return "screen_splash"
    }

    public override fun getLayoutResId(): Int {
        return 0
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    // Setup

    public override fun setupPresenter() {
        mPresenter = PresenterSplash(EverlogApplication.graph.navigator, EverlogApplication.graph.authentication, EverlogApplication.graph.onboardingState)
    }
}