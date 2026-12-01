plugins {
    alias(libs.plugins.everlog.android.module)
}

android {
    namespace = "com.everlog.android.common.navigation"
}

dependencies {
    implementation(libs.androidx.annotation)
}
