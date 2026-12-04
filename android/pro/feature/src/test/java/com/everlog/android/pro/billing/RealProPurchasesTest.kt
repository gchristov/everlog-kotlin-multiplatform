package com.everlog.android.pro.billing

import android.content.Intent
import com.everlog.android.auth.data.AuthActionListener
import com.everlog.android.auth.data.Authentication
import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.auth.testfixtures.FakeUserSession
import com.everlog.android.pro.data.model.ProSubscriptionDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

// Purchases from Play can't be built off a device, so these cover what having none does
class RealProPurchasesTest {

    private val saved = mutableListOf<UserDto>()
    private val authentication = object : Authentication {
        override val isLoggedIn = true
        override val isTestLabAccount = false
        override fun initialize(listener: AuthActionListener) = Unit
        override fun login(email: String, password: String, listener: AuthActionListener) = Unit
        override fun loginAnonymously(listener: AuthActionListener) = Unit
        override fun googleSignInIntent() = Intent()
        override fun loginWithGoogle(result: Intent?, listener: AuthActionListener) = Unit
        override fun register(fullName: String, email: String, password: String, listener: AuthActionListener) = Unit
        override fun requestPasswordReset(email: String, listener: AuthActionListener) = Unit
        override fun logout(listener: AuthActionListener) = Unit

        override fun saveUser(user: UserDto) {
            saved += user
        }
    }

    private fun purchases(subscription: ProSubscriptionDto?) =
        RealProPurchases(FakeUserSession(UserDto(id = "user", subscription = subscription)), authentication, lazy { error("Restoring purchases needs Play") })

    @Test
    fun `no purchases end an active subscription and save the user`() {
        purchases(ProSubscriptionDto(active = true)).processPurchaseCompleted(emptyList(), null)

        assertThat(saved).hasSize(1)
        assertThat(saved.single().subscription?.active).isFalse()
    }

    @Test
    fun `no purchases leave an inactive subscription unsaved`() {
        purchases(ProSubscriptionDto(active = false)).processPurchaseCompleted(emptyList(), null)

        assertThat(saved).isEmpty()
    }

    @Test
    fun `a user without a subscription gets an inactive one saved`() {
        purchases(subscription = null).processPurchaseCompleted(emptyList(), null)

        assertThat(saved.single().subscription?.active).isFalse()
        assertThat(saved.single().subscription?.uuid).isNotNull()
    }
}
