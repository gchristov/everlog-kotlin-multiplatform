plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.workout.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    // The destinations that open its screens, which other features use
    api(projects.android.common.navigation)
    implementation(projects.android.datasync)
    implementation(projects.android.auth.data)
    implementation(projects.android.settings.data)
    // A workout holds the template it was started from
    api(projects.android.template.data)
    implementation(projects.android.workoutBuilder.data)
    implementation(projects.android.common.persistence)
    implementation(libs.commons.lang3)
    implementation(libs.gson)
    implementation(libs.rxandroid)
    implementation(libs.timber)
    testImplementation(projects.android.workout.testFixtures)
    testImplementation(projects.android.settings.testFixtures)
}
