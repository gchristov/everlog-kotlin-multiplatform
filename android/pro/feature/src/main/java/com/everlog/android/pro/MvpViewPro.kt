package com.everlog.android.pro

import com.everlog.android.pro.data.model.ProSkuDetails
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import rx.Observable

interface MvpViewPro : BaseActivityMvpView {

    fun onClickRestore(): Observable<Void>

    fun onClickTerms(): Observable<Void>

    fun onClickPrivacy(): Observable<Void>

    fun onClickSubMonth(): Observable<ProSkuDetails>

    fun onClickSubYear(): Observable<ProSkuDetails>

    fun showPurchaseDetails(monthSku: ProSkuDetails, yearSku: ProSkuDetails)

    fun showPurchaseDetailsError()

    fun togglePlansLoading(show: Boolean)
}