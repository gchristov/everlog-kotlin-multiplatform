package com.everlog.android.pro.data.model

import com.android.billingclient.api.Purchase.PurchaseState
import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.firebase.FirestoreFields
import java.io.Serializable
import java.util.*

data class ProSubscriptionDto (

        var uuid: String? = null,
        var createdDate: Long = 0,
        var active: Boolean = false,
        var freeTrialEndDate: Long = 0,

        // Billing

        var orderId: String? = null,
        var purchaseTime: Long = 0,
        var purchaseToken: String? = null,
        @PurchaseState
        var purchaseState: Int = PurchaseState.UNSPECIFIED_STATE,
        var signature: String? = null,
        var sku: String? = null,
        var acknowledged: Boolean = false,
        var autoRenewing: Boolean = false

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun getDefault(): ProSubscriptionDto {
            val subscription = ProSubscriptionDto()
            subscription.uuid = UUID.randomUUID().toString()
            subscription.createdDate = Date().time
            subscription.active = false
            subscription.freeTrialEndDate = 0
            return subscription
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map[FirestoreFields.CREATED_DATE] = createdDate
        map["active"] = active
        map["freeTrialEndDate"] = freeTrialEndDate
        map["orderId"] = orderId
        map["purchaseTime"] = purchaseTime
        map["purchaseToken"] = purchaseToken
        map["purchaseState"] = purchaseState
        map["signature"] = signature
        map["sku"] = sku
        map["acknowledged"] = acknowledged
        map["autoRenewing"] = autoRenewing
        return map
    }
}
