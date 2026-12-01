package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UserChecksTest {

    @Test
    fun `the first name is the display name's first word`() {
        assertThat(UserDto(displayName = "Alex Smith").getFirstName()).isEqualTo("Alex")
        assertThat(UserDto(displayName = "").getFirstName()).isNull()
        assertThat(UserDto().getFirstName()).isNull()
    }

    @Test
    fun `an account without an email is a guest`() {
        assertThat(UserDto().isAnonymous()).isTrue()
        assertThat(UserDto(email = "a@b.c").isAnonymous()).isFalse()
    }
}
