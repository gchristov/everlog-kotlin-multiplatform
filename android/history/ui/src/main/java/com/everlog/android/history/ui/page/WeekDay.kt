package com.everlog.android.history.ui.page

import org.threeten.bp.LocalDate
import java.io.Serializable

internal data class WeekDay (

        var day: String? = null,
        var date: LocalDate,
        var active: Boolean? = false

) : Serializable