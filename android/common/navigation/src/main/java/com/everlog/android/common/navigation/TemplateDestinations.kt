package com.everlog.android.common.navigation

import android.content.Intent
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.set.SetType

data class TemplateDetails(val routine: RoutineDto, val viewOnly: Boolean) : Destination

// The template editor for [routine], or for a new template when null. Hands back the saved template.
data class TemplateEditor(
    val routine: RoutineDto? = null,
    // Off when the screen that opened it decides what comes next
    val showDetailsOnSuccess: Boolean = true,
) : ResultDestination<RoutineDto> {
    override val screenResult get() = Companion

    companion object : ScreenResult<RoutineDto> {
        override val requestCode = 6

        override fun read(data: Intent?): RoutineDto? = data.serializable(NavigationExtras.ROUTINE)
    }
}

data object TemplatePicker : ResultDestination<RoutineDto>, ScreenResult<RoutineDto> {
    override val screenResult get() = this

    override val requestCode = 2

    override fun read(data: Intent?): RoutineDto? = data.serializable(NavigationExtras.ROUTINE)
}

// The set type for [exerciseCount] exercises: some types need more than one
data class SetTypePicker(val exerciseCount: Int) : ResultDestination<SetType> {
    override val screenResult get() = Companion

    companion object : ScreenResult<SetType> {
        override val requestCode = 3

        override fun read(data: Intent?): SetType? = data.serializable(NavigationExtras.SET_TYPE)
    }
}
