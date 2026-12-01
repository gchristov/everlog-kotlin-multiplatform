package com.everlog.android.plan.details

import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.mvp.BaseFragmentMvpView

interface MvpViewWeekDays : BaseFragmentMvpView {

    fun getPlan(): PlanDto?

    fun getWeekIndex(): Int
}