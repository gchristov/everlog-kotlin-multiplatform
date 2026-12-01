plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.workoutbuilder.data"
}

dependencies {
    // The destinations that open its screens, which other features use
    api(projects.android.common.navigation)
    implementation(libs.commons.lang3)
    testImplementation(libs.gson)
}
