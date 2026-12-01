package com.everlog.android.common.navigation

import androidx.annotation.StringRes

data object Home : CommonDestination

data class Terms(val title: String) : CommonDestination

data class PrivacyPolicy(val title: String) : CommonDestination

data object PlayStoreListing : CommonDestination

// [url] in the browser
data class WebLink(val url: String) : CommonDestination

// The system share sheet with a link to the app
data object ShareApp : CommonDestination

// Explains a missing permission, with a way to the app's system settings
data class AppSettingsPrompt(@param:StringRes val rationale: Int) : CommonDestination

// Where weight suggestions are set
data object SetSuggestions : CommonDestination
