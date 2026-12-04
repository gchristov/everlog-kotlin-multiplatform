package com.everlog.android.pro

import com.everlog.android.pro.billing.BillingManager
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.navigation.Navigator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What the Pro screen gets from the app's graph, through appGraph<ProGraph>()
@ContributesTo(AppScope::class)
interface ProGraph {
    val proPurchases: ProPurchases

    val analytics: Analytics

    val navigator: Navigator

    val billingManager: BillingManager
}
