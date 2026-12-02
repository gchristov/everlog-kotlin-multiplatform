package com.everlog.android.workout.setsuggestions

import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.mvvm.CommonViewModel
import com.everlog.android.workout.WorkoutScreenNames
import kotlinx.coroutines.CoroutineDispatcher

class SetSuggestionsViewModel(
    dispatcher: CoroutineDispatcher,
    private val settings: SetSuggestionsSettings,
    private val analytics: Analytics,
) : CommonViewModel<SetSuggestionsState>(
    dispatcher = dispatcher,
    initialState = SetSuggestionsState(selected = SetSuggestion.of(settings.muscleGoal()), unit = settings.weightUnit()),
) {
    fun onResume() = analytics.screenViewed(WorkoutScreenNames.SET_SUGGESTIONS)

    fun onPick(option: SetSuggestion) {
        if (option == state.value.selected) return
        settings.setMuscleGoal(option.goal)
        // A settings event, as the option is stored as the muscle goal setting
        analytics.log("settings_muscle_goal_modified", "value" to option.goal.name)
        setState { copy(selected = option) }
    }

    fun onShowHow() {
        setState { copy(showingHow = true) }
        analytics.log("set_suggestions_how_opened")
    }

    fun onHideHow() = setState { copy(showingHow = false) }
}
