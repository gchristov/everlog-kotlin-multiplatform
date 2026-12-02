plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.statistics.data"
}

dependencies {
    implementation(projects.android.common.persistence)
    implementation(projects.android.workout.data)
    testImplementation(projects.android.workout.testFixtures)
}
