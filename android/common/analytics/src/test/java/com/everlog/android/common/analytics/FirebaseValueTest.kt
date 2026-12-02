package com.everlog.android.common.analytics

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FirebaseValueTest {

    @Test
    fun `text goes as it is`() {
        assertThat(firebaseValue("screen")).isEqualTo("screen")
    }

    @Test
    fun `whole numbers go as Long`() {
        assertThat(firebaseValue(3)).isEqualTo(3L)
        assertThat(firebaseValue(1_234_567_890_123L)).isEqualTo(1_234_567_890_123L)
    }

    @Test
    fun `decimals go as Double, a Float as it reads`() {
        assertThat(firebaseValue(62.3f)).isEqualTo(62.3)
        assertThat(firebaseValue(22.5)).isEqualTo(22.5)
    }

    @Test
    fun `Booleans go as 1 or 0`() {
        assertThat(firebaseValue(true)).isEqualTo(1L)
        assertThat(firebaseValue(false)).isEqualTo(0L)
    }

    @Test
    fun `nulls and other types aren't sent`() {
        assertThat(firebaseValue(null)).isNull()
        assertThat(firebaseValue(listOf(1))).isNull()
    }
}
