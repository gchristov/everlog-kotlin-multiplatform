package com.everlog.android.common.data.model.workout

import java.io.Serializable

data class WorkoutState (

        var groupIndex: Int = 0,
        var setIndex: Int = 0,
        var exerciseIndex: Int = 0,
        var exercisesInGroup: Int = 0

) : Serializable