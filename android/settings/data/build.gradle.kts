plugins {
    alias(libs.plugins.everlog.android.data)
}

android {
    namespace = "com.everlog.android.settings.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    testImplementation(projects.android.settings.testFixtures)
    implementation(projects.android.auth.data)
    api(projects.android.common.persistence)
}
