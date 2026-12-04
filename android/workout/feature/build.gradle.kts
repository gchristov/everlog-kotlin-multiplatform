plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.workout"
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(projects.android.statistics.ui)
    implementation(projects.android.workout.data)
    implementation(projects.android.exercise.data)
    implementation(projects.android.settings.data)
    implementation(projects.android.template.data)
    implementation(projects.android.common.mvp)
    implementation(projects.android.workoutBuilder.ui)
    implementation(libs.timber)
    implementation(libs.commons.lang3)
    implementation(libs.konfetti)
    implementation(libs.achievementView)
    implementation(libs.collapsingtoolbar.subtitle)
    // The old exercise groups editor and its XML dialogs
    implementation(libs.rxbinding)
    implementation(libs.materialnumberpicker)
    implementation(libs.taptargetview)
    implementation(libs.scrollingpagerindicator)
    // The ongoing workout's saved JSON, which the tests read back as the app does
    testImplementation(libs.gson)
    testImplementation(projects.android.workout.testFixtures)
    testImplementation(projects.android.settings.testFixtures)
}
