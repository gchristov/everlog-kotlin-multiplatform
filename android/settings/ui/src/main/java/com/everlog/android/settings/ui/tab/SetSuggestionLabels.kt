package com.everlog.android.settings.ui.tab

import android.content.Context
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.settings.ui.SetSuggestionText
import kotlin.math.roundToInt

// How the Set suggestions screen names each goal, or null for one it no longer offers (endurance, strength)
internal fun setSuggestionText(context: Context, goal: MuscleGoal): SetSuggestionText? = when (goal) {
    MuscleGoal.NONE -> SetSuggestionText(context.getString(DesignR.string.set_suggestions_off), context.getString(DesignR.string.set_suggestions_off_subtitle))
    MuscleGoal.HISTORY -> SetSuggestionText(context.getString(DesignR.string.set_suggestions_last_time), context.getString(DesignR.string.set_suggestions_last_time_subtitle))
    MuscleGoal.GROWTH -> goalText(context, DesignR.string.set_suggestions_build_muscle, goal)
    MuscleGoal.POWER -> goalText(context, DesignR.string.set_suggestions_get_stronger, goal)
    MuscleGoal.EXPLOSIVENESS -> goalText(context, DesignR.string.set_suggestions_speed_power, goal)
    else -> null
}

private fun goalText(context: Context, title: Int, goal: MuscleGoal) = SetSuggestionText(
    context.getString(title),
    context.getString(DesignR.string.set_suggestions_goal_subtitle, (goal.percent1RM() * 100).roundToInt()),
)
