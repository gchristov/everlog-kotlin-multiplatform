package com.everlog.android.exercise.testfixtures

import android.net.Uri
import com.everlog.android.exercise.data.ExerciseImageStorage
import com.everlog.android.exercise.data.model.ExerciseDto

class FakeExerciseImageStorage : ExerciseImageStorage {
    var resumed = 0
    val deleted = mutableListOf<Pair<String?, String>>()

    override fun resumePendingUploads() {
        resumed++
    }

    override fun uploadExerciseImage(filePath: Uri, exercise: ExerciseDto, userId: String) = Unit

    override fun deleteExerciseImage(exercise: ExerciseDto, userId: String) {
        deleted += exercise.uuid to userId
    }
}
