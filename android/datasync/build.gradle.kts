plugins {
    alias(libs.plugins.everlog.android.module)
}

android {
    namespace = "com.everlog.android.datasync"
}

dependencies {
    implementation(projects.android.common.remoteconfig)
    implementation(projects.android.common.analytics)
    api(projects.android.common.kotlin)
    api(projects.android.common.firebase)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.timber)
}
