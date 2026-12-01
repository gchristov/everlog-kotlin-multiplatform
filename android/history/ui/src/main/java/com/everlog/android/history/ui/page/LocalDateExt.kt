package com.everlog.android.history.ui.page

import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate

internal fun LocalDate.toJava(): java.time.LocalDate {
    return java.time.LocalDate.ofEpochDay(this.toEpochDay())
}

internal fun java.time.LocalDate.fromJava(): LocalDate {
    return LocalDate.ofEpochDay(this.toEpochDay())
}

internal fun DayOfWeek.toJava(): java.time.DayOfWeek {
    return java.time.DayOfWeek.of(this.value)
}