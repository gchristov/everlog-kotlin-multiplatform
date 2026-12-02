package com.everlog.android.pro

import com.everlog.android.common.analytics.Analytics
import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.SkuDetails
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.PrivacyPolicy
import com.everlog.android.common.navigation.ProCongratulations
import com.everlog.android.common.navigation.Terms
import com.everlog.android.pro.ProUpgradeAdapter
import com.everlog.android.pro.R
import com.everlog.android.pro.billing.BillingManager
import com.everlog.android.pro.data.model.ProSkuDetails
import timber.log.Timber

class PresenterPro(
    private val proPurchases: ProPurchases,
    private val analytics: Analytics,
    private val navigator: Navigator,
) : BaseActivityPresenter<MvpViewPro>() {

    private val TAG = "PresenterPro"

    private var mSelectedSku: ProSkuDetails? = null

    // Features

    private lateinit var mFeaturesAdapter: RecyclerAdapter
    private var mFeaturesDataListManager: DataListManager<ProFeatureItem>? = null

    // Questions

    private lateinit var mQuestionsAdapter: RecyclerAdapter
    private var mQuestionsDataListManager: DataListManager<ProQuestion>? = null

    override fun init() {
        super.init()
        setupListViews()
    }

    override fun onReady() {
        observeSubMonthClick()
        observeSubYearClick()
        observeRestore()
        observeTerms()
        observePrivacy()
        observePurchasesCompletedOrAlreadyOwned()
        observePurchaseError()
        observePurchaseCancelled()
        loadData()
    }

    fun getFeaturesListAdapter(): RecyclerAdapter? {
        return mFeaturesAdapter
    }

    fun getQuestionsListAdapter(): RecyclerAdapter? {
        return mQuestionsAdapter
    }

    // Observers

    private fun observePurchasesCompletedOrAlreadyOwned() {
        subscriptions.add(BillingManager.manager.onPurchasesCompleted()
                .compose(applyUISchedulers())
                .subscribe({purchases ->
                    handlePurchasesCompleted(purchases)
                }, { throwable -> handleError(throwable) }))
        subscriptions.add(BillingManager.manager.onPurchaseAlreadyOwned()
                .compose(applyUISchedulers())
                .subscribe({
                    handlePurchaseAlreadyOwned()
                }, { throwable -> handleError(throwable) }))
    }

    private fun observePurchaseCancelled() {
        subscriptions.add(BillingManager.manager.onPurchaseCancelled()
                .compose(applyUISchedulers())
                .subscribe({
                    analytics.log("pro_buy_cancelled")
                }, { throwable -> handleError(throwable) }))
    }

    private fun observePurchaseError() {
        subscriptions.add(BillingManager.manager.onPurchaseError()
                .compose(applyUISchedulers())
                .subscribe({
                    handlePurchaseError()
                }, { throwable -> handleError(throwable) }))
    }

    private fun observeSubMonthClick() {
        subscriptions.add(mvpView.onClickSubMonth()
                .compose(applyUISchedulers())
                .subscribe({sku ->
                    analytics.log("pro_buy_month")
                    handleStartPurchaseFlow(sku)
                }, { throwable -> handleError(throwable) }))
    }

    private fun observeSubYearClick() {
        subscriptions.add(mvpView.onClickSubYear()
                .compose(applyUISchedulers())
                .subscribe({sku ->
                    analytics.log("pro_buy_year")
                    handleStartPurchaseFlow(sku)
                }, { throwable -> handleError(throwable) }))
    }

    private fun observeRestore() {
        subscriptions.add(mvpView.onClickRestore()
                .compose(applyUISchedulers())
                .subscribe({
                    handleRestoreMembership()
                }, { throwable -> handleError(throwable) }))
    }

    private fun observeTerms() {
        subscriptions.add(mvpView.onClickTerms()
                .compose(applyUISchedulers())
                .subscribe({
                    navigator.open(mvpView.context, Terms(mvpView.context.getString(DesignR.string.login_terms)))
                }, { throwable -> handleError(throwable) }))
    }

    private fun observePrivacy() {
        subscriptions.add(mvpView.onClickPrivacy()
                .compose(applyUISchedulers())
                .subscribe({
                    navigator.open(mvpView.context, PrivacyPolicy(mvpView.context.getString(DesignR.string.login_terms_privacy)))
                }, { throwable -> handleError(throwable) }))
    }

    private fun showNoMembershipFound() {
        mvpView.showOK(R.string.pro_title, R.string.pro_error_restore)
    }

    // Loading

    private fun loadData() {
        mvpView.togglePlansLoading(true)
        loadFeatures()
        loadQuestions()
        loadProducts()
    }

    private fun loadFeatures() {
        val items = ArrayList<ProFeatureItem>()
        var feature = ProFeatureItem(R.string.pro_feature_1, null, true)
        items.add(feature)
        feature = ProFeatureItem(R.string.pro_feature_2, null, true)
        items.add(feature)
        feature = ProFeatureItem(R.string.pro_feature_3, null, true)
        items.add(feature)
        feature = ProFeatureItem(R.string.pro_feature_4, null, false)
        items.add(feature)
        feature = ProFeatureItem(R.string.pro_feature_5, null, false)
        items.add(feature)
        feature = ProFeatureItem(R.string.pro_feature_6, null, false)
        items.add(feature)
        mFeaturesDataListManager?.addAll(items)
    }

    private fun loadQuestions() {
        val items = ArrayList<ProQuestion>()
        var question = ProQuestion(R.string.pro_question_1, R.string.pro_question_1_answer)
        items.add(question)
        question = ProQuestion(R.string.pro_question_2, R.string.pro_question_2_answer)
        items.add(question)
        question = ProQuestion(R.string.pro_question_3, R.string.pro_question_3_answer)
        items.add(question)
        question = ProQuestion(R.string.pro_question_4, R.string.pro_question_4_answer)
        items.add(question)
        mQuestionsDataListManager?.addAll(items)
    }

    private fun loadProducts() {
        BillingManager.manager.querySkuDetails(BillingClient.SkuType.SUBS,
                BillingManager.manager.skus,
                object : BillingManager.SkuDetailsResponseListener() {
            override fun onSkuDetailsResponse(result: BillingResult, skus: List<SkuDetails>) {
                handlePurchasesLoaded(result, skus)
            }

            override fun onBillingNotAvailable(code: Int) {
                super.onBillingNotAvailable(code)
                showPurchaseInfo(null, null)
            }
        })
    }

    // Handlers

    private fun handleRestoreMembership() {
        analytics.log("pro_buy_restore")
        mvpView.toggleLoadingOverlay(true)
        proPurchases.restorePurchases(object : BillingManager.OnPurchasesRestoredListener() {
            override fun onPurchasesRestored() {
                if (isAttachedToView) {
                    mvpView?.toggleLoadingOverlay(false)
                    if (proPurchases.isUserPro()) {
                        mvpView?.showLongToast(R.string.pro_restore_success)
                        mvpView?.closeScreen()
                    } else {
                        showNoMembershipFound()
                    }
                }
            }

            override fun onBillingNotAvailable(code: Int) {
                super.onBillingNotAvailable(code)
                mvpView?.toggleLoadingOverlay(false)
            }
        })
    }

    private fun handlePurchasesLoaded(result: BillingResult, skuDetailsList: List<SkuDetails>?) {
        if (isAttachedToView) {
            val skus = BillingManager.convertSkus(result, skuDetailsList)
            val monthSku = if (skus.isNotEmpty()) skus[0] else null
            val yearSku = if (skus.isNotEmpty()) skus[1] else null
            Timber.tag(TAG).i("Sku details: month=%s, year=%s", monthSku, yearSku)
            mvpView?.togglePlansLoading(false)
            showPurchaseInfo(monthSku, yearSku)
        }
    }

    private fun showPurchaseInfo(monthSku: ProSkuDetails?, yearSku: ProSkuDetails?) {
        if (monthSku == null || yearSku == null) {
            Timber.tag(TAG).e("Could not load purchase info. Missing either month or year subscription")
            mvpView?.showPurchaseDetailsError()
        } else {
            Timber.tag(TAG).i("Purchase info loaded")
            mvpView?.showPurchaseDetails(monthSku, yearSku)
        }
    }

    private fun handleStartPurchaseFlow(sku : ProSkuDetails) {
        mSelectedSku = sku
        BillingManager.manager.launchPurchaseFlow(mvpView.getActivity()!!, sku.skuDetails)
    }

    private fun handlePurchaseError() {
        if (isAttachedToView) {
            mvpView.showLongToast(R.string.pro_error_purchase)
        }
    }

    private fun handlePurchaseAlreadyOwned() {
        if (isAttachedToView) {
            analytics.log("pro_buy_already_owned")
            sendBroadcast(Intent(AppBroadcasts.PRO_CHANGED))
            mvpView.closeScreen()
        }
    }

    private fun handlePurchasesCompleted(purchases: List<Purchase>) {
        if (isAttachedToView) {
            analytics.log("pro_buy_purchased")
            proPurchases.processPurchaseCompleted(purchases, mSelectedSku)
            if (mSelectedSku != null) {
                purchases.forEach {
//                    Qonversion.instance?.purchase(mSelectedSku!!.skuDetails, it)
                }
            }
            navigator.open(mvpView.context, ProCongratulations)
            mvpView?.closeScreen()
        }
    }

    // Setup

    private fun setupListViews() {
        // Features
        mFeaturesAdapter = RecyclerAdapter()
        mFeaturesDataListManager = DataListManager(mFeaturesAdapter)
        mFeaturesAdapter.addDataManager(mFeaturesDataListManager)
        mFeaturesAdapter.registerBinder(ProUpgradeAdapter.FeatureBinder())
        // Questions
        mQuestionsAdapter = RecyclerAdapter()
        mQuestionsDataListManager = DataListManager(mQuestionsAdapter)
        mQuestionsAdapter.addDataManager(mQuestionsDataListManager)
        mQuestionsAdapter.registerBinder(ProUpgradeAdapter.QuestionBinder())
    }
}