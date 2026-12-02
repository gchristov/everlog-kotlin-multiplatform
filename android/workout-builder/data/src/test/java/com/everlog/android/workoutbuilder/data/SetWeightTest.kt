package com.everlog.android.workoutbuilder.data

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SetWeightTest {

    @Test
    fun `a weight is stored in kg and read back in either unit`() {
        val set = SetDto()

        set.updateWeight(100f, WeightUnit.KILOGRAM)

        assertThat(set.weight).isEqualTo(100f)
        assertThat(set.getWeight(WeightUnit.KILOGRAM)).isEqualTo(100f)
        assertThat(set.getWeight(WeightUnit.POUND)).isWithin(0.01f).of(220.46f)
    }

    @Test
    fun `a weight entered in pounds is stored in kg`() {
        val set = SetDto()

        set.updateWeight(220.462f, WeightUnit.POUND)

        assertThat(set.weight!!).isWithin(0.001f).of(100f)
    }

    @Test
    fun `no weight reads as -1 and isn't entered`() {
        val set = SetDto()

        assertThat(set.getWeight(WeightUnit.POUND)).isEqualTo(-1f)
        assertThat(set.isWeightEntered()).isFalse()
    }

    @Test
    fun `a weight of zero or less clears it`() {
        val set = SetDto()
        set.updateWeight(50f, WeightUnit.KILOGRAM)

        set.updateWeight(0f, WeightUnit.KILOGRAM)

        assertThat(set.weight).isNull()
        assertThat(set.isWeightEntered()).isFalse()
    }

    @Test
    fun `the heavier set is better whichever unit it was entered in`() {
        val heavier = SetDto().apply { updateWeight(100f, WeightUnit.KILOGRAM) }
        val lighter = SetDto().apply { updateWeight(200f, WeightUnit.POUND) }

        assertThat(heavier.isBetterThan(lighter, compareWeight = true)).isTrue()
        assertThat(lighter.isBetterThan(heavier, compareWeight = true)).isFalse()
        assertThat(lighter.isBetterThan(SetDto(), compareWeight = true)).isTrue()
    }
}
