plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.onboarding"
}

dependencies {
    implementation(projects.android.onboarding.data)
    implementation(projects.android.settings.data)
    implementation(projects.android.template.data)
    implementation(libs.lottie.compose)
    implementation(libs.coil.compose)
    implementation(libs.timber)
    // Tells open screens a setting changed
    implementation(libs.androidx.localbroadcastmanager)
    testImplementation(projects.android.exercise.testFixtures)
    testImplementation(projects.android.template.testFixtures)
    testImplementation(projects.android.onboarding.testFixtures)
}
