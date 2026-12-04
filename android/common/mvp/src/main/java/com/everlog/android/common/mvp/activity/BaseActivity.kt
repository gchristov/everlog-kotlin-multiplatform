package com.everlog.android.common.mvp.activity

import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.common.mvp.CommonMvpGraph
import com.everlog.android.common.kotlin.di.appGraph
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.everlog.android.common.mvp.dialog.DialogBuilder
import com.everlog.android.common.mvp.dialog.TaskDialog
import com.everlog.android.common.mvp.dialog.ToastBuilder
import com.everlog.android.common.mvp.util.KeyboardUtils
import com.facebook.shimmer.Shimmer.ColorHighlightBuilder
import com.facebook.shimmer.ShimmerFrameLayout
import rx.Observable
import com.everlog.android.common.design.R as DesignR

abstract class BaseActivity : AppCompatActivity(), BaseActivityMvpView {

    protected abstract fun onActivityCreated()

    protected abstract fun getLayoutResId(): Int

    open fun getBindingView(): View? = null

    protected abstract fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>?

    protected abstract fun setupPresenter()

    protected abstract fun getAnalyticsScreenName(): String

    /**
     * Intent extras the screen can't work without. The app always passes them, so a screen opened
     * without them closes instead of crashing (see [com.everlog.android.common.mvp.activity.canOpen]).
     */
    protected open fun getRequiredExtras(): List<String> = emptyList()

    /**
     * For a screen that needs a logged in user, the check from its feature graph. The app only opens these screens
     * after login, so one opened without a user closes instead of crashing (see [com.everlog.android.common.mvp.activity.canOpen]).
     */
    protected open fun signedIn(): SignedIn? = null

    companion object {

        @JvmStatic
        fun toggleShimmerLayout(layout: ShimmerFrameLayout?,
                                show: Boolean,
                                affectVisibility: Boolean) {
            toggleShimmerLayout(layout, show, affectVisibility, DesignR.color.background_card)
        }

        @JvmStatic
        fun toggleShimmerLayout(layout: ShimmerFrameLayout?,
                                show: Boolean,
                                affectVisibility: Boolean,
                                colorResId: Int) {
            if (layout != null) {
                if (show) {
                    if (affectVisibility) {
                        layout.visibility = View.VISIBLE
                    }
                    layout.setShimmer(ColorHighlightBuilder()
                            .setBaseAlpha(1f)
                            .setBaseColor(ContextCompat.getColor(layout.context, colorResId))
                            .setHighlightAlpha(0.35f)
                            .build())
                    layout.startShimmer()
                } else {
                    if (affectVisibility) {
                        layout.visibility = View.GONE
                    }
                    layout.setShimmer(null)
                    layout.stopShimmer()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        // Do NOT use activity instance state because that messes up with the ViewPager on the home screen
        super.onCreate(null)
        if (!canOpen(getRequiredExtras(), signedIn())) {
            finish()
            return
        }
        setupBackHandling()
        if (shouldSetOrientation()) {
            if (!resources.getBoolean(DesignR.bool.isTablet)) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        
        val bindingView = getBindingView()
        if (bindingView != null) {
            setContentView(bindingView)
        } else {
            if (getLayoutResId() != 0) {
                setContentView(getLayoutResId())
            }
        }

        setupPresenter()
        getPresenter<BaseActivityMvpView>()?.onRestoreInstanceState(savedInstanceState)
        getPresenter<BaseActivityMvpView>()?.attachView(this)
        getPresenter<BaseActivityMvpView>()?.init()
        onActivityCreated()
        getPresenter<BaseActivityMvpView>()?.onReady()
    }

    public override fun onSaveInstanceState(outState: Bundle) {
        getPresenter<BaseActivityMvpView>()?.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    /**
     * Called when the user navigates back. Return true if the event was consumed, otherwise the
     * default back behaviour (finishing the screen) is applied.
     *
     * Override this instead of [onBackPressed], which is not called when targeting Android 16+
     * because of predictive back.
     */
    protected open fun handleBackPressed(): Boolean {
        return getPresenter<BaseActivityMvpView>()?.onBackPressedConsumed() != false
    }

    private fun setupBackHandling() {
        onBackPressedDispatcher.addCallback(this) {
            if (!handleBackPressed()) {
                // Nothing consumed the event, so fall back to the default behaviour
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        getPresenter<BaseActivityMvpView>()?.detachView()
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        getPresenter<BaseActivityMvpView>()?.onActivityResult(requestCode, resultCode, data)
    }

    override fun onPause() {
        KeyboardUtils.hideKeyboard(this)
        getPresenter<BaseActivityMvpView>()?.onActivityPaused()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        appGraph<CommonMvpGraph>().analytics.screenViewed(getAnalyticsScreenName())
        getPresenter<BaseActivityMvpView>()?.onActivityResumed()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun getContext(): Context {
        return this
    }

    override fun getActivity(): AppCompatActivity? {
        return this
    }

    override fun setViewResult(code: Int) {
        setResult(code)
    }

    override fun setViewResult(code: Int, intent: Intent) {
        setResult(code, intent)
    }

    override fun closeScreen() {
        finish()
    }

    override fun showPrompt(title: String,
                            message: String,
                            yes: String,
                            no: String): Observable<Int> {
        return DialogBuilder.showPrompt(this, title, message, yes, no)
    }

    override fun showPrompt(titleResId: Int,
                            messageResId: Int,
                            yesResId: Int,
                            noResId: Int): Observable<Int> {
        return showPrompt(getString(titleResId), getString(messageResId), getString(yesResId), getString(noResId))
    }

    override fun showDestructivePrompt(titleResId: Int,
                                       messageResId: Int,
                                       actionResId: Int,
                                       cancelResId: Int): Observable<Int> {
        return DialogBuilder.showDestructivePrompt(this, getString(titleResId), getString(messageResId), getString(actionResId), getString(cancelResId))
    }

    override fun showChoicePrompt(title: String,
                                  message: String,
                                  positive: String,
                                  negative: String,
                                  neutral: String?): Observable<Int> {
        return DialogBuilder.showChoicePrompt(this, title, message, positive, negative, neutral)
    }

    override fun showOK(titleResId: Int, messageResId: Int) {
        showOKPrompt(titleResId, messageResId)
    }

    override fun showOKPrompt(titleResId: Int, messageResId: Int): Observable<Void> {
        return showOKPrompt(getString(titleResId), getString(messageResId))
    }

    override fun showOKPrompt(title: String, message: String): Observable<Void> {
        return DialogBuilder.showOKPrompt(this, title, message)
    }

    override fun showToast(messageResId: Int) {
        ToastBuilder.showToast(this, messageResId)
    }

    override fun showToast(message: String) {
        ToastBuilder.showToast(this, message)
    }

    override fun showLongToast(messageResId: Int) {
        ToastBuilder.showToast(this, getString(messageResId), true)
    }

    override fun showLongToast(message: String) {
        ToastBuilder.showToast(this, message, true)
    }

    override fun toggleLoadingOverlay(show: Boolean, message: String?) {
        if (show) {
            if (message == null) {
                TaskDialog.getInstance().showProcessingDialog(this)
            } else {
                TaskDialog.getInstance().showDialog(message, this)
            }
        } else {
            TaskDialog.getInstance().hideDialog()
        }
    }

    override fun toggleLoadingOverlay(show: Boolean) {
        toggleLoadingOverlay(show, null)
    }

    protected open fun shouldSetOrientation(): Boolean {
        return true
    }
}