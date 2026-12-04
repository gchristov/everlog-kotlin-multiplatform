# Gson reads the reminder's schedule from Remote Config by reflection, so R8 mustn't rename or strip it
-keep class com.everlog.android.reminder.data.model.** { *; }
