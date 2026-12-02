package com.everlog.managers.appupdate

import com.everlog.application.EverlogApplication
import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.everlog.managers.appupdate.AppUpdateSession.Action
import com.everlog.managers.appupdate.AppUpdateSession.Outcome
import com.everlog.managers.apprate.AppLaunchManager
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import timber.log.Timber
import java.util.Date

/**
 * Runs the Play In-App Updates flexible flow: Play shows its own prompt and downloads the update
 * in the background, then [onReadyToInstall] asks the screen to offer a restart, which calls
 * [completeUpdate].
 *
 * Only works for builds installed from Play; anywhere else (e.g. debug builds) no update is ever
 * reported.
 */
class AppUpdateController(
    context: Context,
    private val launcher: ActivityResultLauncher<IntentSenderRequest>,
    private val onReadyToInstall: () -> Unit
) {

    companion object {
        private const val TAG = "AppUpdateController"
    }

    private val analytics = EverlogApplication.graph.analytics

    /**
     * Which step of the flow failed, as each reports its own kind of error code.
     */
    enum class Failure {
        // Play's prompt returned ActivityResult.RESULT_IN_APP_UPDATE_FAILED
        PROMPT,
        // An InstallErrorCode from the download
        DOWNLOAD,
        // An InstallErrorCode from completeUpdate()
        INSTALL
    }

    private val mAppUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)
    private val mInstallStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> {
                analytics.log("app_update_downloaded")
                onReadyToInstall()
            }
            InstallStatus.FAILED -> {
                mSession.downloadFailed()
                logFailed(Failure.DOWNLOAD, state.installErrorCode())
            }
            InstallStatus.CANCELED -> {
                mSession.downloadCancelled()?.let { declined(it) }
            }
            else -> {
                // No-op
            }
        }
    }
    private val mSession = AppUpdateSession { versionCode ->
        AppLaunchManager.manager.shouldPromptAppUpdate(versionCode, Date())
    }
    private var mReleased = false

    init {
        mAppUpdateManager.registerListener(mInstallStateListener)
    }

    /**
     * Offers a restart for an update that's already downloaded, or prompts for a new one.
     */
    fun checkForUpdate() {
        mAppUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    if (mReleased) {
                        return@addOnSuccessListener
                    }
                    when (mSession.check(toUpdate(info))) {
                        // Downloaded while the app was in the background or on another screen
                        Action.OFFER_RESTART -> onReadyToInstall()
                        Action.PROMPT -> prompt(info)
                        Action.NONE -> {
                            // No-op
                        }
                    }
                }
                .addOnFailureListener {
                    // Expected when not installed from Play (e.g. debug builds), so don't report it as an error
                    Timber.tag(TAG).w("App update check failed: %s", it.message)
                }
    }

    fun onUpdateFlowResult(resultCode: Int) {
        val result = mSession.flowResult(resultCode) ?: return
        when (result.outcome) {
            Outcome.ACCEPTED -> {
                analytics.log("app_update_accepted", "value" to result.versionCode)
            }
            Outcome.DECLINED -> {
                declined(result.versionCode)
            }
            Outcome.FAILED -> {
                logFailed(Failure.PROMPT, resultCode)
            }
        }
    }

    /**
     * Installs a downloaded update. This restarts the app, so only a failure comes back, as
     * another [onReadyToInstall] to retry.
     */
    fun completeUpdate() {
        analytics.log("app_update_restart_tapped")
        mAppUpdateManager.completeUpdate()
                .addOnFailureListener {
                    Timber.tag(TAG).w(it, "App update install failed")
                    val errorCode = (it as? InstallException)?.errorCode ?: InstallErrorCode.ERROR_UNKNOWN
                    logFailed(Failure.INSTALL, errorCode)
                    if (!mReleased) {
                        onReadyToInstall()
                    }
                }
    }

    fun release() {
        mReleased = true
        mAppUpdateManager.unregisterListener(mInstallStateListener)
    }

    private fun declined(versionCode: Int) {
        AppLaunchManager.manager.appUpdateDeclined(versionCode, Date())
        analytics.log("app_update_declined", "value" to versionCode)
    }

    private fun toUpdate(info: AppUpdateInfo): AppUpdateSession.Update {
        return AppUpdateSession.Update(
            versionCode = info.availableVersionCode(),
            availability = info.updateAvailability(),
            flexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
            installStatus = info.installStatus()
        )
    }

    private fun prompt(info: AppUpdateInfo) {
        if (mAppUpdateManager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE))) {
            mSession.promptShown(info.availableVersionCode())
            analytics.log("app_update_prompt_shown", "value" to info.availableVersionCode())
        } else {
            Timber.tag(TAG).w("App update flow not started: versionCode=%s", info.availableVersionCode())
        }
    }

    // With the error code as its value
    private fun logFailed(failure: Failure, errorCode: Int) =
        analytics.log("app_update_failed", "value" to errorCode, "type" to failure.name)
}
