package com.everlog.android.workout.exercisegroups.adapter

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.getWeight
import com.everlog.android.workoutbuilder.data.isWeightEntered
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.updateWeight
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SetSteppersTest {

    @Test
    fun `modifying adds the offset in the user's unit`() {
        val set = SetDto()
        set.updateWeight(100f, WeightUnit.POUND)

        set.modifyWeight(5f, WeightUnit.POUND)

        assertThat(set.getWeight(WeightUnit.POUND)).isWithin(0.001f).of(105f)
    }

    @Test
    fun `modifying up by 1 from no weight starts at 1`() {
        val set = SetDto()

        set.modifyWeight(1f, WeightUnit.KILOGRAM)

        assertThat(set.getWeight(WeightUnit.KILOGRAM)).isEqualTo(1f)
    }

    @Test
    fun `modifying down to zero or below clears the weight`() {
        val set = SetDto()
        set.updateWeight(2.5f, WeightUnit.KILOGRAM)

        set.modifyWeight(-2.5f, WeightUnit.KILOGRAM)

        assertThat(set.isWeightEntered()).isFalse()
    }

    @Test
    fun `stepping reps up from none starts at 1, and down to zero clears them`() {
        val set = SetDto()

        set.modifyReps(1)
        assertThat(set.getReps()).isEqualTo(1)

        set.modifyReps(-1)
        assertThat(set.getReps()).isEqualTo(-1)
    }

    @Test
    fun `a set without reps or time shows reps, a timed one shows time`() {
        val timed = SetDto().apply { updateTimeSeconds(60) }

        assertThat(SetDto().canShowRepOptions()).isTrue()
        assertThat(SetDto().canShowTimeOptions()).isFalse()
        assertThat(timed.canShowRepOptions()).isFalse()
        assertThat(timed.canShowTimeOptions()).isTrue()
    }
}
