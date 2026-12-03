package com.everlog.android.workout.log

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build


class VibrationUtils {

    companion object {

        private const val VIBRATION_DURATION = 500L

        fun vibrate(context: Context) {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator?
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(VIBRATION_DURATION, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                // Deprecated in API 26.
                v?.vibrate(VIBRATION_DURATION)
            }
        }
    }
}