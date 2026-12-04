package com.everlog.android.pro.billing

import com.android.billingclient.api.Purchase
import com.everlog.android.auth.data.Authentication
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.isPro
import com.everlog.android.pro.ProPurchases
import com.everlog.android.pro.data.isPro
import com.everlog.android.pro.data.makeActive
import com.everlog.android.pro.data.makeInactive
import com.everlog.android.pro.data.model.ProSkuDetails
import com.everlog.android.pro.data.model.ProSubscriptionDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import timber.log.Timber

// Keeps the user's Pro subscription in step with what Play says they've bought
@ContributesBinding(AppScope::class)
@Inject
class RealProPurchases(
    private val session: UserSession,
    private val authentication: Authentication,
    // Only restoring purchases talks to Play
    private val billing: Lazy<BillingManager>,
) : ProPurchases {

    override fun isUserPro(): Boolean = session.user()?.isPro() == true

    override fun processPurchaseCompleted(purchases: List<Purchase>, skuDetails: ProSkuDetails?) {
        Timber.tag(BillingManager.TAG).i("Processing completed purchase")
        var shouldSaveUser = false
        val user = session.user()
        var subscription = user?.subscription
        if (subscription == null) {
            shouldSaveUser = true
            subscription = ProSubscriptionDto.getDefault()
        }
        if (purchases.isEmpty()) {
            if (subscription.active) {
                // Subscription has changed, so we should save the user
                shouldSaveUser = true
            }
            subscription.makeInactive()
        } else {
            if (!subscription.active) {
                // Subscription has changed, so we should save the user
                shouldSaveUser = true
            }
            // Only handle the first purchase for now
            subscription.makeActive(purchases.first(), skuDetails)
        }
        Timber.tag(BillingManager.TAG).i("Subscription validity: valid=%s", subscription.isPro())
        if (shouldSaveUser) {
            // Only save if changes have happened to prevent accidental local overrides
            user?.subscription = subscription
            authentication.saveUser(user!!)
        }
    }

    override fun restorePurchases(listener: BillingManager.OnPurchasesRestoredListener?) {
        Timber.tag(BillingManager.TAG).i("Restoring purchases")
        billing.value.getPurchaseHistory(object : BillingManager.OnPurchaseHistoryListener() {
            override fun onPurchasesLoaded(purchases: List<Purchase>) {
                Timber.tag(BillingManager.TAG).i("Purchases restored")
                processPurchaseCompleted(purchases, null)
                listener?.onPurchasesRestored()
            }

            override fun onBillingNotAvailable(code: Int) {
                listener?.onBillingNotAvailable(code)
            }
        })
    }
}
