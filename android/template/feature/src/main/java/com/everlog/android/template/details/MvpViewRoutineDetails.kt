package com.everlog.android.template.details

import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.template.data.model.RoutineDto
import rx.Observable

interface MvpViewRoutineDetails : BaseActivityMvpView {

    fun onClickEdit(): Observable<Void>

    fun onClickDelete(): Observable<Void>

    fun onClickPerform(): Observable<Void>

    fun getItemToEdit(): RoutineDto

    fun loadItemDetails(routine: RoutineDto)

    fun toggleEmptyViewVisible(visible: Boolean)
}