plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.rating.data"
}

dependencies {
    implementation(projects.android.auth.data)
    // The prompt's progress is kept with the app's other preferences
    implementation(projects.android.common.persistence)
}
