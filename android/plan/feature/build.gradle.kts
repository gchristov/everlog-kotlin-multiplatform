plugins {
    alias(libs.plugins.everlog.android.feature)
}

android {
    namespace = "com.everlog.android.plan"
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(projects.android.plan.data)
    // Picks and shows templates for the plan's days
    implementation(projects.android.template.data)
    implementation(projects.android.plan.ui)
    implementation(projects.android.auth.data)
    implementation(projects.android.common.mvp)
    implementation(libs.commons.lang3)
    implementation(libs.rxbinding)
    implementation(libs.timber)
    implementation(libs.aspect)
    implementation(libs.collapsingtoolbar.subtitle)
    implementation(libs.scrollingpagerindicator)
}
