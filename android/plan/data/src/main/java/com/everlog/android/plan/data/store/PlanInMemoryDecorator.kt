package com.everlog.android.plan.data.store

import com.everlog.android.common.data.store.InMemoryDatabase
import com.everlog.android.plan.data.getRoutinesToResolve
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.resolveRoutines
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.template.data.store.UserRoutinesInMemoryStore

/**
 * [PlanDecorator] for the in-memory stores, which resolves a plan's routines from memory instead
 * of Firestore.
 */
class PlanInMemoryDecorator(private val decorator: RoutineDecorator) {

    fun decoratePlan(plan: PlanDto) {
        val routineUuids = plan.getRoutinesToResolve()
        if (routineUuids.isEmpty()) {
            return
        }
        val routineDecorator = decorator
        val routines = routineUuids.mapNotNull { uuid ->
            (InMemoryDatabase.get(UserRoutinesInMemoryStore.COLLECTION, uuid) as? RoutineDto)?.let { routine ->
                routineDecorator.decorate(routine)
                uuid to routine
            }
        }.toMap()
        // Like PlanDecorator, resolve even when routines are missing, which resets their days
        plan.resolveRoutines(routines)
    }
}
