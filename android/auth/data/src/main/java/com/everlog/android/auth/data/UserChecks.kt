package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto

fun UserDto.getFirstName(): String? = displayName?.takeIf { it.isNotEmpty() }?.split(" ")?.first()

// A guest account, signed in without an email
fun UserDto.isAnonymous(): Boolean = email.isNullOrEmpty()

// Everyone has Pro while paid Pro is switched off. The subscription's own check is in pro:data.
@Suppress("UnusedReceiverParameter")
fun UserDto.isPro(): Boolean = true
