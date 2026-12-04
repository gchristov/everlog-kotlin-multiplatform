package com.everlog.ui.activities.templateeditor

import com.everlog.android.common.firebase.FirestorePaths
import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.RealRoutineRepository
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.toRoutine
import com.everlog.android.template.details.RoutineDetailsActivity
import com.everlog.android.template.editor.TemplateEditorActivity
import com.everlog.android.template.editor.TemplateEditorTags
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.everlog.application.EverlogApplication
import com.everlog.constants.AppConstants
import com.everlog.testutil.E2EAccount
import com.google.android.gms.tasks.Tasks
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
import java.util.concurrent.TimeUnit

/**
 * The template editor end to end, through the real activity: a saved template read through DataSync, an edit kept
 * when Android rebuilds the screen, and saved back to Firestore. TemplateEditorFeatureTest covers the screen itself.
 * It signs in with the E2E test account and deletes the template afterwards. Routine details' launch is intercepted.
 */
@RunWith(AndroidJUnit4::class)
class TemplateEditorActivityTest {

    private val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(Timeout.builder().withTimeout(3, TimeUnit.MINUTES).withLookingForStuckThread(true).build())
        .around(compose)

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val routine = RoutineDto(
        uuid = "e2e-template-${System.currentTimeMillis()}",
        name = "E2E push",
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
    private var details: Instrumentation.ActivityMonitor? = null

    @Before
    fun setUp() {
        E2EAccount.signIn()
        runBlocking {
            RealRoutineRepository(Dispatchers.IO, EverlogApplication.graph.dataSync, EverlogApplication.graph.userSession, EverlogApplication.graph.testLab) { EverlogApplication.graph.templateStores.routineStore() }
                .saveRoutines(listOf(routine.toRoutine()))
        }
        details = instrumentation.addMonitor(RoutineDetailsActivity::class.java.name, null, true)
    }

    @After
    fun tearDown() {
        details?.let(instrumentation::removeMonitor)
        E2EAccount.deleteTemplate(routine.uuid!!)
    }

    @Test
    fun editingASavedTemplate() {
        val screen = ActivityScenario.launchActivityForResult<TemplateEditorActivity>(
            TemplateEditorActivity.launchIntent(context, routine.uuid, showDetailsOnSuccess = true),
        )
        compose.waitUntil(TIMEOUT) { shows("E2E push") }

        // A set added stays when Android rebuilds the screen, e.g. turning the phone
        compose.onNodeWithText("Add set").performClick()
        screen.recreate()
        compose.waitUntil(TIMEOUT) { shows("E2E push") }
        compose.onNodeWithTag(TemplateEditorTags.set(0, 2, 0)).assertExists()

        // Saved over it and handed back, without opening its details
        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        compose.waitUntil(TIMEOUT) { screen.state == Lifecycle.State.DESTROYED }

        assertThat(screen.result.resultCode).isEqualTo(Activity.RESULT_OK)
        @Suppress("DEPRECATION")
        val returned = screen.result.resultData.getSerializableExtra(AppConstants.EXTRA_ROUTINE) as RoutineDto
        assertThat(returned.uuid).isEqualTo(routine.uuid)
        assertThat(details?.hits).isEqualTo(0)
        assertThat(stored().exerciseGroups.single().exercises.single().sets).hasSize(3)
    }

    private fun shows(text: String) = compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    // As saved, from the cache, which a save updates straight away
    private fun stored(): RoutineDto =
        Tasks.await(FirestorePaths.routines(EverlogApplication.graph.userSession.user()!!.id!!).document(routine.uuid!!).get(), 10, TimeUnit.SECONDS).toObject(RoutineDto::class.java)!!

    private companion object {
        const val TIMEOUT = 15_000L
    }
}
