package com.everlog.android.template.editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso
import arrow.core.Either
import com.everlog.android.common.compose.theme.Theme
import com.everlog.android.common.composetest.FeatureTest
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.kotlin.Load
import com.everlog.android.common.kotlin.map
import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.exercise.data.navigation.ExerciseTab
import com.everlog.android.template.data.Routine
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.session.LoadTemplateUseCase
import com.everlog.android.template.data.session.SaveTemplateUseCase
import com.everlog.android.template.data.session.TemplateNotFoundException
import com.everlog.android.template.data.toDto
import com.everlog.android.template.data.toRoutine
import com.everlog.android.template.editor.TemplateEditorAnalytics
import com.everlog.android.template.editor.TemplateEditorExit
import com.everlog.android.template.editor.TemplateEditorScreen
import com.everlog.android.template.editor.TemplateEditorTags
import com.everlog.android.template.editor.TemplateEditorViewModel
import com.everlog.android.template.editor.opened
import com.everlog.android.template.editor.timeForAllSets
import com.everlog.android.workoutbuilder.data.ValueField
import com.everlog.android.workoutbuilder.data.WorkoutBuilderDefaults
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Test

/**
 * The template editor driven as a user would, through its exercises, keypad and dialogs, with the real view-model. A
 * few high level journeys rather than a test per detail (the view-model's unit tests cover those):
 * building a template, editing one with a superset, reorganising it, deleting an exercise, the ways of leaving,
 * and loading or saving that fails.
 * Loading and saving are fakes here; TemplateEditorActivityTest goes through the real activity and Firestore.
 */
class TemplateEditorFeatureTest : FeatureTest() {

    private val load = FakeLoadTemplate()
    private val save = FakeSaveTemplate()
    private val ownUpdates = MutableSharedFlow<List<LibraryExercise>>(extraBufferCapacity = 1)
    private var exit: TemplateEditorExit? = null
    // The exercise whose details were opened, and on which tab
    private var opened: Pair<String?, ExerciseTab>? = null

    @Test
    fun buildingANewTemplate() {
        val viewModel = viewModel(uuid = null)
        var picks = listOf(picked("Squat"))
        show(viewModel, onAddExercise = { viewModel.onExercisesPicked(picks) })

        // Empty: the default name and rest under Details, a faded example under Exercises, and Add exercise as the
        // keypad's only action
        compose.onNodeWithText("New template").assertExists()
        compose.onNodeWithText("Details").assertExists()
        compose.onNodeWithText("Exercises").assertExists()
        compose.onNodeWithText("My template").assertExists()
        compose.onNodeWithText("1:00").assertExists()
        compose.onNodeWithText("Add the exercises you want in this template").assertExists()
        compose.onNodeWithText("EXAMPLE · NOT YOUR DATA").assertExists()
        compose.onNode(hasContentDescription("Show keypad")).assertDoesNotExist()
        key("Add exercise").performClick()

        // A picked exercise starts at 3 sets of 10, and the example goes
        compose.onNodeWithText("EXAMPLE · NOT YOUR DATA").assertDoesNotExist()
        (0..2).forEach { cell(0, it).assertTextEquals("10") }
        // The only exercise has nothing to make a superset with
        compose.onNodeWithTag(TemplateEditorTags.join(0)).assertDoesNotExist()
        picks = listOf(picked("Plank"))
        key("Add exercise").performClick()

        // Squat set 2 typed over: the first key replaces, backspace takes one off, + steps up a rep
        cell(0, 1).performClick()
        compose.onNodeWithText("SET 2 OF 3 · REPS").assertExists()
        keys("12")
        cell(0, 1).assertTextEquals("12")
        backspace()
        keys("5")
        key("+").performClick()
        cell(0, 1).assertTextEquals("16")

        // Next set walks down the squat's sets and on to the plank's
        key("Next set").performClick()
        compose.onNodeWithText("SET 3 OF 3 · REPS").assertExists()
        key("Next set").performClick()
        compose.onNodeWithText("SET 1 OF 3 · REPS").assertExists()
        key("Plank").assertExists()

        // Time switches the whole plank to 0:30 sets; 1:15 typed on one is offered for every set
        key("Time").performClick()
        (0..2).forEach { cell(1, it).assertTextEquals("0:30") }
        keys("115")
        cell(1, 0).assertTextEquals("1:15")
        compose.onNodeWithText("Use 1:15 for every set").assertExists()
        compose.onNode(hasText("Apply") and hasAnyAncestor(hasTestTag(TemplateEditorTags.TimeForAllSets))).performClick()
        (0..2).forEach { cell(1, it).assertTextEquals("1:15") }
        compose.onNodeWithTag(TemplateEditorTags.TimeForAllSets).assertDoesNotExist()

        // On the last set the main key is Done, which closes the keypad; the keyboard button opens it there again
        key("Next set").performClick()
        key("Next set").performClick()
        key("Done").performClick()
        compose.onNodeWithText("SET 3 OF 3 · TIME").assertDoesNotExist()
        compose.onNode(hasContentDescription("Show keypad")).performClick()
        compose.onNodeWithText("SET 3 OF 3 · TIME").assertExists()
        key("Done").performClick()

        // A set at the end of the list, tapped with the keypad closed, ends up above the keypad as it opens
        cell(1, 2).performClick()
        assertAboveKeypad(TemplateEditorTags.value(1, 2, 0))
        key("Done").performClick()

        // Add set copies the last set
        addSet(0)
        cell(0, 3).assertTextEquals("10")

        // A blank name keeps the old one; a new one is trimmed
        rename("   ")
        compose.onNodeWithText("My template").assertExists()
        rename("  Legs ")
        compose.onNodeWithText("Legs").assertExists()

        // Rest on its minutes and seconds wheels, never below 10s: no minutes and no seconds is 10s
        inView(TemplateEditorTags.Rest).performClick()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("0 min")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("0 min").performClick()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("0:10")).fetchSemanticsNodes().isNotEmpty() }
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("20 s")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("20 s").performClick()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("0:20")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(hasText("Done") and hasAnyAncestor(isDialog())).performClick()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("Done") and hasAnyAncestor(isDialog())).fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("0:20").assertExists()

        // Saved as a new template with everything above
        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        waitUntil(TIMEOUT) { exit != null }
        val saved = save.saved.single()
        assertThat(exit).isEqualTo(TemplateEditorExit.Saved(save.routines.single(), isNew = true))
        assertThat(saved.name).isEqualTo("Legs")
        assertThat(saved.exerciseGroups.map { it.restTimeSeconds }).containsExactly(20, 20)
        assertThat(saved.targets(0)).containsExactly(10 to 0, 16 to 0, 10 to 0, 10 to 0).inOrder()
        assertThat(saved.targets(1)).containsExactly(0 to 75, 0 to 75, 0 to 75).inOrder()
    }

    @Test
    fun editingATemplateWithASuperset() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))
        compose.onNodeWithText("Edit template").assertExists()
        compose.onNodeWithText("Push").assertExists()
        compose.onNodeWithText("1:30").assertExists()

        // The superset is one card with rows 1a, 1b, round by round, under its type
        inView(TemplateEditorTags.exercise(1))
        compose.onNodeWithText("SUPER SET").assertExists()
        listOf("1a", "1b", "2a", "2b").forEach { compose.onNodeWithText(it).assertExists() }
        cell(1, 0, 1).performClick()
        compose.onNodeWithText("SET 1 OF 2 · 2 OF 2 · REPS").assertExists()
        keys("15")
        cell(1, 0, 1).assertTextEquals("15")

        // Back closes the keypad first
        Espresso.pressBack()
        compose.onNodeWithText("SET 1 OF 2 · 2 OF 2 · REPS").assertDoesNotExist()
        assertThat(exit).isNull()

        // A set's bin deletes it, and Undo brings it back
        deleteSet(0, 1)
        compose.onNodeWithText("Set deleted").assertExists()
        compose.onNodeWithTag(TemplateEditorTags.value(0, 2, 0)).assertDoesNotExist()
        compose.onNodeWithText("Undo").performClick()
        cell(0, 2).assertTextEquals("8")

        // Adding sets stops at the most an exercise can have, and says so
        val max = WorkoutBuilderDefaults.MAX_EXERCISE_SETS
        repeat(max - 2) { addSet(0) }
        cell(0, max - 1).assertTextEquals("8")
        compose.onNodeWithText("You cannot add more than $max sets per exercise").assertExists()

        // An exercise's name opens its details
        compose.onNodeWithTag(TemplateEditorTags.List).performScrollToNode(hasText("Bench press"))
        compose.onNodeWithText("Bench press").performClick()
        assertThat(opened).isEqualTo("Bench press" to ExerciseTab.Info)

        // One of the user's own exercises renamed elsewhere shows its new name straight away
        ownUpdates.tryEmit(listOf(LibraryExercise(uuid = "bench", name = "Paused bench press", own = true)))
        inView(TemplateEditorTags.exercise(0))
        compose.onNodeWithText("Paused bench press").assertExists()

        // Close asks about the changes; Keep editing stays, and Save from the prompt saves them
        compose.onNode(hasContentDescription("Close")).performClick()
        compose.onNode(hasText("Keep editing") and hasAnyAncestor(isDialog())).performClick()
        assertThat(exit).isNull()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("Keep editing")).fetchSemanticsNodes().isEmpty() }
        Espresso.pressBack()
        compose.onNode(hasText("Save") and hasAnyAncestor(isDialog())).performClick()

        waitUntil(TIMEOUT) { exit != null }
        val saved = save.saved.single()
        assertThat(exit).isEqualTo(TemplateEditorExit.Saved(save.routines.single(), isNew = false))
        assertThat(saved.uuid).isEqualTo("push")
        assertThat(saved.exerciseGroups[0].exercises.single().exercise?.name).isEqualTo("Paused bench press")
        assertThat(saved.targets(0)).hasSize(max)
        assertThat(saved.exerciseGroups[1].type).isEqualTo(SetType.SUPER.name)
        assertThat(saved.exerciseGroups[1].exercises.map { exercise -> exercise.sets.map { it.getRequiredReps() } })
            .containsExactly(listOf(12, 12), listOf(15, 12)).inOrder()
    }

    @Test
    fun deletingAnExerciseByItsSets() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))

        // The last set's bin takes the exercise with it, and says so; Undo brings it back where it was, with that set
        repeat(3) { deleteSet(0, 0) }
        compose.onNodeWithText("Exercise deleted").assertExists()
        compose.onNodeWithText("Bench press").assertDoesNotExist()
        compose.onNodeWithText("Undo").performClick()
        cell(0, 0).assertTextEquals("8")
        compose.onNodeWithTag(TemplateEditorTags.value(0, 1, 0)).assertDoesNotExist()

        // In the superset, an exercise's last set takes it out of the group, leaving the other on its own
        deleteSet(1, 0, exercise = 1)
        deleteSet(1, 1, exercise = 1)
        compose.onNodeWithText("Exercise deleted").assertExists()
        compose.onNodeWithText("Lateral raise").assertDoesNotExist()
        compose.onNodeWithText("SUPER SET").assertDoesNotExist()

        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        waitUntil(TIMEOUT) { exit != null }
        val saved = save.saved.single()
        assertThat(saved.exerciseGroups.map { it.type }).containsExactly(SetType.SINGLE.name, SetType.SINGLE.name)
        assertThat(saved.exerciseGroups.map { it.exercises.single().exercise?.name }).containsExactly("Bench press", "Cable fly").inOrder()
        assertThat(saved.targets(0)).containsExactly(8 to 0)
    }

    @Test
    fun reorganisingATemplate() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))

        // Split puts the superset's exercises on their own, each with its sets
        inView(TemplateEditorTags.split(1)).performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("SUPER SET").assertDoesNotExist()
        compose.onNodeWithTag(TemplateEditorTags.split(1)).assertDoesNotExist()
        cell(2, 1).assertTextEquals("12")

        // Superset with next joins the bench press and the fly; the last exercise has nothing to join
        compose.onNodeWithTag(TemplateEditorTags.join(2)).assertDoesNotExist()
        inView(TemplateEditorTags.join(0)).performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("SUPER SET").assertExists()
        cell(0, 0, exercise = 1).assertTextEquals("12")

        // Dragged by its grip below the raise, the superset moves as one. While held, every exercise shrinks to a card
        // of its names, with the grip centred on it. A held drag asks for a frame on every frame (to scroll near the
        // list's edge), so the clock only moves when told to until it's dropped.
        val gripToDrag = inView(TemplateEditorTags.grip(0))
        compose.mainClock.autoAdvance = false
        gripToDrag.performTouchInput {
            down(center)
            repeat(3) { moveBy(Offset(0f, 40f)) }
        }
        waitUntil(TIMEOUT) {
            compose.mainClock.advanceTimeByFrame()
            compose.onAllNodesWithTag(TemplateEditorTags.set(0, 0, 0)).fetchSemanticsNodes().isEmpty()
        }
        val type = compose.onNodeWithText("SUPER SET").getBoundsInRoot()
        val lastName = compose.onNodeWithText("Cable fly").getBoundsInRoot()
        val grip = compose.onNodeWithTag(TemplateEditorTags.grip(0)).getBoundsInRoot()
        assertThat((grip.top + grip.bottom).value / 2).isWithin(1f).of((type.top + lastName.bottom).value / 2)
        compose.onNodeWithTag(TemplateEditorTags.grip(0)).performTouchInput {
            repeat(27) { moveBy(Offset(0f, 40f)) }
            up()
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Lateral raise").assertExists()

        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        waitUntil(TIMEOUT) { exit != null }
        val saved = save.saved.single()
        assertThat(saved.exerciseGroups.map { group -> group.exercises.map { it.exercise?.name } }).containsExactly(
            listOf("Lateral raise"), listOf("Bench press", "Cable fly"),
        ).inOrder()
        assertThat(saved.exerciseGroups.map { it.type }).containsExactly(SetType.SINGLE.name, SetType.SUPER.name).inOrder()
        // The fly kept its 2 sets of 12; the bench press's third round copies the fly's last
        assertThat(saved.exerciseGroups[1].exercises.map { exercise -> exercise.sets.map { it.getRequiredReps() } })
            .containsExactly(listOf(10, 8, 8), listOf(12, 12, 12)).inOrder()
    }

    @Test
    fun anUntouchedNewTemplateClosesWithoutAsking() {
        show(viewModel(uuid = null))
        compose.onNodeWithText("New template").assertExists()

        Espresso.pressBack()

        waitUntil(TIMEOUT) { exit != null }
        assertThat(exit).isEqualTo(TemplateEditorExit.Closed)
        assertThat(save.saved).isEmpty()
    }

    @Test
    fun editsUndoneByHandCloseWithoutAsking() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))

        // A set added and deleted again, and a value typed back to what it was
        addSet(0)
        deleteSet(0, 3)
        cell(0, 0).performClick()
        keys("9")
        backspace()
        keys("10")
        key("Next set").performClick()

        compose.onNode(hasContentDescription("Close")).performClick()

        waitUntil(TIMEOUT) { exit != null }
        assertThat(exit).isEqualTo(TemplateEditorExit.Closed)
        assertThat(save.saved).isEmpty()
    }

    @Test
    fun discardingChanges() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))
        addSet(0)

        Espresso.pressBack()
        compose.onNodeWithText("Save your changes?").assertExists()
        compose.onNode(hasText("Discard") and hasAnyAncestor(isDialog())).performClick()

        waitUntil(TIMEOUT) { exit != null }
        assertThat(exit).isEqualTo(TemplateEditorExit.Closed)
        assertThat(save.saved).isEmpty()
    }

    @Test
    fun aTemplateShimmersUntilItLoads() {
        show(viewModel(uuid = "push"))

        compose.onNodeWithTag(TemplateEditorTags.Loading).assertExists()
        compose.onNodeWithTag(TemplateEditorTags.Save).assertDoesNotExist()
        compose.onNodeWithTag(TemplateEditorTags.Keypad).assertDoesNotExist()
        load.state.value = Load.Ready(push())

        compose.onNodeWithText("Push").assertExists()
        compose.onNodeWithTag(TemplateEditorTags.Loading).assertDoesNotExist()
    }

    @Test
    fun aTemplateThatCantBeLoadedIsTriedAgain() {
        load.state.value = Load.Unavailable(IllegalStateException("offline"))
        show(viewModel(uuid = "push"))

        // Nothing to save or type into until it loads
        compose.onNodeWithText("Couldn't load this template.").assertExists()
        compose.onNodeWithTag(TemplateEditorTags.Save).assertDoesNotExist()
        compose.onNodeWithTag(TemplateEditorTags.Keypad).assertDoesNotExist()
        load.state.value = Load.Ready(push())
        compose.onNodeWithText("Try again").performClick()

        compose.onNodeWithText("Push").assertExists()
        compose.onNodeWithTag(TemplateEditorTags.Save).assertExists()
        cell(0, 0).assertTextEquals("10")
    }

    @Test
    fun aDeletedTemplateSaysSoAndCloses() {
        load.state.value = Load.Unavailable(TemplateNotFoundException())
        show(viewModel(uuid = "push"))

        compose.onNodeWithText("This template has been deleted.").assertExists()
        compose.onNodeWithText("Try again").assertDoesNotExist()
        compose.onNode(hasContentDescription("Close")).performClick()

        waitUntil(TIMEOUT) { exit != null }
        assertThat(exit).isEqualTo(TemplateEditorExit.Closed)
    }

    @Test
    fun aFailedSaveSaysSoAndCanBeSavedAgain() {
        load.state.value = Load.Ready(push())
        show(viewModel(uuid = "push"))
        addSet(0)
        save.result = Either.Left(IllegalStateException("No user"))

        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        waitUntil(TIMEOUT) { compose.onAllNodes(hasText("Couldn't save the template. Try again.")).fetchSemanticsNodes().isNotEmpty() }
        assertThat(exit).isNull()

        save.result = Either.Right(Unit)
        compose.onNodeWithTag(TemplateEditorTags.Save).performClick()
        waitUntil(TIMEOUT) { exit != null }
        assertThat(save.saved.single().targets(0)).hasSize(4)
    }

    private fun viewModel(uuid: String?) = TemplateEditorViewModel(
        dispatcher = Dispatchers.Main,
        uuid = uuid,
        defaultName = "My template",
        loadTemplate = load,
        saveTemplate = save,
        analytics = NoAnalytics,
        ownExerciseUpdates = { ownUpdates },
    )

    private fun show(viewModel: TemplateEditorViewModel, onAddExercise: () -> Unit = {}) = compose.setContent {
        Theme {
            TemplateEditorScreen(
                viewModel = viewModel,
                onAddExercise = onAddExercise,
                onOpenExercise = { exercise, tab -> opened = exercise.name to tab },
                onExit = { exit = it },
            )
        }
    }

    // Bench press 10, 8 and 8 reps, then a superset of fly and raise, 2 rounds of 12, with 1:30 of rest
    private fun push() = RoutineDto(
        uuid = "push",
        name = "Push",
        exerciseGroups = mutableListOf(
            group(SetType.SINGLE, ExerciseDto(uuid = "bench", name = "Bench press") to listOf(10, 8, 8)),
            group(
                SetType.SUPER,
                ExerciseDto(uuid = "fly", name = "Cable fly") to listOf(12, 12),
                ExerciseDto(uuid = "raise", name = "Lateral raise") to listOf(12, 12),
            ),
        ),
    )

    private fun group(type: SetType, vararg exercises: Pair<ExerciseDto, List<Int>>) = ExerciseGroupDto(
        uuid = "group-${exercises.first().first.uuid}",
        type = type.name,
        restTimeSeconds = 90,
        exercises = exercises.map { (exercise, reps) ->
            RoutineExerciseDto("${exercise.uuid}-item", exercise, reps.map { SetDto(requiredReps = it) }.toMutableList())
        }.toMutableList(),
    )

    // As the picker hands an exercise over: one empty set
    private fun picked(name: String) = ExerciseGroupDto(
        uuid = "group-$name",
        type = SetType.SINGLE.name,
        exercises = mutableListOf(RoutineExerciseDto.buildRoutineExercise(ExerciseDto(uuid = name, name = name))),
    )

    private fun RoutineDto.targets(group: Int) =
        exerciseGroups[group].exercises.single().sets.map { it.getRequiredReps() to it.getRequiredTimeSeconds() }

    // Scrolled into view, as a long exercise runs past the screen and taps off it don't land
    private fun inView(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag(TemplateEditorTags.List).performScrollToNode(hasTestTag(tag))
        return compose.onNodeWithTag(tag)
    }

    private fun cell(block: Int, round: Int, exercise: Int = 0) = inView(TemplateEditorTags.value(block, round, exercise))

    // By click actions: scrolled into view, a button can still sit under the keypad, which takes a tap there
    private fun addSet(block: Int) = inView(TemplateEditorTags.addSet(block)).performSemanticsAction(SemanticsActions.OnClick)

    private fun deleteSet(block: Int, round: Int, exercise: Int = 0) =
        inView(TemplateEditorTags.deleteSet(block, round, exercise)).performSemanticsAction(SemanticsActions.OnClick)

    private fun rename(name: String) {
        inView(TemplateEditorTags.Name).performClick()
        compose.onNodeWithTag(TemplateEditorTags.NameField).performTextReplacement(name)
        compose.onNode(hasText("Save") and hasAnyAncestor(isDialog())).performClick()
    }

    // A key or button on the docked keypad, rather than the same text in the table
    private fun assertAboveKeypad(tag: String) {
        val cell = compose.onNodeWithTag(tag).getBoundsInRoot()
        val keypad = compose.onNodeWithTag(TemplateEditorTags.Keypad).getBoundsInRoot()
        assertThat(cell.bottom.value).isAtMost(keypad.top.value)
    }

    private fun key(text: String) = compose.onNode(hasText(text) and hasAnyAncestor(hasTestTag(TemplateEditorTags.Keypad)))

    private fun keys(digits: String) = digits.forEach { key(it.toString()).performClick() }

    private fun backspace() =
        compose.onNode(hasContentDescription("Delete") and hasAnyAncestor(hasTestTag(TemplateEditorTags.Keypad))).performClick()

    private class FakeLoadTemplate : LoadTemplateUseCase {
        val state = MutableStateFlow<Load<RoutineDto>>(Load.Loading)

        override fun invoke(uuid: String, ids: WorkoutBuilderIds): Flow<Load<Routine>> = state.map { load -> load.map { it.toRoutine(ids) } }
    }

    private class FakeSaveTemplate : SaveTemplateUseCase {
        var result: Either<Throwable, Unit> = Either.Right(Unit)
        val routines = mutableListOf<Routine>()

        // As Firestore gets them
        val saved get() = routines.map { it.toDto() }

        override suspend fun invoke(routine: Routine): Either<Throwable, Unit> = result.onRight { routines += routine }
    }

    private object NoAnalytics : TemplateEditorAnalytics {
        override fun screenViewed() = Unit
        override fun templateSaved(isNew: Boolean) = Unit
        override fun exercisesAdded() = Unit
        override fun setAdded() = Unit
        override fun setDeleted() = Unit
        override fun restChanged(seconds: Int) = Unit
        override fun timeForAllSets(seconds: Int) = Unit
        override fun setTypeChanged(type: SetType) = Unit
        override fun valueChanged(field: ValueField, value: Int?) = Unit
        override fun leavePromptShown() = Unit
        override fun leavePromptSaved() = Unit
        override fun leavePromptDiscarded() = Unit
        override fun leavePromptCancelled() = Unit
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
