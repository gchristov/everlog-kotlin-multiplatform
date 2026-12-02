plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.statistics.ui"
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.localbroadcastmanager)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(projects.android.statistics.data)
    implementation(projects.android.settings.data)
    implementation(projects.android.workout.data)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.mpandroidchart)
    testImplementation(projects.android.settings.testFixtures)
    testImplementation(projects.android.workout.testFixtures)
    implementation(libs.rxbinding)
    implementation(libs.rotate.layout)
}
