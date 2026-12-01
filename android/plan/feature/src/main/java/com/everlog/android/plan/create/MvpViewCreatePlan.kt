package com.everlog.android.plan.create

import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import rx.Observable

interface MvpViewCreatePlan : BaseActivityMvpView {

    fun onClickSave(): Observable<Void>

    fun onClickCover(): Observable<Void>

    fun onClickWeeks(): Observable<Void>

    fun onClickAddWeek(): Observable<Void>

    fun onNameChanged(): Observable<CharSequence>

    fun getItemToEditUuid(): String?

    fun loadPlanDetails(plan: PlanDto)

    fun getPlanName(): String

    fun togglePanel(flow: CreatePlanActivity.Flow, weekNumber: Int)
}