package com.everlog.android.template.data.store

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.exercise.data.ExerciseLookup
import com.everlog.android.template.data.model.RoutineDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RoutineDecoratorTest {

    private val renamed = ExerciseDto(uuid = "bench", name = "Barbell bench press", imageUrl = "new.png")
    private val lookup = object : ExerciseLookup {
        val asked = mutableListOf<Set<String>>()

        override fun find(uuids: Set<String>): Map<String, ExerciseDto> {
            asked += uuids
            return mapOf("bench" to renamed).filterKeys { it in uuids }
        }

        override fun onLateArrival(action: () -> Unit) = Unit
    }
    private val decorator = RoutineDecorator(lookup)

    @Test
    fun `a routine shows its exercises as they are now`() {
        val routine = routineWith("bench", "row")

        decorator.decorate(routine)

        assertThat(lookup.asked).containsExactly(setOf("bench", "row"))
        assertThat(routine.exercise("bench")).isSameInstanceAs(renamed)
    }

    @Test
    fun `an exercise the lookup doesn't have keeps its saved copy`() {
        val routine = routineWith("bench", "row")
        val saved = routine.exercise("row")

        decorator.decorate(routine)

        assertThat(routine.exercise("bench")).isSameInstanceAs(renamed)
        assertThat(routine.exercise("row")).isSameInstanceAs(saved)
    }

    private fun routineWith(vararg uuids: String) = RoutineDto(
        exerciseGroups = uuids.map { uuid ->
            ExerciseGroupDto(exercises = mutableListOf(RoutineExerciseDto(uuid, ExerciseDto(uuid = uuid, name = "Saved $uuid"))))
        }.toMutableList()
    )

    private fun RoutineDto.exercise(uuid: String) = exerciseGroups.flatMap { it.exercises }.first { it.uuid == uuid }.exercise
}
