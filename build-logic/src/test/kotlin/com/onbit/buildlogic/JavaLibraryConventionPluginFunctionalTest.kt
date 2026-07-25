package com.onbit.buildlogic

import java.nio.file.Files
import java.nio.file.Path
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class JavaLibraryConventionPluginFunctionalTest {
    @TempDir
    lateinit var projectDir: Path

    @Test
    fun `applies Java policy to a leaf module`() {
        write(
            "settings.gradle.kts",
            """
            rootProject.name = "fixture"
            include(":domain:identity")
            """,
        )
        write(
            "gradle/libs.versions.toml",
            """
            [versions]
            java = "25"
            spring-boot = "4.1.0"

            [libraries]
            spring-boot-bom = { module = "org.springframework.boot:spring-boot-dependencies", version.ref = "spring-boot" }
            junit-jupiter = { module = "org.junit.jupiter:junit-jupiter" }
            junit-platform-launcher = { module = "org.junit.platform:junit-platform-launcher" }
            """,
        )
        write(
            "domain/identity/build.gradle.kts",
            """
            import org.gradle.api.plugins.JavaPluginExtension

            plugins {
                id("onbit.java-library")
            }

            tasks.register("verifyConvention") {
                doLast {
                    val java = project.extensions.getByType(JavaPluginExtension::class.java)
                    check(project.group == "com.onbit.domain")
                    check(project.version == "0.0.1-SNAPSHOT")
                    check(java.toolchain.languageVersion.get().asInt() == 25)
                    check(
                        project.configurations["testImplementation"].dependencies.any {
                            it.group == "org.junit.jupiter" && it.name == "junit-jupiter"
                        },
                    )
                }
            }
            """,
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .withArguments(":domain:identity:verifyConvention", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":domain:identity:verifyConvention")?.outcome,
        )
    }

    private fun write(relativePath: String, content: String) {
        val target = projectDir.resolve(relativePath)
        Files.createDirectories(target.parent)
        Files.writeString(target, content.trimIndent())
    }
}
