package com.everlog.ui.share

import com.everlog.android.common.design.R as DesignR
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.TextView
import com.everlog.R
import com.everlog.android.common.kotlin.R as KotlinR
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.common.kotlin.format.StatsFormatUtils
import com.everlog.android.common.kotlin.format.weightUnitAbbreviation
import com.everlog.android.common.mvp.dialog.ToastBuilder
import com.everlog.android.common.mvp.util.ViewUtils
import com.everlog.android.workout.data.getDurationMillis
import com.everlog.android.workout.data.getTotalExercises
import com.everlog.android.workout.data.getTotalSets
import com.everlog.android.workout.data.getTotalWeight
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.ui.share.ImageShare
import timber.log.Timber

private const val TAG = "WorkoutShare"
private const val SHARE_WORKOUT_TEXT = "I have just completed a workout with Everlog!\n\nGet the app here - %s"
private const val URL_PLAY_STORE = "https://play.google.com/store/apps/details?id=com.everlog"

// Shares an image of [workout]'s stats through the system share sheet
fun shareWorkout(activity: Activity, workout: WorkoutDto, weightUnit: WeightUnit) {
    val size = ViewUtils.dpToPxFromRaw(activity, DesignR.dimen.share_workout_size)
    val view = View.inflate(activity, R.layout.view_share_workout, null)
    view.findViewById<TextView>(R.id.nameField).text = workout.getName()
    view.findViewById<TextView>(R.id.setsField).text = StatsFormatUtils.formatNumberStatsLabel(workout.getTotalSets())
    view.findViewById<TextView>(R.id.weightField).text =
        "${StatsFormatUtils.formatWeightStatsLabel(workout.getTotalWeight(weightUnit))} ${weightUnitAbbreviation(weightUnit)}"
    view.findViewById<TextView>(R.id.timeField).text =
        "${StatsFormatUtils.formatTimeStatsLabel(workout.getDurationMillis())} ${activity.getString(KotlinR.string.hour)}"
    view.findViewById<TextView>(R.id.exercisesField).text = workout.getTotalExercises().toString()
    view.measure(
        View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
    )
    view.layout(0, 0, view.measuredWidth, view.measuredHeight)
    val bitmap = Bitmap.createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(bitmap))
    ImageShare
        .withActivity(activity)
        .withBitmap(bitmap)
        .withCaption(SHARE_WORKOUT_TEXT.format(URL_PLAY_STORE))
        .withShareErrorListener { throwable ->
            Timber.tag(TAG).e(throwable)
            ToastBuilder.showToast(activity, "Couldn't share workout: " + throwable.message)
        }
        .share()
}
