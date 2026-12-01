package com.everlog.android.plan.data

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.persistence.PreferencesManager
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanStateDto
import com.google.gson.Gson
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<PlanProgress>())
@Inject
class RealPlanProgress : PreferencesManager(), PlanProgress {

    private enum class PreferenceKeys {
        ONGOING_PLAN,
        ONGOING_PLAN_STATE,
    }

    override fun checkCompletedWorkout(workout: WorkoutDto, performingFromPlan: Boolean): Boolean {
        if (hasOngoingPlan() && performingFromPlan) {
            val state = ongoingPlanState()
            state?.finishWorkout(workout)
            val plan = ongoingPlan()
            val day = plan?.getNextDay()
            day?.complete = true
            setOngoingPlan(plan)
            setOngoingState(state!!)
            return true
        }
        return false
    }

    override fun updateRoutineForPlan(context: Context, toSave: RoutineDto) {
        if (hasOngoingPlan()) {
            val plan = ongoingPlan()
            plan!!.editRoutine(toSave)
            setOngoingPlan(plan)
            LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(PlanBroadcasts.CURRENT_PLAN_CHANGED))
        }
    }

    override fun deleteRoutineForPlan(context: Context, toSave: RoutineDto) {
        if (hasOngoingPlan()) {
            val plan = ongoingPlan()
            plan!!.deleteRoutine(toSave)
            setOngoingPlan(plan)
            LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(PlanBroadcasts.CURRENT_PLAN_CHANGED))
        }
    }

    override fun isOngoing(plan: PlanDto?): Boolean {
        return hasOngoingPlan() && ongoingPlan()?.uuid.equals(plan?.uuid)
    }

    override fun hasOngoingPlan(): Boolean {
        return ongoingPlan() != null && ongoingPlanState() != null
    }

    override fun clearOngoingPlan() {
        val sharedPref = preferences
        val editor = sharedPref.edit()
        editor.remove(PreferenceKeys.ONGOING_PLAN.name)
        editor.remove(PreferenceKeys.ONGOING_PLAN_STATE.name)
        editor.apply()
    }

    override fun ongoingPlan(): PlanDto? {
        val json = getPreference(PreferenceKeys.ONGOING_PLAN.name, "")
        if (!json.isNullOrEmpty()) {
            val gson = Gson()
            return gson.fromJson(json, PlanDto::class.java)
        }
        return null
    }

    override fun ongoingPlanState(): PlanStateDto? {
        val json = getPreference(PreferenceKeys.ONGOING_PLAN_STATE.name, "")
        if (!json.isNullOrEmpty()) {
            val gson = Gson()
            return gson.fromJson(json, PlanStateDto::class.java)
        }
        return null
    }

    override fun setOngoingPlan(plan: PlanDto?) {
        val gson = Gson()
        val json = gson.toJson(plan)
        savePreference(json, PreferenceKeys.ONGOING_PLAN.name)
        setOngoingState(PlanStateDto())
    }

    override fun setOngoingState(state: PlanStateDto) {
        val gson = Gson()
        val json = gson.toJson(state)
        savePreference(json, PreferenceKeys.ONGOING_PLAN_STATE.name)
    }
}