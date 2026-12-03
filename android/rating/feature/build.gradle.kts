plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.rating"
}

dependencies {
    implementation(projects.android.rating.data)
    // The debug builds' toast
    implementation(projects.android.common.mvp)
    implementation(libs.play.review)
    implementation(libs.timber)
}
