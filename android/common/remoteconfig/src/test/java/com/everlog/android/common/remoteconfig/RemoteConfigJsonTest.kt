package com.everlog.android.common.remoteconfig

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RemoteConfigJsonTest {

    private data class Banner(val title: String? = null, val days: Int = 0)

    @Test
    fun `reads a value into its model`() {
        assertThat(RemoteConfigJson.parse("""{"title":"Hi","days":3}""", Banner::class.java)).isEqualTo(Banner("Hi", 3))
    }

    @Test
    fun `no value gives null`() {
        assertThat(RemoteConfigJson.parse(null, Banner::class.java)).isNull()
        assertThat(RemoteConfigJson.parse("", Banner::class.java)).isNull()
    }

    @Test
    fun `a typo in the console gives null rather than a crash`() {
        assertThat(RemoteConfigJson.parse("""{"days":"three"}""", Banner::class.java)).isNull()
    }
}
