plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.workoutbuilder.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    // The destinations that open its screens, which other features use
    api(projects.android.common.navigation)
    // A routine exercise holds its exercise
    api(projects.android.exercise.data)
    implementation(libs.commons.lang3)
    testImplementation(libs.gson)
}
