plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.reminder"
}

dependencies {
    implementation(projects.android.reminder.data)
    implementation(projects.android.common.remoteconfig)
    implementation(libs.timber)
}
