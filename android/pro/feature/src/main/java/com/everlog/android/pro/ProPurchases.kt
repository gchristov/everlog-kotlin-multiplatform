package com.everlog.android.pro

import com.android.billingclient.api.Purchase
import com.everlog.android.pro.billing.BillingManager
import com.everlog.android.pro.data.model.ProSkuDetails

// The user's Pro subscription, which the app keeps on the user
interface ProPurchases {
    fun isUserPro(): Boolean

    fun processPurchaseCompleted(purchases: List<Purchase>, skuDetails: ProSkuDetails?)

    fun restorePurchases(listener: BillingManager.OnPurchasesRestoredListener?)
}
