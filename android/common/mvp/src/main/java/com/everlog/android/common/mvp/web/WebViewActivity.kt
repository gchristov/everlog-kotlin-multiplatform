package com.everlog.android.common.mvp.web

import android.content.Intent
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import com.everlog.android.common.mvp.R
import com.everlog.android.common.mvp.databinding.ActivityWebviewBinding
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter

// A web page in the app, with its title in the top bar
class WebViewActivity : BaseActivity(), MvpViewWeb {

    companion object {
        private const val EXTRA_URL = "EXTRA_WEB_URL"
        private const val EXTRA_TITLE = "EXTRA_WEB_TITLE"

        fun intent(context: Context, url: String, title: String): Intent =
            Intent(context, WebViewActivity::class.java)
                .putExtra(EXTRA_URL, url)
                .putExtra(EXTRA_TITLE, title)
    }

    private var mPresenter: PresenterWebView? = null
    private lateinit var binding: ActivityWebviewBinding

    override fun onActivityCreated() {
        setupTopBar()
        setupWebView()
    }

    override fun handleBackPressed(): Boolean {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
            return true
        }
        return super.handleBackPressed()
    }

    // Workaround appcompat-1.1.0 bug https://issuetracker.google.com/issues/141132133
    override fun applyOverrideConfiguration(overrideConfiguration: Configuration) {
        if (Build.VERSION.SDK_INT in 21..22) {
            return
        }
        super.applyOverrideConfiguration(overrideConfiguration)
    }

    override fun getRequiredExtras(): List<String> {
        return listOf(EXTRA_URL, EXTRA_TITLE)
    }

    override fun getAnalyticsScreenName(): String {
        return "screen_web_view"
    }

    override fun getLayoutResId(): Int {
        return R.layout.activity_webview
    }

    override fun getBindingView(): View? {
        binding = ActivityWebviewBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    override fun getWebUrl(): String {
        return intent.getStringExtra(EXTRA_URL)!!
    }

    override fun getWebTitle(): String {
        return intent.getStringExtra(EXTRA_TITLE)!!
    }

    override fun loadWebsite(url: String) {
        binding.webView.loadUrl(url)
    }

    // Setup

    override fun setupPresenter() {
        mPresenter = PresenterWebView()
    }

    private fun setupTopBar() {
//        setSupportActionBar(binding.toolbar.toolbar)
        supportActionBar?.title = getWebTitle()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
//        binding.toolbar.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupWebView() {
        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, progress: Int) {
                if (progress < 100 && binding.toolbarProgress.visibility != ProgressBar.VISIBLE) {
                    binding.toolbarProgress.visibility = ProgressBar.VISIBLE
                }
                if (progress >= 100) {
                    binding.toolbarProgress.visibility = ProgressBar.INVISIBLE
                }
            }
        }
        binding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                view.loadUrl(url)
                return false
            }
        }
    }
}