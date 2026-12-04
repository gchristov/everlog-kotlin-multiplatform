plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.reminder.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(projects.android.workout.data)
    testImplementation(projects.android.auth.testFixtures)
    // Whether someone is signed in
    implementation(projects.android.auth.data)
    implementation(projects.android.common.analytics)
    implementation(projects.android.common.persistence)
    implementation(projects.android.common.remoteconfig)
    implementation(libs.timber)
}
