package com.everlog.android.workoutbuilder.data.model

import com.everlog.android.common.kotlin.format.setTypeDescriptionRes
import com.everlog.android.common.kotlin.format.setTypeTitleRes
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
