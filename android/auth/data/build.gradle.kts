plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.auth.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(libs.timber)
    implementation(libs.play.services.auth)
    implementation(libs.androidx.localbroadcastmanager)
    api(libs.firebase.auth)
    // UserDto holds the Pro subscription
    api(projects.android.pro.data)
    // LocalUserManager is a PreferencesManager
    api(projects.android.common.persistence)
    implementation(libs.gson)
    // Credits analytics events and error reports to the signed-in user
    implementation(projects.android.common.analytics)
    implementation(projects.android.common.logging)
}
