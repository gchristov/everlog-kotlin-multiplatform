package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto

/**
 * The user saved on this phone when it's the one signed in, to carry on with at launch without waiting for their
 * document: offline with nothing cached, the document can't load, which would log them out. Null when it isn't
 * theirs or there's none, as the app can't run without a user.
 */
internal fun savedUserFor(signedInUid: String, saved: UserDto?): UserDto? = saved?.takeIf { it.id == signedInUid }
