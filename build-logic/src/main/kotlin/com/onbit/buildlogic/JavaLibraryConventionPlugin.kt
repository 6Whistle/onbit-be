package com.onbit.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.mavenCentral
import org.gradle.kotlin.dsl.withType

class JavaLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("java-library")

        val pathSegments = path.split(":").filter(String::isNotBlank)
        require(pathSegments.size == 2) {
            "onbit.java-library must be applied to a leaf backend module: $path"
        }

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val javaVersion = libs.findVersion("java").get().requiredVersion.toInt()

        group = "com.onbit.${pathSegments.first()}"
        version = "0.0.1-SNAPSHOT"

        repositories.mavenCentral()

        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
        }

        dependencies.add(
            "implementation",
            dependencies.platform(libs.findLibrary("spring-boot-bom").get()),
        )
        dependencies.add(
            "testImplementation",
            dependencies.platform(libs.findLibrary("spring-boot-bom").get()),
        )
        dependencies.add(
            "testImplementation",
            libs.findLibrary("junit-jupiter").get(),
        )
        dependencies.add(
            "testRuntimeOnly",
            libs.findLibrary("junit-platform-launcher").get(),
        )

        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
    }
}
