package com.everlog.managers.billing

import com.everlog.android.pro.data.isPro
import com.everlog.android.pro.data.makeActive
import com.everlog.android.pro.data.makeInactive
import com.everlog.application.EverlogApplication
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.SkuDetails
import com.everlog.android.pro.data.model.ProSkuDetails
import com.everlog.android.pro.data.model.ProSubscriptionDto
import com.everlog.managers.auth.AuthManager
import com.everlog.android.pro.billing.BillingManager
import timber.log.Timber

class BillingBridge {

    companion object {

        fun processPurchaseCompleted(purchases: List<Purchase>, skuDetails: ProSkuDetails? = null) {
            Timber.tag(BillingManager.TAG).i("Processing completed purchase")
            var shouldSaveUser = false
            // Obtain current subscription
            val user = EverlogApplication.graph.userSession.user()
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
                AuthManager.saveUser(user!!)
            }
        }

        fun restoreUserPurchases(listener: BillingManager.OnPurchasesRestoredListener?) {
            Timber.tag(BillingManager.TAG).i("Restoring purchases")
            BillingManager.manager.getPurchaseHistory(object : BillingManager.OnPurchaseHistoryListener() {
                override fun onPurchasesLoaded(purchases: List<Purchase>) {
                    Timber.tag(BillingManager.TAG).i("Purchases restored")
                    processPurchaseCompleted(purchases)
                    listener?.onPurchasesRestored()
                }

                override fun onBillingNotAvailable(code: Int) {
                    listener?.onBillingNotAvailable(code)
                }
            })
        }
    }
}