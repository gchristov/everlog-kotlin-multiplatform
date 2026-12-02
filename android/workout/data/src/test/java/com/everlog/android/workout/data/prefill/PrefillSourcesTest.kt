package com.everlog.android.workout.data.prefill

import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.testfixtures.at
import com.everlog.android.workout.testfixtures.loggedSet
import com.everlog.android.workout.testfixtures.plannedSet
import com.everlog.android.workout.testfixtures.read
import com.everlog.android.workout.testfixtures.workout
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.TimeUnit

class PrefillSourcesTest {

    private val bench = ExerciseDto(uuid = "bench", name = "Bench press")
    private val squat = ExerciseDto(uuid = "squat", name = "Squat")

    // The first day of a month, which is when prefilling used to reset
    private val now = at(2026, 10, 1)

    // Last sessions

    @Test
    fun `the last session can be in the previous month`() {
        val source = source(bench, workout(at(2026, 9, 29), bench to listOf(loggedSet(8, 60f), loggedSet(8, 62.5f))))

        assertThat(source.lastSession!!.exercise.sets.map { it.weightKg }).containsExactly(60f, 62.5f).inOrder()
    }

    @Test
    fun `the last session can be several months ago`() {
        assertThat(source(bench, workout(at(2026, 3, 14), bench to listOf(loggedSet(8, 60f)))).lastSession).isNotNull()
    }

    @Test
    fun `the last session can be a year ago`() {
        assertThat(source(bench, workout(now - TimeUnit.DAYS.toMillis(365), bench to listOf(loggedSet(8, 60f)))).lastSession).isNotNull()
    }

    @Test
    fun `a session more than a year ago doesn't count`() {
        assertThat(source(bench, workout(now - TimeUnit.DAYS.toMillis(366), bench to listOf(loggedSet(8, 60f)))).lastSession).isNull()
    }

    @Test
    fun `the last session is the most recently completed, whatever the order they're read in`() {
        // The repository orders by created date, so an older workout can come first
        val source = source(
            bench,
            workout(at(2026, 9, 10), bench to listOf(loggedSet(8, 55f))),
            workout(at(2026, 9, 28), bench to listOf(loggedSet(8, 65f))),
            workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))),
        )

        assertThat(source.lastSession!!.exercise.sets.single().weightKg).isEqualTo(65f)
    }

    @Test
    fun `a session that didn't log the exercise is skipped`() {
        val source = source(
            bench,
            workout(at(2026, 9, 28), bench to listOf(plannedSet())),
            workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))),
        )

        assertThat(source.lastSession!!.exercise.sets.single().weightKg).isEqualTo(60f)
    }

    @Test
    fun `only sessions of the same exercise count`() {
        val source = source(
            bench,
            workout(at(2026, 9, 28), squat to listOf(loggedSet(5, 100f))),
            workout(at(2026, 9, 20), bench to listOf(loggedSet(8, 60f))),
        )

        assertThat(source.lastSession!!.exercise.sets.single().weightKg).isEqualTo(60f)
    }

    @Test
    fun `there's a source for each exercise asked for, with or without history`() {
        val history = listOf(workout(at(2026, 9, 28), bench to listOf(loggedSet(10, 60f))).read())

        val sources = prefillSources(listOf(bench, squat).map { it.toExercise() }, history, now, WeightUnit.KILOGRAM)

        assertThat(sources.keys).containsExactly("bench", "squat")
        assertThat(sources.getValue("bench").lastSession).isNotNull()
        assertThat(sources.getValue("squat").lastSession).isNull()
    }

    // 1RM

    @Test
    fun `the 1RM comes from a recent session rather than an older, higher one`() {
        val source = source(
            bench,
            workout(at(2026, 8, 1), bench to listOf(loggedSet(5, 90f))),
            workout(at(2025, 1, 1), bench to listOf(loggedSet(5, 120f))),
        )

        // Brzycki: 90 / (1.0278 - 0.0278 * 5)
        assertThat(source.orm).isWithin(0.01f).of(101.26f)
    }

    @Test
    fun `the 1RM counts a session exactly 90 days ago`() {
        assertThat(source(bench, workout(now - TimeUnit.DAYS.toMillis(90), bench to listOf(loggedSet(5, 90f)))).orm).isWithin(0.01f).of(101.26f)
    }

    @Test
    fun `there's no 1RM after a longer break`() {
        val source = source(
            bench,
            workout(at(2026, 6, 1), bench to listOf(loggedSet(5, 90f), loggedSet(5, 85f))),
            workout(at(2025, 1, 1), bench to listOf(loggedSet(5, 120f))),
        )

        assertThat(source.orm).isEqualTo(0f)
        assertThat(source.lastSession).isNotNull()
    }

    @Test
    fun `the 1RM ignores sets with more than 10 reps`() {
        // 20kg x 30 would give a 1RM of 103, and 80kg x 12 one of 115
        val source = source(
            bench,
            workout(at(2026, 9, 28), bench to listOf(loggedSet(30, 20f))),
            workout(at(2026, 9, 20), bench to listOf(loggedSet(12, 80f), loggedSet(5, 70f))),
        )

        // 70 / (1.0278 - 0.0278 * 5)
        assertThat(source.orm).isWithin(0.01f).of(78.76f)
    }

    private fun source(exercise: ExerciseDto, vararg history: WorkoutDto): PrefillSource =
        prefillSources(listOf(exercise.toExercise()), history.map { it.read() }, now, WeightUnit.KILOGRAM).getValue(exercise.uuid!!)
}
