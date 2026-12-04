plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.plan.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    testImplementation(projects.android.plan.testFixtures)
    implementation(projects.android.common.analytics)
    implementation(projects.android.auth.data)
    implementation(projects.android.datasync)
    // A plan's days hold their templates
    api(projects.android.template.data)
    // A finished workout moves the ongoing plan on
    implementation(projects.android.workout.data)
    implementation(projects.android.common.persistence)
    implementation(libs.androidx.localbroadcastmanager)
    implementation(libs.commons.lang3)
    implementation(libs.gson)
    implementation(libs.rxandroid)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.retrofit.rxjava)
    implementation(libs.okhttp.logging)
    implementation(libs.timber)
}
