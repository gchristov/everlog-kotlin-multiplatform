package com.everlog.android.template.perform

import android.text.Html
import android.text.Spanned

internal fun String.fromHtml(): Spanned = Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY)
