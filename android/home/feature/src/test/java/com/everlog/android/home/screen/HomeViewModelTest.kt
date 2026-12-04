package com.everlog.android.home.screen

import com.everlog.android.workout.testfixtures.FakeOngoingWorkoutNotification
import com.everlog.android.workout.testfixtures.FakeOngoingWorkoutRepository
import org.junit.Before
import org.junit.After
import com.everlog.android.common.test.uninstall
import com.everlog.android.common.test.install
import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.reminder.data.AppLaunches
import com.everlog.android.exercise.testfixtures.FakeExerciseImageStorage
import com.everlog.android.common.test.FakeAnalytics
import androidx.lifecycle.SavedStateHandle
import com.everlog.android.common.test.FakeCoroutineDispatcher
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.testfixtures.FakePlanProgress
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HomeViewModelTest {

    private val ongoingWorkouts = FakeOngoingWorkoutRepository()
    private val workoutNotification = FakeOngoingWorkoutNotification()
    private val planProgress = FakePlanProgress()
    private val analytics = FakeAnalytics()
    private var savedState = SavedStateHandle()

    private val exerciseImages = FakeExerciseImageStorage()

    private lateinit var launches: AppLaunches

    @Before
    fun setUp() {
        InMemorySharedPreferences.install()
        launches = AppLaunches()
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
    }

    private fun viewModel() = HomeViewModel(FakeCoroutineDispatcher, savedState, ongoingWorkouts, workoutNotification, exerciseImages, planProgress, launches, analytics)

    private val bench = ExerciseDto(uuid = "bench")
    private fun doneSet() = SetDto(reps = 8, weight = 60f, completedDate = 1_000L)
    private val twoSetsDone = workout(1_000L, bench to listOf(doneSet(), doneSet(), SetDto())).apply { uuid = "ongoing" }

    // Tabs

    @Test
    fun `resuming logs Home's view, and showing the Activity tab logs that tab's`() {
        val viewModel = viewModel()

        viewModel.onResumed()
        viewModel.onActivityTabShown()

        assertThat(analytics.screens).containsExactly("screen_home", "screen_activity").inOrder()
    }

    @Test
    fun `opens on the Week tab, and starts the app's jobs once`() {
        val viewModel = viewModel()

        assertThat(viewModel.state.value.tab).isEqualTo(HomeTab.Week)
        assertThat(launches.launchCount()).isEqualTo(1)
        assertThat(exerciseImages.resumed).isEqualTo(1)
    }

    @Test
    fun `the tab survives the process being killed`() {
        viewModel().onTabSelected(HomeTab.Activity)

        assertThat(viewModel().state.value.tab).isEqualTo(HomeTab.Activity)
    }

    @Test
    fun `back goes to the Week tab first, then lets Home close`() {
        val viewModel = viewModel()
        viewModel.onTabSelected(HomeTab.Settings)

        assertThat(viewModel.onBack()).isTrue()
        assertThat(viewModel.state.value.tab).isEqualTo(HomeTab.Week)
        assertThat(viewModel.onBack()).isFalse()
    }

    @Test
    fun `a plan started elsewhere shows on the Week tab`() {
        val viewModel = viewModel()
        viewModel.onTabSelected(HomeTab.Workouts)

        viewModel.onPlanStarted()

        assertThat(viewModel.state.value.tab).isEqualTo(HomeTab.Week)
        assertThat(viewModel.state.value.planOngoing).isTrue()
    }

    // The floating button

    @Test
    fun `each tab's button`() {
        val viewModel = viewModel()
        viewModel.onWeekEmpty(false)

        val buttons = HomeTab.entries.associateWith { tab -> viewModel.onTabSelected(tab).let { viewModel.state.value.button } }

        assertThat(buttons).containsExactly(
            HomeTab.Week, HomeButton.StartWorkout,
            HomeTab.Workouts, HomeButton.New,
            HomeTab.Activity, HomeButton.StartWorkout,
            HomeTab.Settings, HomeButton.StartWorkout,
        )
    }

    @Test
    fun `the Week tab has no button while the week is empty or a plan is going, which have their own`() {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.button).isNull()

        viewModel.onWeekEmpty(false)
        assertThat(viewModel.state.value.button).isEqualTo(HomeButton.StartWorkout)

        planProgress.plan = PlanDto.newPlan("user")
        viewModel.onResumed()
        assertThat(viewModel.state.value.button).isNull()
    }

    @Test
    fun `Start workout opens the start menu, New the new menu`() {
        val viewModel = viewModel()
        viewModel.onTabSelected(HomeTab.Activity)

        viewModel.onButtonTapped()
        assertThat(viewModel.state.value.sheet).isEqualTo(HomeSheet.Start)
        assertThat(analytics.names()).containsExactly("home_add_fab_tapped")

        viewModel.onSheetClosed()
        viewModel.onTabSelected(HomeTab.Workouts)
        viewModel.onButtonTapped()
        assertThat(viewModel.state.value.sheet).isEqualTo(HomeSheet.New)
    }

    @Test
    fun `the empty week's own button opens the start menu too`() {
        val viewModel = viewModel()

        viewModel.onStartFromEmptyWeek()

        assertThat(viewModel.state.value.sheet).isEqualTo(HomeSheet.Start)
        assertThat(analytics.names()).containsExactly("home_add_week_empty_state_tapped")
    }

    // A workout left going

    @Test
    fun `a workout left going opens again the first time Home comes back`() {
        ongoingWorkouts.ongoing = twoSetsDone
        val viewModel = viewModel()

        assertThat(viewModel.onResumed()).isEqualTo(HomeResume.Reopen)
        assertThat(analytics.logged()).containsExactly("workout_resumed source=launch sets_completed=2")
    }

    @Test
    fun `a saved workout without a uuid can't be resumed, so Home leaves it`() {
        ongoingWorkouts.ongoing = workout(1_000L, bench to listOf(doneSet()))
        val viewModel = viewModel()

        assertThat(viewModel.onResumed()).isNotEqualTo(HomeResume.Reopen)
        viewModel.onResumed()

        assertThat(viewModel.state.value.prompt).isNull()
    }

    @Test
    fun `after that, Home asks to resume or discard it, once`() {
        ongoingWorkouts.ongoing = twoSetsDone
        val viewModel = viewModel()
        viewModel.onResumed()

        assertThat(viewModel.onResumed()).isEqualTo(HomeResume.Nothing)
        viewModel.onResumed()

        assertThat(viewModel.state.value.prompt).isEqualTo(HomePrompt.OngoingWorkout(twoSetsDone.toWorkout()))
        assertThat(analytics.logged().filter { it.startsWith("workout_discard_prompt_shown") })
            .containsExactly("workout_discard_prompt_shown source=home sets_completed=2")
    }

    @Test
    fun `resuming opens the workout again`() {
        ongoingWorkouts.ongoing = twoSetsDone
        val viewModel = viewModel()
        viewModel.onResumed()
        viewModel.onResumed()

        assertThat(viewModel.onResumeWorkout()).isTrue()
        assertThat(viewModel.state.value.prompt).isNull()
        assertThat(analytics.logged()).contains("workout_discard_prompt_cancelled source=home")
    }

    @Test
    fun `discarding ends the workout`() {
        ongoingWorkouts.ongoing = twoSetsDone
        val viewModel = viewModel()
        viewModel.onResumed()
        viewModel.onResumed()

        viewModel.onDiscardWorkout()

        assertThat(ongoingWorkouts.ongoing).isNull()
        assertThat(workoutNotification.stops).isEqualTo(1)
        assertThat(analytics.names()).contains("workout_stopped")
        assertThat(viewModel.state.value.prompt).isNull()
    }

    @Test
    fun `closing the prompt keeps the workout for next time`() {
        ongoingWorkouts.ongoing = twoSetsDone
        val viewModel = viewModel()
        viewModel.onResumed()
        viewModel.onResumed()

        viewModel.onPromptDismissed()

        assertThat(ongoingWorkouts.ongoing).isNotNull()
        assertThat(workoutNotification.stops).isEqualTo(0)
        assertThat(analytics.logged()).contains("workout_discard_prompt_cancelled source=home")
    }

    // App updates and the app's jobs

    @Test
    fun `with no workout going, an update can be offered`() {
        val viewModel = viewModel()

        assertThat(viewModel.onResumed()).isEqualTo(HomeResume.CheckForUpdate)

        viewModel.onUpdateReady()
        assertThat(viewModel.state.value.updateReady).isTrue()
        viewModel.onUpdateShown()
        assertThat(viewModel.state.value.updateReady).isFalse()
    }

    @Test
    fun `no restart is offered with a workout going, as it would end it`() {
        val viewModel = viewModel()
        ongoingWorkouts.ongoing = twoSetsDone

        viewModel.onUpdateReady()

        assertThat(viewModel.state.value.updateReady).isFalse()
    }
}
