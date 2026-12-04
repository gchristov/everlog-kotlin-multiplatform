plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.home"
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Play's in-app updates
    implementation(libs.play.app.update)
    implementation(libs.androidx.localbroadcastmanager)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(projects.android.home.data)
    implementation(projects.android.exercise.data)
    implementation(projects.android.template.data)
    implementation(projects.android.history.ui)
    implementation(projects.android.statistics.ui)
    implementation(projects.android.plan.data)
    implementation(projects.android.plan.ui)
    implementation(projects.android.reminder.data)
    implementation(projects.android.auth.data)
    implementation(projects.android.settings.data)
    implementation(projects.android.settings.ui)
    implementation(projects.android.workout.data)
    implementation(projects.android.workoutBuilder.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.rxbinding)
    implementation(libs.timber)
    implementation(libs.circular.progress.view) {
        isTransitive = false
    }
    implementation(libs.maskable.layout) {
        isTransitive = false
    }
    testImplementation(projects.android.exercise.testFixtures)
    testImplementation(projects.android.settings.testFixtures)
    testImplementation(projects.android.workout.testFixtures)
    testImplementation(projects.android.plan.testFixtures)
}
