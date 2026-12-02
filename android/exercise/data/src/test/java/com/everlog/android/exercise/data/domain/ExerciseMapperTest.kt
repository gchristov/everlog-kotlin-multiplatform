package com.everlog.android.exercise.data.domain

import com.everlog.android.exercise.data.model.ExerciseDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExerciseMapperTest {

    @Test
    fun `an exercise comes back as it was stored`() {
        val own = ExerciseDto(
            uuid = "curl",
            name = "Cable curl",
            category = "Arms",
            splitSides = true,
            createdDate = 1_000L,
            imageUrl = "https://images/curl.png",
            createdByUserId = "user",
            privateToUser = true,
        )

        assertThat(own.toExercise().toDto().asMap()).isEqualTo(own.asMap())
        assertThat(ExerciseDto().toExercise().toDto().asMap()).isEqualTo(ExerciseDto().asMap())
    }
}
