package com.everlog.android.pro.data

import com.android.billingclient.api.Purchase
import com.android.billingclient.api.Purchase.PurchaseState
import com.everlog.android.common.kotlin.toLocalDate
import com.everlog.android.pro.data.model.ProSkuDetails
import com.everlog.android.pro.data.model.ProSubscriptionDto
import org.threeten.bp.ZoneOffset
import java.util.Date

// Records [purchase], starting the free trial the first time there is one
fun ProSubscriptionDto.makeActive(purchase: Purchase, skuDetails: ProSkuDetails?) {
    val trialDays = skuDetails?.freeTrialDays() ?: 0
    if (freeTrialEndDate <= 0 && trialDays > 0) {
        freeTrialEndDate = Date().timestampWithAddedDays(trialDays)
    }
    active = true
    orderId = purchase.orderId
    purchaseTime = purchase.purchaseTime
    purchaseToken = purchase.purchaseToken
    purchaseState = purchase.purchaseState
    signature = purchase.signature
    sku = ""
    acknowledged = purchase.isAcknowledged
    autoRenewing = purchase.isAutoRenewing
}

fun ProSubscriptionDto.makeInactive() {
    active = false
    orderId = null
    purchaseTime = 0L
    purchaseToken = null
    purchaseState = PurchaseState.UNSPECIFIED_STATE
    signature = null
    sku = null
    acknowledged = false
    autoRenewing = false
}

fun ProSubscriptionDto.isPro(): Boolean = isProWithinFreeTrial() || isProPurchased()

fun ProSubscriptionDto.isProWithinFreeTrial(): Boolean = proFreeTrialDaysRemaining() >= 0

fun ProSubscriptionDto.proFreeTrialDaysRemaining(): Int = Date().calendarDaysDifference(Date(freeTrialEndDate))

private fun ProSubscriptionDto.isProPurchased(): Boolean =
    active && orderId != null && purchaseTime > 0 && purchaseToken != null && signature != null && sku != null

private fun Date.timestampWithAddedDays(days: Int): Long =
    toLocalDate().atStartOfDay().plusDays(days.toLong()).toInstant(ZoneOffset.UTC).toEpochMilli()

private fun Date.calendarDaysDifference(another: Date): Int = toLocalDate().until(another.toLocalDate()).days
