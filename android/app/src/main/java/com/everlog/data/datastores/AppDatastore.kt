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
import com.everlog.data.datastores.UserStore

class AppDatastore {

    companion object {

        private var mUserStore: UserStore? = null

        @JvmStatic
        fun workoutsStore(): CollectionStore<WorkoutDto> = WorkoutStores.workoutsStore()

        @JvmStatic
        fun workoutStore(): DocumentStore<WorkoutDto> = WorkoutStores.workoutStore()

        @JvmStatic
        fun routinesStore(): CollectionStore<RoutineDto> = TemplateStores.routinesStore()

        @JvmStatic
        fun routineStore(): DocumentStore<RoutineDto> = TemplateStores.routineStore()

        @JvmStatic
        @Synchronized
        fun userStore(): UserStore {
            if (mUserStore == null) {
                mUserStore = UserStore()
            }
            return mUserStore!!
        }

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
            destroyUserStore()
            PlanStores.destroy()
            AuthStores.destroy()
        }

        @JvmStatic
        @Synchronized
        fun destroyUserStore() {
            mUserStore?.destroy()
            mUserStore = null
        }
    }
}