package com.everlog.android.workout.data.prefill

import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.read
import com.everlog.android.workout.testfixtures.workout
import com.everlog.android.workoutbuilder.data.SetMode
import com.everlog.android.workoutbuilder.data.WorkoutSet
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SetPrefillTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val plank = ExerciseDto(uuid = "plank", name = "Plank")

    private val now = at(2026, 10, 1)
    private var settings = PrefillSettings(WeightUnit.KILOGRAM, MuscleGoal.HISTORY)

    private val planned = WorkoutSet(requiredReps = 8)
    private val timed = WorkoutSet(mode = SetMode.Time)

    // Weights from the last session

    @Test
    fun `each set takes the weight of the last session's set at its place, and extra sets stay empty`() {
        val sets = filled(benchHistory(loggedSet(8, 60f), loggedSet(6, 70f)), planned, planned, planned)

        assertThat(sets.map { it.weightKg }).containsExactly(60f, 70f, null).inOrder()
    }

    @Test
    fun `a weight already entered stays`() {
        val sets = filled(benchHistory(loggedSet(8, 60f)), WorkoutSet(reps = 8, weightKg = 40f))

        assertThat(sets.single().weightKg).isEqualTo(40f)
    }

    @Test
    fun `sets stay empty without history`() {
        val source = prefillSources(listOf(bench.toExercise()), emptyList(), now, WeightUnit.KILOGRAM).getValue("bench")

        assertThat(planned.filledFrom(source, 0, settings)).isEqualTo(planned)
    }

    @Test
    fun `the weight stays the same in pounds`() {
        settings = settings.copy(weightUnit = WeightUnit.POUND)

        val sets = filled(benchHistory(loggedSet(8, 60f)), planned)

        assertThat(sets.single().weightKg!!).isWithin(0.01f).of(60f)
    }

    // 1RM

    @Test
    fun `a 1RM goal targets a share of the 1RM`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        // Brzycki: 90 / (1.0278 - 0.0278 * 5) = 101.26, of which 80% is 81.01, rounded up
        val sets = filled(benchHistory(loggedSet(5, 90f)), planned, planned)

        assertThat(sets.map { it.weightKg }).containsExactly(82f, 82f)
    }

    @Test
    fun `a 1RM goal takes the last session's weights when there's no recent 1RM`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)
        val history = listOf(workout(at(2026, 6, 1), bench to listOf(loggedSet(5, 90f), loggedSet(5, 85f))))

        val sets = filled(history, planned, planned)

        assertThat(sets.map { it.weightKg }).containsExactly(90f, 85f).inOrder()
    }

    @Test
    fun `a 1RM goal leaves sets empty when no set had a weight`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        val sets = filled(benchHistory(SetDto(reps = 8)), planned)

        assertThat(sets.single().weightKg).isNull()
    }

    @Test
    fun `a 1RM target isn't bumped up by float noise`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        // A single rep's 1RM is its weight, which comes out as 100.00001
        val sets = filled(benchHistory(loggedSet(1, 100f)), planned)

        assertThat(sets.single().weightKg).isEqualTo(80f)
    }

    @Test
    fun `a 1RM goal takes the last session's weights when every weighted set had more than 10 reps`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        val sets = filled(benchHistory(loggedSet(30, 20f)), planned)

        assertThat(sets.single().weightKg).isEqualTo(20f)
    }

    @Test
    fun `a 1RM goal takes the weight from the 1RM and the reps from the last session`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        val set = filled(benchHistory(loggedSet(5, 90f)), WorkoutSet()).single()

        assertThat(set.weightKg).isEqualTo(82f)
        assertThat(set.reps).isEqualTo(5)
    }

    // Reps and time

    @Test
    fun `each set takes the reps of the last session's set at its place, and extra sets stay empty`() {
        val sets = filled(benchHistory(loggedSet(10, 60f), loggedSet(8, 65f)), WorkoutSet(), WorkoutSet(), WorkoutSet())

        assertThat(sets.map { it.reps }).containsExactly(10, 8, null).inOrder()
    }

    @Test
    fun `reps already entered stay`() {
        assertThat(filled(benchHistory(loggedSet(10, 60f)), WorkoutSet(reps = 12)).single().reps).isEqualTo(12)
    }

    @Test
    fun `a template's reps stay, and the weight is still filled in`() {
        val set = filled(benchHistory(loggedSet(10, 60f)), WorkoutSet(requiredReps = 5, reps = 5)).single()

        assertThat(set.reps).isEqualTo(5)
        assertThat(set.weightKg).isEqualTo(60f)
    }

    @Test
    fun `timed sets take the last session's times`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(timeSeconds = 45), SetDto(timeSeconds = 30))))

        val sets = filled(history, WorkoutSet(), WorkoutSet())

        assertThat(sets.map { it.mode }).containsExactly(SetMode.Time, SetMode.Time)
        assertThat(sets.map { it.timeSeconds }).containsExactly(45, 30).inOrder()
        assertThat(sets.map { it.reps }).containsExactly(null, null)
    }

    @Test
    fun `a set with a time doesn't take reps`() {
        val set = filled(benchHistory(loggedSet(10, 60f)), timed.copy(timeSeconds = 30)).single()

        assertThat(set.timeSeconds).isEqualTo(30)
        assertThat(set.reps).isNull()
    }

    @Test
    fun `a set with reps doesn't take a time`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(timeSeconds = 45))))

        val set = filled(history, WorkoutSet(reps = 10)).single()

        assertThat(set.reps).isEqualTo(10)
        assertThat(set.timeSeconds).isNull()
    }

    @Test
    fun `a template's time target isn't replaced with reps`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(loggedSet(10, 20f))))

        val set = filled(history, timed.copy(requiredTimeSeconds = 60)).single()

        assertThat(set.mode).isEqualTo(SetMode.Time)
        assertThat(set.requiredTimeSeconds).isEqualTo(60)
        assertThat(set.reps).isNull()
    }

    @Test
    fun `a set whose last session only had a weight takes the weight and no reps`() {
        val sets = filled(benchHistory(loggedSet(10, 60f), SetDto(weight = 65f)), WorkoutSet(), WorkoutSet())

        assertThat(sets.map { it.reps }).containsExactly(10, null).inOrder()
        assertThat(sets.map { it.weightKg }).containsExactly(60f, 65f).inOrder()
    }

    @Test
    fun `values of the set's other mode stay`() {
        val history = listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(timeSeconds = 45))))

        // Reps typed in, then switched to time
        val set = filled(history, timed.copy(reps = 10)).single()

        assertThat(set.timeSeconds).isEqualTo(45)
        assertThat(set.reps).isEqualTo(10)
    }

    @Test
    fun `the set's own state stays`() {
        val set = filled(benchHistory(loggedSet(10, 60f)), WorkoutSet(removed = true, suggestedKg = 50f)).single()

        assertThat(set.removed).isTrue()
        assertThat(set.suggestedKg).isEqualTo(50f)
    }

    // Added sets

    @Test
    fun `an added set takes the last session's set at its place instead of the copied values`() {
        // A copy of set 1, as adding a set makes
        val added = WorkoutSet(reps = 10, weightKg = 60f)

        val set = added.addedFilledFrom(benchSource(loggedSet(10, 60f), loggedSet(8, 65f)), 1, settings)

        assertThat(set.reps).isEqualTo(8)
        assertThat(set.weightKg).isEqualTo(65f)
    }

    @Test
    fun `an added set past the last session keeps the copied values`() {
        val added = WorkoutSet(reps = 12, weightKg = 50f)

        assertThat(added.addedFilledFrom(benchSource(loggedSet(10, 60f)), 1, settings)).isEqualTo(added)
    }

    @Test
    fun `an added set keeps the copied values when the last session skipped that set`() {
        val added = WorkoutSet(reps = 10, weightKg = 60f)

        assertThat(added.addedFilledFrom(benchSource(loggedSet(10, 60f), SetDto(weight = 65f)), 1, settings)).isEqualTo(added)
    }

    @Test
    fun `an added set can switch from reps to time`() {
        val source = prefillSources(listOf(plank.toExercise()), listOf(workout(at(2026, 9, 28), plank to listOf(SetDto(reps = 10), SetDto(timeSeconds = 45))).read()), now, WeightUnit.KILOGRAM)
            .getValue("plank")

        val set = WorkoutSet(reps = 10).addedFilledFrom(source, 1, settings)

        assertThat(set.mode).isEqualTo(SetMode.Time)
        assertThat(set.timeSeconds).isEqualTo(45)
        assertThat(set.reps).isNull()
    }

    @Test
    fun `an added set drops the template target copied from the previous set`() {
        val set = WorkoutSet(requiredReps = 10, reps = 10).addedFilledFrom(benchSource(loggedSet(10, 60f), loggedSet(8, 65f)), 1, settings)

        assertThat(set.requiredReps).isNull()
        assertThat(set.reps).isEqualTo(8)
    }

    @Test
    fun `an added set with a 1RM goal targets the 1RM`() {
        settings = settings.copy(muscleGoal = MuscleGoal.GROWTH)

        // Copied from set 1 after the user lowered its weight
        val set = WorkoutSet(reps = 6, weightKg = 70f).addedFilledFrom(benchSource(loggedSet(5, 90f), loggedSet(5, 85f)), 1, settings)

        assertThat(set.weightKg).isEqualTo(82f)
        assertThat(set.reps).isEqualTo(5)
    }

    private fun benchHistory(vararg sets: SetDto): List<WorkoutDto> = listOf(workout(at(2026, 9, 29), bench to sets.toList()))

    private fun benchSource(vararg sets: SetDto): PrefillSource =
        prefillSources(listOf(bench.toExercise()), benchHistory(*sets).map { it.read() }, now, WeightUnit.KILOGRAM).getValue("bench")

    // The sets filled in from the history of the only exercise in it
    private fun filled(history: List<WorkoutDto>, vararg sets: WorkoutSet): List<WorkoutSet> {
        val exercise = history.first().getExerciseGroups().first().exercises.first().exercise!!
        val source = prefillSources(listOf(exercise.toExercise()), history.map { it.read() }, now, settings.weightUnit).getValue(exercise.uuid!!)
        return sets.mapIndexed { index, set -> set.filledFrom(source, index, settings) }
    }
}
