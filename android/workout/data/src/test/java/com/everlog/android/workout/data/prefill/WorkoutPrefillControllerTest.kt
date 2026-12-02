package com.everlog.android.workout.data.prefill

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.settings.testfixtures.FakeUserSettings
import com.everlog.android.workout.data.findExercise
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.prefill.BaseWorkoutPrefillController
import com.everlog.android.workout.data.prefill.WorkoutPrefillController
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.plannedSet
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.getWeight
import com.everlog.android.workoutbuilder.data.isRequiredRepsEntered
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.TimeUnit

class WorkoutPrefillControllerTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val squat = ExerciseDto(uuid = "squat", name = "Squat")
    private val plank = ExerciseDto(uuid = "plank", name = "Plank")

    // The first day of a month, which is when prefilling used to reset
    private val now = at(2026, 10, 1)

    private val settings = FakeUserSettings(unit = WeightUnit.KILOGRAM, goal = MuscleGoal.HISTORY)

    // History

    @Test
    fun `history prefills from a session in the previous month`() {
        val history = listOf(workout(at(2026, 9, 29), bench to listOf(loggedSet(8, 60f), loggedSet(8, 62.5f))))
        val ongoing = workout(now, bench to listOf(plannedSet(), plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(60f, 62.5f).inOrder()
    }

    @Test
    fun `history prefills from a session several months ago`() {
        val history = listOf(workout(at(2026, 3, 14), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(60f)
    }

    @Test
    fun `history prefills from a session a year ago`() {
        val history = listOf(workout(now - TimeUnit.DAYS.toMillis(365), bench to listOf(loggedSet(8, 60f))))

        assertThat(WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit()).lastSession).isNotNull()
    }

    @Test
    fun `history leaves sets empty when the exercise was last done more than a year ago`() {
        val history = listOf(workout(now - TimeUnit.DAYS.toMillis(366), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit()).lastSession).isNull()
        assertThat(weights(ongoing, bench)).containsExactly(-1f)
    }

    @Test
    fun `history uses the most recently completed session regardless of store order`() {
        // The store orders by created date, so an older workout can come first
        val history = listOf(
                workout(at(2026, 9, 10), bench to listOf(loggedSet(8, 55f))),
                workout(at(2026, 9, 28), bench to listOf(loggedSet(8, 65f))),
                workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(65f)
    }

    @Test
    fun `history skips sessions where the exercise has no logged sets`() {
        val history = listOf(
                workout(at(2026, 9, 28), bench to listOf(plannedSet())),
                workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(60f)
    }

    @Test
    fun `history matches sets by position and leaves extra sets empty`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(8, 60f), loggedSet(6, 70f))))
        val ongoing = workout(now, bench to listOf(plannedSet(), plannedSet(), plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(60f, 70f, -1f).inOrder()
    }

    @Test
    fun `history only uses sessions of the same exercise`() {
        val history = listOf(
                workout(at(2026, 9, 28), squat to listOf(loggedSet(5, 100f))),
                workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()), squat to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(60f)
        assertThat(weights(ongoing, squat)).containsExactly(100f)
    }

    @Test
    fun `does not overwrite a weight that's already entered`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(loggedSet(8, 40f)))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(40f)
    }

    @Test
    fun `leaves sets empty when the exercise has no history`() {
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, emptyList())

        assertThat(weights(ongoing, bench)).containsExactly(-1f)
    }

    @Test
    fun `history prefill keeps the weight when using pounds`() {
        settings.setWeightUnit(WeightUnit.POUND)
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(8, 60f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        // 60kg in pounds
        assertThat(weights(ongoing, bench).single()).isWithin(0.01f).of(132.28f)
    }

    // 1RM

    @Test
    fun `1RM goal targets a percentage of a 1RM from the previous month`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        // Brzycki: 90 / (1.0278 - 0.0278 * 5) = 101.26
        val history = listOf(workout(at(2026, 9, 29), bench to listOf(loggedSet(5, 90f))))
        val ongoing = workout(now, bench to listOf(plannedSet(), plannedSet()))

        prefill(ongoing, history)

        // 80% of 101.26 = 81.01, rounded up
        assertThat(weights(ongoing, bench)).containsExactly(82f, 82f)
    }

    @Test
    fun `1RM goal prefers a recent 1RM over an older, higher one`() {
        val history = listOf(
                workout(at(2026, 8, 1), bench to listOf(loggedSet(5, 90f))),
                workout(at(2025, 1, 1), bench to listOf(loggedSet(5, 120f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())

        assertThat(source.orm).isWithin(0.01f).of(101.26f)
    }

    @Test
    fun `1RM goal falls back to the last session's weights when there's no recent 1RM`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        // Over 90 days ago, e.g. coming back from a break
        val history = listOf(
                workout(at(2026, 6, 1), bench to listOf(loggedSet(5, 90f), loggedSet(5, 85f))),
                workout(at(2025, 1, 1), bench to listOf(loggedSet(5, 120f))))
        val ongoing = workout(now, bench to listOf(plannedSet(), plannedSet()))

        prefill(ongoing, history)

        assertThat(WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit()).orm).isEqualTo(0f)
        assertThat(weights(ongoing, bench)).containsExactly(90f, 85f).inOrder()
    }

    @Test
    fun `1RM counts a session exactly 90 days ago`() {
        val history = listOf(workout(now - TimeUnit.DAYS.toMillis(90), bench to listOf(loggedSet(5, 90f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())

        assertThat(source.orm).isWithin(0.01f).of(101.26f)
    }

    @Test
    fun `1RM goal leaves sets empty when no set has weight`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(SetDto(reps = 8))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(-1f)
    }

    @Test
    fun `1RM target isn't bumped up by float noise`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        // A single rep's 1RM is its weight, which comes out as 100.00001
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(1, 100f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(80f)
    }

    @Test
    fun `1RM ignores sets with more than 10 reps`() {
        // 20kg x 30 would give a 1RM of 103, and 80kg x 12 one of 115
        val history = listOf(
                workout(at(2026, 9, 28), bench to listOf(loggedSet(30, 20f))),
                workout(at(2026, 9, 20), bench to listOf(loggedSet(12, 80f), loggedSet(5, 70f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())

        // 70 / (1.0278 - 0.0278 * 5)
        assertThat(source.orm).isWithin(0.01f).of(78.76f)
    }

    @Test
    fun `1RM goal falls back to history when every weighted set has more than 10 reps`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(30, 20f))))
        val ongoing = workout(now, bench to listOf(plannedSet()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(20f)
    }

    // Reps and time

    @Test
    fun `history prefills reps by set position and leaves extra sets empty`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), loggedSet(8, 65f))))
        val ongoing = workout(now, bench to listOf(SetDto(), SetDto(), SetDto()))

        prefill(ongoing, history)

        assertThat(reps(ongoing, bench)).containsExactly(10, 8, -1).inOrder()
    }

    @Test
    fun `does not overwrite reps that are already entered`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        val ongoing = workout(now, bench to listOf(SetDto(reps = 12)))

        prefill(ongoing, history)

        assertThat(reps(ongoing, bench)).containsExactly(12)
    }

    @Test
    fun `keeps a template's reps and still prefills the weight`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        // As started from a template, see WorkoutDto.prefillRequiredMetrics
        val ongoing = workout(now, bench to listOf(SetDto(requiredReps = 5, reps = 5)))

        prefill(ongoing, history)

        assertThat(reps(ongoing, bench)).containsExactly(5)
        assertThat(weights(ongoing, bench)).containsExactly(60f)
    }

    @Test
    fun `history prefills time for timed sets by set position`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(timeSeconds = 45), SetDto(timeSeconds = 30))))
        val ongoing = workout(now, plank to listOf(SetDto(), SetDto()))

        prefill(ongoing, history)

        assertThat(times(ongoing, plank)).containsExactly(45, 30).inOrder()
        assertThat(reps(ongoing, plank)).containsExactly(-1, -1)
    }

    @Test
    fun `does not give reps to a timed set`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        val ongoing = workout(now, bench to listOf(SetDto(timeSeconds = 30)))

        prefill(ongoing, history)

        assertThat(times(ongoing, bench)).containsExactly(30)
        assertThat(reps(ongoing, bench)).containsExactly(-1)
    }

    @Test
    fun `does not give a time to a set with reps`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(timeSeconds = 45))))
        val ongoing = workout(now, plank to listOf(SetDto(reps = 10)))

        prefill(ongoing, history)

        assertThat(reps(ongoing, plank)).containsExactly(10)
        assertThat(times(ongoing, plank)).containsExactly(0)
    }

    @Test
    fun `does not replace a template's time target with reps`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(loggedSet(10, 20f))))
        val ongoing = workout(now, plank to listOf(SetDto(requiredTimeSeconds = 60)))

        prefill(ongoing, history)

        val set = sets(ongoing, plank).single()
        assertThat(set.getRequiredTimeSeconds()).isEqualTo(60)
        assertThat(set.getReps()).isEqualTo(-1)
    }

    @Test
    fun `leaves reps empty when the historic set only has a weight`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), SetDto(weight = 65f))))
        val ongoing = workout(now, bench to listOf(SetDto(), SetDto()))

        prefill(ongoing, history)

        assertThat(reps(ongoing, bench)).containsExactly(10, -1).inOrder()
        assertThat(weights(ongoing, bench)).containsExactly(60f, 65f).inOrder()
    }

    @Test
    fun `1RM goal takes the weight from the 1RM and the reps from the last session`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        val history = listOf(workout(at(2026, 9, 29), bench to listOf(loggedSet(5, 90f))))
        val ongoing = workout(now, bench to listOf(SetDto()))

        prefill(ongoing, history)

        assertThat(weights(ongoing, bench)).containsExactly(82f)
        assertThat(reps(ongoing, bench)).containsExactly(5)
    }

    // Targeted prefill

    @Test
    fun `only prefills the exercises passed in`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f)), squat to listOf(loggedSet(5, 100f))))
        // The user cleared bench, then added squat
        val ongoing = workout(now, bench to listOf(SetDto()), squat to listOf(SetDto()))

        WorkoutPrefillController.prefill(ongoing.findExercise(squat)!!, history, now, settings.prefillSettings())

        assertThat(reps(ongoing, bench)).containsExactly(-1)
        assertThat(weights(ongoing, bench)).containsExactly(-1f)
        assertThat(reps(ongoing, squat)).containsExactly(5)
        assertThat(weights(ongoing, squat)).containsExactly(100f)
    }

    @Test
    fun `returns what each exercise was prefilled from`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        val ongoing = workout(now, bench to listOf(SetDto()), squat to listOf(SetDto()))

        val sources = prefill(ongoing, history)

        assertThat(sources.keys).containsExactly("bench", "squat")
        assertThat(sources.getValue("bench").lastSession).isNotNull()
        assertThat(sources.getValue("squat").lastSession).isNull()
    }

    @Test
    fun `building the sources doesn't change the sets`() {
        // As when resuming a workout, where the user may have cleared prefilled values
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        val ongoing = workout(now, bench to listOf(SetDto()))

        val sources = WorkoutPrefillController.buildPrefillSources(listOf(bench), history, now, settings.weightUnit())

        assertThat(sources.getValue("bench").lastSession).isNotNull()
        assertThat(reps(ongoing, bench)).containsExactly(-1)
        assertThat(weights(ongoing, bench)).containsExactly(-1f)
    }

    @Test
    fun `applying fills sets added after the sources were built`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), loggedSet(8, 65f))))
        val ongoing = workout(now, bench to listOf(SetDto()))
        val sources = WorkoutPrefillController.buildPrefillSources(listOf(bench), history, now, settings.weightUnit())
        // The user added a set while history was loading
        ongoing.findExercise(bench)!!.single().sets.add(SetDto())

        WorkoutPrefillController.applyPrefill(ongoing.findExercise(bench)!!, sources, settings.prefillSettings())

        assertThat(reps(ongoing, bench)).containsExactly(10, 8).inOrder()
    }

    @Test
    fun `applying skips exercises without a source`() {
        val ongoing = workout(now, bench to listOf(SetDto()))

        WorkoutPrefillController.applyPrefill(ongoing.findExercise(bench)!!, emptyMap(), settings.prefillSettings())

        assertThat(reps(ongoing, bench)).containsExactly(-1)
    }

    // Added sets

    @Test
    fun `an added set takes the same set of the last session instead of the copied one`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), loggedSet(8, 65f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())
        // A copy of set 1, as made by ExerciseGroupDto.setAdd
        val added = loggedSet(10, 60f)

        assertThat(WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())).isTrue()

        assertThat(added.getReps()).isEqualTo(8)
        assertThat(added.getWeight(settings.weightUnit())).isEqualTo(65f)
    }

    @Test
    fun `an added set past the last session keeps the copied values`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())
        val added = loggedSet(12, 50f)

        assertThat(WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())).isFalse()

        assertThat(added.getReps()).isEqualTo(12)
        assertThat(added.getWeight(settings.weightUnit())).isEqualTo(50f)
    }

    @Test
    fun `an added set keeps the copied values when the last session skipped that set`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), SetDto(weight = 65f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())
        val added = loggedSet(10, 60f)

        assertThat(WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())).isFalse()

        assertThat(added.getReps()).isEqualTo(10)
    }

    @Test
    fun `an added set can switch from reps to time`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(reps = 10), SetDto(timeSeconds = 45))))
        val source = WorkoutPrefillController.buildPrefillSource(plank, history, now, settings.weightUnit())
        val added = SetDto(reps = 10)

        WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())

        assertThat(added.getTimeSeconds()).isEqualTo(45)
        assertThat(added.getReps()).isEqualTo(-1)
    }

    @Test
    fun `an added set drops the template target copied from the previous set`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f), loggedSet(8, 65f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())
        val added = SetDto(requiredReps = 10, reps = 10)

        WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())

        assertThat(added.isRequiredRepsEntered()).isFalse()
        assertThat(added.getReps()).isEqualTo(8)
    }

    @Test
    fun `an added set with a 1RM goal targets the 1RM`() {
        settings.setMuscleGoal(MuscleGoal.GROWTH)
        val history = listOf(workout(at(2026, 9, 29), bench to listOf(loggedSet(5, 90f), loggedSet(5, 85f))))
        val source = WorkoutPrefillController.buildPrefillSource(bench, history, now, settings.weightUnit())
        // Copied from set 1 after the user lowered its weight
        val added = loggedSet(6, 70f)

        WorkoutPrefillController.prefillAddedSet(source, added, 1, settings.prefillSettings())

        assertThat(added.getWeight(settings.weightUnit())).isEqualTo(82f)
        assertThat(added.getReps()).isEqualTo(5)
    }

    // Helpers

    private fun prefill(workout: WorkoutDto, history: List<WorkoutDto>): Map<String, BaseWorkoutPrefillController.PrefillSource> {
        return WorkoutPrefillController.prefill(workout.getExerciseGroups().flatMap { it.exercises }, history, now, settings.prefillSettings())
    }

    private fun sets(workout: WorkoutDto, exercise: ExerciseDto): List<SetDto> {
        return workout.findExercise(exercise)!!.single().sets
    }

    private fun weights(workout: WorkoutDto, exercise: ExerciseDto): List<Float> {
        return sets(workout, exercise).map { it.getWeight(settings.weightUnit()) }
    }

    private fun reps(workout: WorkoutDto, exercise: ExerciseDto): List<Int> {
        return sets(workout, exercise).map { it.getReps() }
    }

    private fun times(workout: WorkoutDto, exercise: ExerciseDto): List<Int> {
        return sets(workout, exercise).map { it.getTimeSeconds() }
    }
}
