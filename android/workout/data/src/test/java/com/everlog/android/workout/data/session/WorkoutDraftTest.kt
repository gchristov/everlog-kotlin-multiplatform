package com.everlog.android.workout.data.session

import com.everlog.android.workout.data.domain.WorkoutTemplate
import com.everlog.android.workout.data.domain.getCompletedSetsCount
import com.everlog.android.workout.data.domain.toWorkout
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.model.ongoing.OngoingWorkoutJson
import com.everlog.android.workoutbuilder.data.SetRef
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import com.everlog.android.workoutbuilder.data.domain.ExerciseSet
import com.everlog.android.workoutbuilder.data.updateSet
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Test

class WorkoutDraftTest {

    // An ongoing workout as the app saves it on the phone: a superset with a set done, a set removed from a round
    // and a suggestion
    private val saved = """
        {"uuid":"w1","createdDate":1000,"completedDate":0,"fromRoutine":true,"note":"Felt strong",
         "routine":{"uuid":"push","name":"Push day","createdDate":500,"exerciseGroups":[
           {"uuid":"g1","type":"SUPER","restTimeSeconds":90,"exercises":[
             {"uuid":"e1","exercise":{"uuid":"fly","name":"Fly","splitSides":false,"createdDate":0,"privateToUser":false},
              "sets":[{"startedDate":2000,"completedDate":2000,"requiredReps":15,"reps":15,"weight":20.0,"removed":false},
                      {"requiredReps":15,"removed":false,"suggestedWeight":22.5}]},
             {"uuid":"e2","exercise":{"uuid":"raise","name":"Lateral raise","splitSides":false,"createdDate":0,"privateToUser":false},
              "sets":[{"reps":12,"removed":true},{"requiredReps":12,"removed":false}]}]}]}}
    """.trimIndent()

    private fun draft(json: String = saved) = Gson().fromJson(json, OngoingWorkoutJson::class.java).toDraft(WorkoutBuilderIds())

    @Test
    fun `the ongoing workout is saved exactly as it was`() {
        val again = Gson().toJson(draft().toSnapshot())

        assertThat(JsonParser.parseString(again)).isEqualTo(JsonParser.parseString(saved))
    }

    @Test
    fun `a draft holds the workout's details and the screen's state`() {
        val draft = draft()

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

        val sets = draft(json).blocks.single().rounds.map { it.sets.single() }

        assertThat(sets[0].reps).isEqualTo(10)
        assertThat(sets[0].weightKg).isNull()
        assertThat(sets[0].done).isTrue()
        assertThat(sets[1].timeSeconds).isEqualTo(30)
    }

    @Test
    fun `home reads the same saved workout for its resume prompt`() {
        val workout = Gson().fromJson(Gson().toJson(draft().toSnapshot()), WorkoutDto::class.java)

        assertThat(workout.getName()).isEqualTo("Push day")
        assertThat(workout.toWorkout().getCompletedSetsCount()).isEqualTo(1)
    }

    @Test
    fun `finishing leaves out removed sets and suggestions, and records when`() {
        val finished = draft().toWorkout(completedDate = 9_000L)

        assertThat(finished.completedDate).isEqualTo(9_000L)
        assertThat(finished.template).isEqualTo(WorkoutTemplate("push", 500L))
        val exercises = finished.groups.single().exercises
        assertThat(exercises.map { it.sets.size }).containsExactly(2, 1).inOrder()
        assertThat(exercises[0].sets[1]).isEqualTo(ExerciseSet(requiredReps = 15))
    }

    @Test
    fun `a set removed on the screen stays removed in the saved copy`() {
        val draft = draft()
        val block = draft.blocks.single()
        val edited = draft.copy(blocks = draft.blocks.updateSet(SetRef(block.id, block.rounds[0].id, 0)) { it.copy(removed = true) })

        val again = Gson().fromJson(Gson().toJson(edited.toSnapshot()), OngoingWorkoutJson::class.java)

        val fly = again.routine!!.exerciseGroups!!.single().exercises!![0]
        assertThat(fly.sets!!.map { it.removed }).containsExactly(true, false).inOrder()
    }
}
