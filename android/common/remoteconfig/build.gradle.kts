plugins {
    alias(libs.plugins.everlog.android.module)
}

android {
    namespace = "com.everlog.android.common.remoteconfig"
}

dependencies {
    implementation(libs.androidx.localbroadcastmanager)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)
    implementation(libs.gson)
    implementation(libs.timber)
    implementation(projects.android.common.analytics)
    implementation(projects.android.common.persistence)
}
