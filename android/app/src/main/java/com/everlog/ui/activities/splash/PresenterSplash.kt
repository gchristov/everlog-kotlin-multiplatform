package com.everlog.ui.activities.splash

import com.everlog.android.auth.data.Authentication
import com.everlog.application.EverlogApplication
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.everlog.android.auth.data.model.UserDto
import com.everlog.constants.AppRequestCodes
import com.everlog.android.auth.data.AuthActionListener
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.navigation.Destination
import com.everlog.android.common.navigation.Home
import com.everlog.android.common.navigation.Login
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.Onboarding
import com.everlog.android.common.kotlin.Utils

class PresenterSplash(
    private val navigator: Navigator,
    private val authentication: Authentication,
) : BaseActivityPresenter<MvpViewSplash>() {

    var isReady = false
        private set

    // Onboarding is open on top. If the app was closed in the meantime, this screen is rebuilt when
    // onboarding finishes and only waits for its result.
    private var openedOnboarding = false

    override fun onRestoreInstanceState(inState: Bundle?) {
        super.onRestoreInstanceState(inState)
        openedOnboarding = inState?.getBoolean(STATE_OPENED_ONBOARDING) == true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_OPENED_ONBOARDING, openedOnboarding)
    }

    override fun onReady() {
        // Opened from the launcher on top of the app's existing screens, which happens after the app
        // died with a screen open. Those screens pick up where they were instead.
        if (mvpView.isLaunchedOverApp()) {
            isReady = true
            mvpView.closeScreen()
            return
        }
        if (openedOnboarding) {
            isReady = true
            return
        }
        checkAccountStatus()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == AppRequestCodes.REQUEST_ONBOARDING) {
            // RESULT_OK whether the user set up or skipped. Anything else means onboarding was closed
            // without finishing, e.g. the system removed it after the app died, so it's still to do,
            // unless it was finished from another screen in the meantime (see PresenterLogin).
            if (resultCode != Activity.RESULT_OK && EverlogApplication.graph.realUserSettings.onboardingPending()) {
                open(Onboarding)
            } else {
                openedOnboarding = false
                EverlogApplication.graph.realUserSettings.setOnboardingPending(false)
                open(Home)
            }
        }
    }

    private fun checkAccountStatus() {
        authentication.initialize(object : AuthActionListener() {
            override fun onError(throwable: Throwable) {
                isReady = true
                checkAppStatus()
            }

            override fun onSuccess(user: UserDto) {
                isReady = true
                checkAppStatus()
            }

            override fun onLogout() {
                isReady = true
                checkAppStatus()
            }
        })
    }

    private fun checkAppStatus() {
        // TODO: Implement migrations
//        if (!DataMigrationManager.manager.checkMigrations()) {
            checkTutorialStatus()
            checkLoginStatus()
//        } else {
//
//        }
    }

    private fun checkLoginStatus() {
        when {
            !authentication.isLoggedIn -> open(Login)
            // A new account whose onboarding was interrupted, e.g. by closing the app, picks it up again
            EverlogApplication.graph.realUserSettings.onboardingPending() -> {
                openedOnboarding = true
                open(Onboarding)
            }
            else -> open(Home)
        }
    }

    private fun checkTutorialStatus() {
        if (authentication.isLoggedIn) {
            // TODO: Apply actions needed for logged in users
        } else {
            // TODO: Apply actions needed for non-logged in users
        }
    }

    private fun open(destination: Destination) {
        context?.let { navigator.open(it, destination) }
    }

    private companion object {
        const val STATE_OPENED_ONBOARDING = "STATE_OPENED_ONBOARDING"
    }
}
