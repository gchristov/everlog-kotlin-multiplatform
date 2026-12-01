plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.showcase"
}

dependencies {
    // The timeline examples use dates
    implementation(libs.threetenabp)
}
