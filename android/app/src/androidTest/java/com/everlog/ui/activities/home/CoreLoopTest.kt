package com.everlog.ui.activities.home

import android.Manifest
import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.history.ui.R as HistoryR
import com.everlog.android.history.ui.page.HistoryPageTags
import com.everlog.android.home.screen.HomeActivity
import com.everlog.android.home.screen.HomeTab
import com.everlog.android.home.screen.HomeTags
import com.everlog.android.home.weektab.WeekTabTags
import com.everlog.android.home.workoutstab.WorkoutsTabTags
import com.everlog.android.template.data.RealRoutineRepository
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.toRoutine
import com.everlog.android.workout.log.WorkoutLogTags
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.everlog.android.workoutbuilder.ui.exercisetable.ExerciseTableTags
import com.everlog.application.EverlogApplication
import com.everlog.testutil.E2EAccount
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.Timeout
import org.junit.runner.RunWith
import org.threeten.bp.LocalDate
import java.util.concurrent.TimeUnit

/**
 * The app's core loop end to end, through the real Compose Home and every screen on the way, signed in with the E2E
 * account: a template started from the Workouts tab, an exercise added from the real exercise picker, a set logged,
 * the workout finished and saved to Firestore, then counted on the Week tab and listed in the history. Each screen's
 * own behaviour is covered by its feature tests. The template and the workout are deleted afterwards.
 */
@RunWith(AndroidJUnit4::class)
class CoreLoopTest {

    private val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(Timeout.builder().withTimeout(5, TimeUnit.MINUTES).withLookingForStuckThread(true).build())
        .around(GrantPermissionRule.grant(*permissions()))
        .around(compose)

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val templateId = "e2e-core-loop-${System.currentTimeMillis()}"
    private val template = RoutineDto(
        uuid = templateId,
        name = "E2E core loop",
        createdDate = System.currentTimeMillis(),
        exerciseGroups = mutableListOf(
            ExerciseGroupDto(
                uuid = "group-e2e-bench",
                type = SetType.SINGLE.name,
                exercises = mutableListOf(
                    RoutineExerciseDto("e2e-bench", ExerciseDto(uuid = "e2e-bench", name = "Bench press"), MutableList(2) { SetDto(requiredReps = 8) }),
                ),
            ),
        ),
    )

    @Before
    fun setUp() {
        E2EAccount.signIn()
        EverlogApplication.graph.workoutManager.clearOngoingWorkout()
        runBlocking {
            RealRoutineRepository(Dispatchers.IO, EverlogApplication.graph.dataSync, EverlogApplication.graph.userSession, EverlogApplication.graph.testLab) { EverlogApplication.graph.templateStores.routineStore() }
                .saveRoutines(listOf(template.toRoutine()))
        }
    }

    @After
    fun tearDown() {
        EverlogApplication.graph.workoutManager.clearOngoingWorkout()
        E2EAccount.deleteTemplate(templateId)
        E2EAccount.deleteWorkoutsFrom(templateId)
    }

    @Test
    fun aTemplateStartedFromHomeIsLoggedAndShowsInTheWeekAndHistory() {
        ActivityScenario.launch(HomeActivity::class.java)
        compose.waitUntil(LoadMillis) { exists(hasTestTag(WeekTabTags.Workouts)) || exists(hasTestTag(WeekTabTags.Empty)) }
        val workoutsBefore = workoutsThisWeek()

        // The template, opened on the Workouts tab, starts the workout
        compose.onNodeWithTag(HomeTags.tab(HomeTab.Workouts)).performClick()
        compose.waitUntil(LoadMillis) { exists(hasTestTag(WorkoutsTabTags.template(templateId))) }
        compose.onNodeWithTag(WorkoutsTabTags.template(templateId)).performScrollTo().performClick()
        compose.onNodeWithTag(WorkoutsTabTags.templateStart(templateId)).performScrollTo().performClick()
        compose.waitUntil(WaitMillis) { exists(hasTestTag(ExerciseTableTags.Table)) }

        // An exercise from the library, through the picker
        compose.onNode(hasText("Add exercise") and hasAnyAncestor(hasTestTag(WorkoutLogTags.Keypad))).performClick()
        compose.waitUntil(LoadMillis) { exists(hasSetTextAction() and isEnabled()) }
        compose.onNode(hasSetTextAction()).run {
            performTextInput("barbell bench press")
            performImeAction()
        }
        compose.waitUntil(WaitMillis) { exists(hasText(PickedExercise)) }
        compose.onNodeWithText(PickedExercise).performClick()
        compose.onNodeWithText("Add 1 exercise").performClick()
        compose.waitUntil(WaitMillis) { exists(hasTestTag(ExerciseTableTags.Table)) }
        compose.onNodeWithTag(ExerciseTableTags.Table).performScrollToNode(hasText(PickedExercise))

        // A set logged, then finished, which asks first as the other sets aren't ticked
        compose.onNodeWithTag(ExerciseTableTags.Table).performScrollToNode(hasTestTag(ExerciseTableTags.tick(ExerciseTableTags.set(0, 0, 0))))
        compose.onNodeWithTag(ExerciseTableTags.tick(ExerciseTableTags.set(0, 0, 0))).performClick()
        compose.waitUntil(WaitMillis) { EverlogApplication.graph.workoutManager.ongoingWorkout() != null }
        compose.onNode(hasText("Finish") and !hasAnyAncestor(isDialog())).performClick()
        compose.waitUntil(WaitMillis) { exists(hasText("Finish") and hasAnyAncestor(isDialog())) }
        compose.onNode(hasText("Finish") and hasAnyAncestor(isDialog())).performClick()
        compose.waitUntil(WaitMillis) { EverlogApplication.graph.workoutManager.ongoingWorkout() == null }

        // Its details, then back on Home
        Espresso.pressBack()
        compose.waitUntil(LoadMillis) { exists(hasTestTag(HomeTags.tab(HomeTab.Week))) }
        compose.onNodeWithTag(HomeTags.tab(HomeTab.Week)).performClick()
        compose.waitUntil(LoadMillis) { workoutsThisWeek() == workoutsBefore + 1 }

        // Today in the history's list
        compose.onNodeWithTag(HomeTags.tab(HomeTab.Activity)).performClick()
        compose.onNodeWithText(context.getString(DesignR.string.history_title)).performClick()
        compose.waitUntil(LoadMillis) { exists(hasTestTag(HistoryPageTags.List)) || exists(hasTestTag(HistoryPageTags.Calendar)) }
        if (exists(hasTestTag(HistoryPageTags.Calendar))) {
            compose.onNodeWithText(context.getString(HistoryR.string.view_type_calendar)).performClick()
            compose.onNodeWithText(context.getString(HistoryR.string.view_type_list)).performClick()
        }
        compose.waitUntil(LoadMillis) {
            exists(hasText(template.name!!) and hasAnyAncestor(hasTestTag(HistoryPageTags.day(LocalDate.now()))))
        }
    }

    // The Week tab's count of workouts done, which shows -- for none
    private fun workoutsThisWeek(): Int {
        if (!exists(hasTestTag(WeekTabTags.Workouts))) return 0
        val texts = compose.onNodeWithTag(WeekTabTags.Workouts).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty()
        return texts.firstNotNullOfOrNull { it.text.toIntOrNull() } ?: 0
    }

    // While one screen hands over to another there's briefly no Compose screen to look in, which counts as not there yet
    private fun exists(matcher: SemanticsMatcher) = try {
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    } catch (e: IllegalStateException) {
        if (e.message?.startsWith("No compose hierarchies found") != true) throw e
        false
    }

    private companion object {
        // In the dev library, which the debug build reads
        const val PickedExercise = "Barbell Bench Press"
        // A first read on a new emulator syncs the account's last few months first
        const val LoadMillis = 60_000L
        const val WaitMillis = 10_000L

        fun permissions(): Array<String> = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) add(Manifest.permission.ACTIVITY_RECOGNITION)
        }.toTypedArray()
    }
}
