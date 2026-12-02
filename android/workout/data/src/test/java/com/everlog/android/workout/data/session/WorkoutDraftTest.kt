package com.everlog.android.workout.data.session

import com.everlog.android.exercise.data.model.ExerciseDto
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.domain.WorkoutTemplate
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workoutbuilder.data.SetRef
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.domain.ExerciseSet
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.updateSet
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import org.junit.Test

class WorkoutDraftTest {

    private val fly = ExerciseDto(uuid = "fly", name = "Fly")
    private val raise = ExerciseDto(uuid = "raise", name = "Lateral raise")

    // An ongoing workout as the app saves it: a superset, a set done, a set removed from a round, a suggestion
    private val ongoing = WorkoutDto(
        uuid = "w1",
        routine = RoutineDto(
            uuid = "push",
            name = "Push day",
            createdDate = 500L,
            exerciseGroups = mutableListOf(
                ExerciseGroupDto(
                    uuid = "g1",
                    type = "SUPER",
                    restTimeSeconds = 90,
                    exercises = mutableListOf(
                        RoutineExerciseDto(
                            "e1",
                            fly,
                            mutableListOf(
                                SetDto(requiredReps = 15, reps = 15, weight = 20f, startedDate = 2_000L, completedDate = 2_000L),
                                SetDto(requiredReps = 15).apply { suggestedWeight = 22.5f },
                            ),
                        ),
                        RoutineExerciseDto("e2", raise, mutableListOf(SetDto(reps = 12, removed = true), SetDto(requiredReps = 12))),
                    ),
                ),
            ),
        ),
        createdDate = 1_000L,
        fromRoutine = true,
        note = "Felt strong",
    )

    @Test
    fun `the ongoing workout is saved exactly as it was`() {
        val draft = ongoing.toDraft(WorkoutBuilderIds())

        assertThat(Gson().toJson(draft.toOngoingDto())).isEqualTo(Gson().toJson(ongoing))
    }

    @Test
    fun `a draft holds the workout's details and the screen's state`() {
        val draft = ongoing.toDraft(WorkoutBuilderIds())

        assertThat(draft.name).isEqualTo("Push day")
        assertThat(draft.template).isEqualTo(WorkoutTemplate("push", 500L))
        val rounds = draft.blocks.single().rounds
        assertThat(rounds[0].sets[1].removed).isTrue()
        assertThat(rounds[1].sets[0].suggestedKg).isEqualTo(22.5f)
    }

    @Test
    fun `an ongoing workout saved by an older version resumes as it was`() {
        // As older versions wrote it: the set timer's remaining time, and a missing weight saved as -1
        val json = """
            {"uuid":"w1","createdDate":1000,"completedDate":0,"fromRoutine":true,
             "routine":{"uuid":"push","name":"Push day","createdDate":500,"exerciseGroups":[
               {"uuid":"g1","type":"SINGLE","restTimeSeconds":60,"exercises":[
                 {"uuid":"e1","exercise":{"uuid":"fly","name":"Fly","splitSides":false,"createdDate":0,"privateToUser":false},
                  "sets":[{"reps":10,"weight":-1.0,"completedDate":2000,"startedDate":2000,"removed":false},
                          {"timeSeconds":30,"remainingTimeSeconds":12,"removed":false}]}]}]}}
        """.trimIndent()

        val draft = Gson().fromJson(json, WorkoutDto::class.java).toDraft(WorkoutBuilderIds())

        val sets = draft.blocks.single().rounds.map { it.sets.single() }
        assertThat(sets[0].reps).isEqualTo(10)
        assertThat(sets[0].weightKg).isNull()
        assertThat(sets[0].done).isTrue()
        assertThat(sets[1].timeSeconds).isEqualTo(30)
    }

    @Test
    fun `finishing leaves out removed sets and suggestions, and records when`() {
        val draft = ongoing.toDraft(WorkoutBuilderIds())

        val finished = draft.toWorkout(completedDate = 9_000L)

        assertThat(finished.completedDate).isEqualTo(9_000L)
        assertThat(finished.template).isEqualTo(WorkoutTemplate("push", 500L))
        val exercises = finished.groups.single().exercises
        assertThat(exercises.map { it.sets.size }).containsExactly(2, 1).inOrder()
        assertThat(exercises[0].sets[1]).isEqualTo(ExerciseSet(requiredReps = 15))
        assertThat(finished.toDto().getExerciseGroups().single().exercises[0].sets[1].suggestedWeight).isNull()
    }

    @Test
    fun `a set removed on the screen stays removed in the saved copy`() {
        val draft = ongoing.toDraft(WorkoutBuilderIds())
        val block = draft.blocks.single()
        val edited = draft.copy(blocks = draft.blocks.updateSet(SetRef(block.id, block.rounds[0].id, 0)) { it.copy(removed = true) })

        val saved = Gson().fromJson(Gson().toJson(edited.toOngoingDto()), WorkoutDto::class.java)

        assertThat(saved.getExerciseGroups().single().exercises[0].sets.map { it.removed }).containsExactly(true, false).inOrder()
    }
}
