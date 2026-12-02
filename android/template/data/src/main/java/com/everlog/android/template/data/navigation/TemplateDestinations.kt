package com.everlog.android.template.data.navigation

import android.content.Intent
import com.everlog.android.common.navigation.Destination
import com.everlog.android.common.navigation.NavigationExtras
import com.everlog.android.common.navigation.ResultDestination
import com.everlog.android.common.navigation.ScreenResult
import com.everlog.android.common.navigation.serializable
import com.everlog.android.template.data.model.RoutineDto

// The template screens other features open
sealed interface TemplateDestination : Destination

data class TemplateDetails(val routine: RoutineDto, val viewOnly: Boolean) : TemplateDestination

// The template editor for [routine], or for a new template when null. Hands back the saved template.
data class TemplateEditor(
    val routine: RoutineDto? = null,
    // Off when the screen that opened it decides what comes next
    val showDetailsOnSuccess: Boolean = true,
) : ResultDestination<RoutineDto>, TemplateDestination {
    override val screenResult get() = Companion

    companion object : ScreenResult<RoutineDto> {
        override val requestCode = 6

        override fun read(data: Intent?): RoutineDto? = data.serializable(NavigationExtras.ROUTINE)
    }
}

data object TemplatePicker : ResultDestination<RoutineDto>, ScreenResult<RoutineDto>, TemplateDestination {
    override val screenResult get() = this

    override val requestCode = 2

    override fun read(data: Intent?): RoutineDto? = data.serializable(NavigationExtras.ROUTINE)
}
