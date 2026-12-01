package com.everlog.gradleplugins.android

import com.everlog.gradleplugins.CommonModules
import com.everlog.gradleplugins.android
import com.everlog.gradleplugins.catalogLibrary
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.ClasspathNormalizer
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.process.CommandLineArgumentProvider

class AndroidComposePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            android.buildFeatures.compose = true
            // Feature tests run screens on the JVM with Robolectric (FeatureTest in common:compose-test), which needs
            // the module's resources
            android.testOptions.unitTests.isIncludeAndroidResources = true
            if (path != CommonModules.COMPOSE_TEST) {
                dependencies {
                    // Unit tests only: on a device, AndroidJUnit4 hands tests to Robolectric whenever it's there
                    add("testImplementation", catalogLibrary("robolectric"))
                    if (path != CommonModules.COMPOSE) add("testImplementation", project(CommonModules.COMPOSE_TEST))
                }
                useOfflineRobolectric()
            }
        }
    }
}

// Robolectric downloads the Android jar it runs tests on from Maven Central while the tests run, which fails now and
// then on CI. Gradle resolves it instead, through its retries and cache, and Robolectric runs offline from that file.
private fun Project.useOfflineRobolectric() {
    val androidAll = configurations.create("robolectricAndroidAll") {
        isCanBeConsumed = false
        isTransitive = false
    }
    dependencies.add(androidAll.name, catalogLibrary("robolectric-androidAll"))
    val jarDir = androidAll.elements.map { files -> files.single().asFile.parentFile.absolutePath }
    tasks.withType(Test::class.java).configureEach {
        inputs.files(androidAll).withPropertyName("robolectricAndroidAll").withNormalizer(ClasspathNormalizer::class.java)
        jvmArgumentProviders.add(
            CommandLineArgumentProvider {
                listOf("-Drobolectric.offline=true", "-Drobolectric.dependency.dir=${jarDir.get()}")
            },
        )
    }
}
