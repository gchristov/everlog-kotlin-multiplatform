package com.everlog.android.plan.ui

import com.everlog.android.auth.data.isPro
import com.everlog.android.plan.data.lockDays
import com.everlog.android.plan.data.model.PlanWeekDto
import com.everlog.android.auth.data.model.UserDto

// Before a week's days are shown: without a signed-in user nothing is locked
fun PlanWeekDto.applyProLock(user: UserDto?) {
    lockDays(MAX_FREE_WEEK_DAYS, userIsPro = user?.isPro() != false)
}

// How many days of each week a free user can fill in
const val MAX_FREE_WEEK_DAYS = 1

// How faint a day locked behind Pro shows
const val PRO_LOCKED_ALPHA = 0.4f
