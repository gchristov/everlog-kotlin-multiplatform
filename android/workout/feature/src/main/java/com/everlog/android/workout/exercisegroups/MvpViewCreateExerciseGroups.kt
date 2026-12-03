package com.everlog.android.workout.exercisegroups

import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workout.dialog.AppDialogs.DurationPickerDialogType
import com.everlog.android.workout.exercisegroups.tips.ExerciseGroupsOnboardingController
import rx.Observable

interface MvpViewCreateExerciseGroups : BaseActivityMvpView {

    fun onClickSave(): Observable<Void>

    fun onClickAdd(): Observable<Void>

    fun onClickSelectionCancel(): Observable<Void>

    fun onClickSelectionInfo(): Observable<Void>

    fun onClickSelectionLink(): Observable<Void>

    fun onClickSelectionDelete(): Observable<Void>

    fun getOnboardingController(): ExerciseGroupsOnboardingController<*>?

    fun getItemsToEdit(): List<ExerciseGroupDto>?

    fun showPickerDuration(value: Int, type: DurationPickerDialogType): Observable<Int>

    fun toggleContextToolbar(visible: Boolean, selectedCount: Int)

    fun scrollToBottom()
}