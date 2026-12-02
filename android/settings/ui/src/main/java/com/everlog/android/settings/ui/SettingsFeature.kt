package com.everlog.android.settings.ui

// How Set suggestions names a goal, for Settings to show
data class SetSuggestionText(val value: String, val subtitle: String)

// The names analytics already has for the settings screens
object SettingsScreenNames {
    const val HOME = "screen_settings"
    const val HOME_V2 = "screen_settings_v2"
}
