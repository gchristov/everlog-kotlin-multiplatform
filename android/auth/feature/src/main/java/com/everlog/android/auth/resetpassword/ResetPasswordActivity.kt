package com.everlog.android.auth.resetpassword

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.everlog.android.auth.AuthGraph
import com.everlog.android.auth.AuthScreenNames
import com.everlog.android.auth.R
import com.everlog.android.auth.databinding.ActivityResetPasswordBinding
import com.everlog.android.auth.login.LoginActivity
import com.everlog.android.auth.login.LoginActivity.Companion.setupLoadingButton
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.mvp.util.KeyboardUtils
import com.github.leandroborgesferreira.loadingbutton.customViews.CircularProgressButton
import com.jakewharton.rxbinding.view.RxView
import rx.Observable

class ResetPasswordActivity : BaseActivity(), MvpViewResetPassword {

    companion object {
        fun launchIntent(context: Context): Intent = Intent(context, ResetPasswordActivity::class.java)
    }

    private var mPresenter: PresenterResetPassword? = null
    private lateinit var binding: ActivityResetPasswordBinding

    private var mCheckBitmap: Bitmap? = null

    override fun onActivityCreated() {
        setupInsets()
        setupTopBar()
        setupButtons()
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val toolbarHeight = resources.getDimensionPixelSize(androidx.appcompat.R.dimen.abc_action_bar_default_height_material)

            binding.appBar.root.updatePadding(top = systemBars.top)
            binding.appBar.root.updateLayoutParams {
                height = toolbarHeight + systemBars.top
            }

            val extraPadding = resources.getDimensionPixelSize(DesignR.dimen.activity_margin_triple)
            binding.contentLayout.updatePadding(
                top = systemBars.top + toolbarHeight + extraPadding,
                bottom = systemBars.bottom
            )
            // Remove the static margin since we are using padding now
            binding.contentLayout.updateLayoutParams<android.widget.FrameLayout.LayoutParams> {
                topMargin = 0
            }

            // The floating footer applies the nav bar inset itself, lift it above the keyboard too
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navigationBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            binding.root.updatePadding(bottom = maxOf(ime.bottom - navigationBars.bottom, 0))

            insets
        }
    }

    override fun getAnalyticsScreenName(): String {
        return AuthScreenNames.RESET_PASSWORD
    }

    override fun onDestroy() {
        binding.resetPasswordBtn.dispose()
        super.onDestroy()
    }

    override fun handleBackPressed(): Boolean {
        KeyboardUtils.hideKeyboard(this)
        if (isLoading()) {
            // Wait until loading finishes
            return true
        }
        return super.handleBackPressed()
    }

    override fun getLayoutResId(): Int {
        return R.layout.activity_reset_password
    }

    override fun getBindingView(): View? {
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    override fun onClickResetPassword(): Observable<Void> {
        return RxView.clicks(binding.resetPasswordBtn)
    }

    override fun getResetPasswordEmail(): String {
        return binding.resetPasswordEmail.text.toString()
    }

    override fun showResetPasswordLoading(state: LoginActivity.LoadingState) {
        setButtonLoading(binding.resetPasswordBtn, state, DesignR.color.main_accent, -1)
    }

    override fun showResetPasswordError(emailError: String) {
        binding.resetPasswordEmail.error = emailError
    }

    private fun isLoading(): Boolean {
        return binding.disableInput.visibility == View.VISIBLE
    }

    private fun setButtonLoading(button: CircularProgressButton?,
                                 state: LoginActivity.LoadingState,
                                 colorResId: Int,
                                 defaultDrawableResId: Int) {
        when (state) {
            LoginActivity.LoadingState.DEFAULT -> {
                binding.disableInput.visibility = View.GONE
                button?.revertAnimation {
                    if (defaultDrawableResId != -1) {
                        val drawable = resources.getDrawable(defaultDrawableResId)
                        button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)
                    }
                }
            }
            LoginActivity.LoadingState.LOADING -> {
                binding.disableInput.visibility = View.VISIBLE
                button?.startAnimation()
            }
            LoginActivity.LoadingState.DONE -> {
                binding.disableInput.visibility = View.GONE
                button?.doneLoadingAnimation(ContextCompat.getColor(this, colorResId), mCheckBitmap!!)
            }
        }
    }

    // Setup

    override fun setupPresenter() {
        mPresenter = PresenterResetPassword(appGraph<AuthGraph>().authentication)
    }

    private fun setupTopBar() {
        binding.appBar.toolbar.setNavigationIcon(DesignR.drawable.ic_back)
        binding.appBar.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        setSupportActionBar(binding.appBar.toolbar)
        supportActionBar?.setTitle(R.string.reset_password)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupButtons() {
        mCheckBitmap = setupLoadingButton()
    }
}