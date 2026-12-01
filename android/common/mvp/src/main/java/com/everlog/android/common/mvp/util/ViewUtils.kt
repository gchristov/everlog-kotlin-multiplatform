package com.everlog.android.common.mvp.util

import android.content.Context
import android.content.res.Resources
import kotlin.math.roundToInt

object ViewUtils {

    @JvmStatic
    fun dpToPx(dp: Int): Int {
        val density = Resources.getSystem().displayMetrics.density
        return (dp * density).roundToInt()
    }

    @JvmStatic
    fun getRawDimension(context: Context, dimenResId: Int): Int {
        val density = Resources.getSystem().displayMetrics.density
        return (context.resources.getDimension(dimenResId) / density).roundToInt()
    }

    @JvmStatic
    fun dpToPxFromRaw(context: Context, dimenResId: Int): Int {
        return dpToPx(getRawDimension(context, dimenResId))
    }
}
