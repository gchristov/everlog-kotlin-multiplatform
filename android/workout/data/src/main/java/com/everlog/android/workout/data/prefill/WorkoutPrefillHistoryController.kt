package com.everlog.android.workout.data.prefill

import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.getWeight
import com.everlog.android.common.data.model.set.isRepsEntered
import com.everlog.android.common.data.model.set.isRequiredRepsEntered
import com.everlog.android.common.data.model.set.isWeightEntered
import com.everlog.android.common.data.model.set.isWithoutData
import com.everlog.android.common.data.model.set.updateWeight
import timber.log.Timber

class WorkoutPrefillHistoryController: BaseWorkoutPrefillController() {

    override fun tag(): String {
        return "PrefillHistoryController"
    }

    override fun prefill(source: PrefillSource, setToPrefill: SetDto, setIndex: Int, settings: PrefillSettings) {
        // Make sure history is not empty
        val historicEntry = source.lastSession
        if (historicEntry == null) {
            Timber.tag(tag()).d("History empty. Ignoring")
            return
        }
        // Make sure we're looking at the correct set number, i.e. set 1 will prefill only from historic set 1, not set 2
        val historicSet = historicEntry.exercise?.sets?.getOrNull(setIndex) ?: return
        if (!setToPrefill.isWeightEntered() && historicSet.isWeightEntered()) {
            // Prefill weight if current set doesn't have weight AND historic set has
            printExerciseMessage(historicEntry.workout!!, historicEntry.exercise!!, setIndex, String.format("Found historic weight value: %s", buildSetInfo(historicSet, settings.weightUnit)))
            setToPrefill.updateWeight(historicSet.getWeight(settings.weightUnit), settings.weightUnit)
        }
        // Reps and time replace each other, so only fill a set that has neither, including as a template target
        if (setToPrefill.isWithoutData() && !setToPrefill.isRequiredRepsEntered() && !setToPrefill.isRequiredTimeEntered()) {
            if (historicSet.isRepsEntered()) {
                printExerciseMessage(historicEntry.workout!!, historicEntry.exercise!!, setIndex, String.format("Found historic reps value: %s", buildSetInfo(historicSet, settings.weightUnit)))
                setToPrefill.updateReps(historicSet.getReps())
            } else if (historicSet.isTimeEntered()) {
                printExerciseMessage(historicEntry.workout!!, historicEntry.exercise!!, setIndex, String.format("Found historic time value: %s", buildSetInfo(historicSet, settings.weightUnit)))
                setToPrefill.updateTimeSeconds(historicSet.getTimeSeconds())
            }
        }
    }
}
