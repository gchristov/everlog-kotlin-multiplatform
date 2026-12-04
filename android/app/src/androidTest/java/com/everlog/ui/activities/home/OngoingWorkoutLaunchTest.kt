package com.everlog.ui.activities.home

import com.everlog.application.EverlogApplication
import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.home.screen.HomeActivity
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.domain.getCompletedSetsCount
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.log.WorkoutLogActivity
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.everlog.testutil.E2EAccount
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Opening the app from the launcher while a workout is ongoing, as after swiping it away mid-workout: the real launch
 * through splash and home, signed in with the E2E test account. Run it on an emulator, not on a phone mid-workout, as
 * it replaces the app's ongoing workout.
 */
@RunWith(AndroidJUnit4::class)
class OngoingWorkoutLaunchTest {

    private val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(Timeout.builder().withTimeout(3, TimeUnit.MINUTES).withLookingForStuckThread(true).build())
        .around(GrantPermissionRule.grant(*permissions()))
        .around(compose)

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val monitors = mutableListOf<Instrumentation.ActivityMonitor>()
    private val home = watch(HomeActivity::class.java)

    @Before
    fun setUp() {
        E2EAccount.signIn()
        EverlogApplication.graph.workoutManager.clearOngoingWorkout()
    }

    @After
    fun tearDown() {
        EverlogApplication.graph.workoutManager.clearOngoingWorkout()
        instrumentation.runOnMainSync { resumedActivities().forEach(Activity::finish) }
        monitors.forEach(instrumentation::removeMonitor)
    }

    @Test
    fun theOngoingWorkoutOpensWithItsSetsAndNotification() {
        val workout = workout()
        EverlogApplication.graph.workoutManager.setOngoingWorkout(workout)
        val workoutScreen = watch(WorkoutLogActivity::class.java)

        launchFromLauncher()

        val opened = awaitOpened(workoutScreen)
        // It opens on the saved workout, which it keeps saving as it goes
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()?.uuid).isEqualTo(workout.uuid)
        assertThat(home.hits).isEqualTo(1)
        compose.onNodeWithText("Bench press").assertExists()
        compose.waitUntil(TIMEOUT) { workoutNotificationShows() }
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()?.toWorkout()?.getCompletedSetsCount()).isEqualTo(1)

        // Discarding goes back to home, which doesn't open the workout again
        Espresso.pressBack()
        compose.onNode(hasText("Discard") and hasAnyAncestor(isDialog())).performClick()
        compose.waitUntil(TIMEOUT) { opened.isDestroyed }
        compose.waitUntil(TIMEOUT) { homeShows() }
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()).isNull()
        assertThat(workoutScreen.hits).isEqualTo(1)
        compose.waitUntil(TIMEOUT) { !workoutNotificationShows() }
    }

    @Test
    fun aWorkoutAnOlderVersionStartedOnTheOldScreenOpensOnTheWorkoutScreen() {
        val workout = workout()
        // As versions up to 2.21 saved it, marked for the old workout screen
        val saved = Gson().toJson(workout).replaceFirst("{", "{\"workoutScreenV2\":false,")
        context.getSharedPreferences("EverlogPreferences", Context.MODE_PRIVATE).edit().putString("ONGOING_WORKOUT", saved).commit()
        val workoutScreen = watch(WorkoutLogActivity::class.java)

        launchFromLauncher()

        val opened = awaitOpened(workoutScreen)
        // It opens on the saved workout, which it keeps saving as it goes
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()?.uuid).isEqualTo(workout.uuid)
        compose.onNodeWithText("Bench press").assertExists()
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()?.toWorkout()?.getCompletedSetsCount()).isEqualTo(1)
    }

    @Test
    fun withoutAnOngoingWorkoutTheAppOpensOnHome() {
        val workoutScreen = watch(WorkoutLogActivity::class.java)

        launchFromLauncher()

        compose.waitUntil(LAUNCH_TIMEOUT) { homeShows() }
        assertThat(workoutScreen.hits).isEqualTo(0)
    }

    @Test
    fun homeShownAgainWithTheWorkoutOngoingPromptsInsteadOfLooping() {
        // The workout screen opened from home closing without ending the workout, e.g. if it ever couldn't load
        EverlogApplication.graph.workoutManager.setOngoingWorkout(workout())
        val workoutScreen = watch(WorkoutLogActivity::class.java)
        launchFromLauncher()
        val opened = awaitOpened(workoutScreen)

        instrumentation.runOnMainSync { opened.finish() }

        compose.waitUntil(TIMEOUT) { homeShows() }
        compose.waitUntil(TIMEOUT) { compose.onAllNodes(hasText("Resume Workout") and hasAnyAncestor(isDialog())).fetchSemanticsNodes().isNotEmpty() }
        assertThat(workoutScreen.hits).isEqualTo(1)
        assertThat(EverlogApplication.graph.workoutManager.ongoingWorkout()).isNotNull()
    }

    // As the launcher does, in a task of its own
    private fun launchFromLauncher() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }

    private fun watch(activity: Class<out Activity>) =
        instrumentation.addMonitor(activity.name, null, false).also { monitors += it }

    private fun awaitOpened(monitor: Instrumentation.ActivityMonitor): Activity {
        compose.waitUntil(LAUNCH_TIMEOUT) { monitor.lastActivity?.let(::isResumed) == true }
        return monitor.lastActivity
    }

    private fun homeShows() = home.lastActivity?.let(::isResumed) == true

    private fun isResumed(activity: Activity): Boolean {
        var resumed = false
        instrumentation.runOnMainSync { resumed = activity in resumedActivities() }
        return resumed
    }

    private fun resumedActivities(): Collection<Activity> =
        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)

    private fun workoutNotificationShows(): Boolean =
        context.getSystemService(NotificationManager::class.java).activeNotifications.any { it.packageName == context.packageName }

    private fun workout() = WorkoutDto(
        uuid = "e2e-workout-${System.currentTimeMillis()}",
        createdDate = System.currentTimeMillis(),
        routine = RoutineDto(name = "E2E", exerciseGroups = mutableListOf(
            ExerciseGroupDto(
                uuid = "group-e2e-bench",
                type = SetType.SINGLE.name,
                exercises = mutableListOf(RoutineExerciseDto("e2e-bench", ExerciseDto(uuid = "e2e-bench", name = "Bench press"), mutableListOf(
                    SetDto(requiredReps = 8, reps = 8, completedDate = System.currentTimeMillis()),
                    SetDto(requiredReps = 8),
                ))),
            ),
        )),
    )

    private companion object {
        const val TIMEOUT = 10_000L

        // Splash waits for the signed-in user before opening home
        const val LAUNCH_TIMEOUT = 30_000L

        fun permissions(): Array<String> = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) add(Manifest.permission.ACTIVITY_RECOGNITION)
        }.toTypedArray()
    }
}
