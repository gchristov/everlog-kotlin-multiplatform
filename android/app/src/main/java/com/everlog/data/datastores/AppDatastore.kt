package com.everlog.data.datastores

import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.auth.data.store.UserDeviceStore
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.store.PlanStores
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.template.data.store.UserRoutineInMemoryStore
import com.everlog.android.template.data.store.UserRoutineStore
import com.everlog.android.template.data.store.UserRoutinesInMemoryStore
import com.everlog.android.template.data.store.UserRoutinesStore
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.store.WorkoutStores

class AppDatastore {

    companion object {

        @JvmStatic
        fun workoutsStore(): CollectionStore<WorkoutDto> = WorkoutStores.workoutsStore()

        @JvmStatic
        fun workoutStore(): DocumentStore<WorkoutDto> = WorkoutStores.workoutStore()

        @JvmStatic
        fun routinesStore(): CollectionStore<RoutineDto> = TemplateStores.routinesStore()

        @JvmStatic
        fun routineStore(): DocumentStore<RoutineDto> = TemplateStores.routineStore()

        @JvmStatic
        fun plansStore(): CollectionStore<PlanDto> = PlanStores.plansStore()

        @JvmStatic
        fun planStore(): DocumentStore<PlanDto> = PlanStores.planStore()

        @JvmStatic
        fun deviceStore(): UserDeviceStore = AuthStores.deviceStore()

        @JvmStatic
        fun destroy() {
            WorkoutStores.destroy()
            TemplateStores.destroy()
            PlanStores.destroy()
            AuthStores.destroy()
        }
    }
}