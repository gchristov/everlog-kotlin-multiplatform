package com.everlog.android.home.screen

import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.workout.data.notification.OngoingWorkoutNotification
import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.reminder.data.AppLaunches
import com.everlog.android.exercise.data.ExerciseImageStorage
import com.everlog.android.common.analytics.Analytics
import androidx.lifecycle.SavedStateHandle
import com.everlog.android.common.mvvm.CommonViewModel
import com.everlog.android.home.HomeScreenNames
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.workout.data.domain.getCompletedSetsCount
import kotlinx.coroutines.CoroutineDispatcher

/**
 * Home: which tab shows (kept through process death), the floating button each tab has and the sheets it opens,
 * the workout left going when Home comes back, and an app update waiting for a restart.
 */
class HomeViewModel(
    dispatcher: CoroutineDispatcher,
    private val savedState: SavedStateHandle,
    private val ongoingWorkouts: OngoingWorkoutRepository,
    private val workoutNotification: OngoingWorkoutNotification,
    private val exerciseImages: ExerciseImageStorage,
    private val planProgress: PlanProgress,
    private val launches: AppLaunches,
    private val analytics: Analytics,
) : CommonViewModel<HomeState>(
    dispatcher,
    HomeState(tab = savedState.get<String>(TabKey)?.let(HomeTab::valueOf) ?: HomeTab.Week, planOngoing = planProgress.hasOngoingPlan()),
) {

    private val reopen = OngoingWorkoutReopen()

    init {
        launches.launch()
        // Home opens after every launch and sign-in, so this picks up what a closed app left
        exerciseImages.resumePendingUploads()
    }

    fun onTabSelected(tab: HomeTab) {
        savedState[TabKey] = tab.name
        setState { copy(tab = tab) }
    }

    // Back goes to the Week tab first; false when it's already there and Home can close
    fun onBack(): Boolean {
        if (state.value.tab == HomeTab.Week) return false
        onTabSelected(HomeTab.Week)
        return true
    }

    fun onWeekEmpty(empty: Boolean) {
        setState { copy(weekEmpty = empty) }
    }

    // A plan started from another screen: Home shows it on the Week tab
    fun onPlanStarted() {
        onTabSelected(HomeTab.Week)
        setState { copy(planOngoing = true) }
    }

    fun onResumed(): HomeResume {
        analytics.screenViewed(HomeScreenNames.HOME)
        setState { copy(planOngoing = planProgress.hasOngoingPlan()) }
        val workout = ongoingWorkout()
        return when (reopen.onHomeShown(workout != null)) {
            OngoingWorkoutAction.Reopen -> {
                // The workout left going, opened again as Home came back
                analytics.log(
                    "workout_resumed",
                    "source" to "launch",
                    "sets_completed" to workout!!.getCompletedSetsCount(),
                )
                HomeResume.Reopen
            }
            OngoingWorkoutAction.Prompt -> {
                // Still open from before the app went to the back
                if (state.value.prompt == null) {
                    analytics.log(
                        "workout_discard_prompt_shown",
                        "source" to PROMPT_SOURCE,
                        "sets_completed" to workout!!.getCompletedSetsCount(),
                    )
                    setState { copy(prompt = HomePrompt.OngoingWorkout(workout)) }
                }
                HomeResume.Nothing
            }
            // Not with a workout going, as the restart would end it
            OngoingWorkoutAction.None -> HomeResume.CheckForUpdate
        }
    }

    // Whether there's a workout to open again
    fun onActivityTabShown() = analytics.screenViewed(HomeScreenNames.ACTIVITY)

    fun onResumeWorkout(): Boolean {
        if (state.value.prompt !is HomePrompt.OngoingWorkout) return false
        analytics.log("workout_discard_prompt_cancelled", "source" to PROMPT_SOURCE)
        setState { copy(prompt = null) }
        return true
    }

    fun onDiscardWorkout() {
        ongoingWorkouts.clearOngoing()
        workoutNotification.stop()
        analytics.log("workout_stopped")
        setState { copy(prompt = null) }
    }

    // Closed with back: the workout stays for next time
    fun onPromptDismissed() {
        if (state.value.prompt == null) return
        analytics.log("workout_discard_prompt_cancelled", "source" to PROMPT_SOURCE)
        setState { copy(prompt = null) }
    }

    fun onButtonTapped() {
        when (state.value.button) {
            HomeButton.StartWorkout -> {
                analytics.log("home_add_fab_tapped")
                setState { copy(sheet = HomeSheet.Start) }
            }
            HomeButton.New -> setState { copy(sheet = HomeSheet.New) }
            null -> Unit
        }
    }

    // The empty week's own button opens the same menu
    fun onStartFromEmptyWeek() {
        analytics.log("home_add_week_empty_state_tapped")
        setState { copy(sheet = HomeSheet.Start) }
    }

    fun onSheetClosed() {
        setState { copy(sheet = null) }
    }

    fun onUpdateReady() {
        // Not with a workout going, as the restart would end it
        if (ongoingWorkout() != null) return
        setState { copy(updateReady = true) }
    }

    fun onUpdateShown() {
        setState { copy(updateReady = false) }
    }

    // Every workout gets a uuid as it starts; a saved copy without one can't be resumed
    private fun ongoingWorkout(): Workout? = ongoingWorkouts.ongoing()?.takeIf { it.uuid != null }?.toWorkout()

    private companion object {
        const val TabKey = "tab"

        // Where the prompt to discard the workout left going showed, as the workout screen's is "workout"
        const val PROMPT_SOURCE = "home"
    }
}
