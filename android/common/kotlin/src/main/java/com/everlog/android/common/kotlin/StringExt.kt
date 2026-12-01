package com.everlog.android.common.kotlin

import android.os.Build
import android.text.Html
import android.text.Spanned

fun String.makeSingleLine(): String {
    return this.replace("\n"," ")
}

fun String.append(separator: String, text: String): String {
    return this + String.format("%s%s", if (this.isNotEmpty()) separator else "", text)
}