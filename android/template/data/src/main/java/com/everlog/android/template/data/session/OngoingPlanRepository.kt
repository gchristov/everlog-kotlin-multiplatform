package com.everlog.android.template.data.session

import com.everlog.android.template.data.model.RoutineDto

/**
 * The plan the user is following, which is kept on the phone with a copy of each of its routines.
 */
interface OngoingPlanRepository {
    /**
     * Puts [routine] in place of the plan's copy of it, if there's an ongoing plan and the routine is in it.
     */
    fun replaceRoutine(routine: RoutineDto)

    // Takes a deleted routine out of the ongoing plan, if it's in it
    fun removeRoutine(routine: RoutineDto)
}
