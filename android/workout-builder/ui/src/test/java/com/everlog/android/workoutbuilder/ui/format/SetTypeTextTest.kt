package com.everlog.android.workoutbuilder.ui.format

import com.everlog.android.workoutbuilder.data.model.SetType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SetTypeTextTest {

    @Test
    fun `every set type has a title and a description`() {
        SetType.values().forEach { type ->
            assertThat(setTypeTitleRes(type.name)).isNotNull()
            assertThat(setTypeDescriptionRes(type.name)).isNotNull()
        }
    }
}
