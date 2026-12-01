package com.everlog.android.plan.testfixtures

import com.everlog.android.common.kotlin.Load
import com.everlog.android.plan.data.PlanRepository
import com.everlog.android.plan.data.PlanWithRoutines
import com.everlog.android.plan.data.model.PlanDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePlanRepository : PlanRepository {
    // What plans() gives, changed by the test as it goes
    val plans = MutableStateFlow<Load<List<PlanDto>>>(Load.Loading)

    // What plansWithRoutines() gives, changed by the test as it goes
    val plansWithRoutines = MutableStateFlow<Load<List<PlanWithRoutines>>>(Load.Loading)

    override fun plans(): Flow<Load<List<PlanDto>>> = plans

    override fun plansWithRoutines(): Flow<Load<List<PlanWithRoutines>>> = plansWithRoutines
}
