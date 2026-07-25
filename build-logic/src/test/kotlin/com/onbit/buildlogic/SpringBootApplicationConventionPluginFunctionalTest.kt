package com.onbit.buildlogic

import java.nio.file.Files
import java.nio.file.Path
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class SpringBootApplicationConventionPluginFunctionalTest {
    @TempDir
    lateinit var projectDir: Path

    @Test
    fun `composes Java and Spring Boot conventions`() {
        write(
            "settings.gradle.kts",
            """
            rootProject.name = "fixture"
            include(":boot:platform")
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
            "boot/platform/build.gradle.kts",
            """
            plugins {
                id("onbit.spring-boot-application")
            }

            tasks.register("verifyBootConvention") {
                doLast {
                    check(project.group == "com.onbit.boot")
                    check(project.plugins.hasPlugin("java-library"))
                    check(project.plugins.hasPlugin("org.springframework.boot"))
                    check(project.tasks.findByName("bootJar") != null)
                    check(project.tasks.findByName("bootRun") != null)
                }
            }
            """,
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .withArguments(":boot:platform:verifyBootConvention", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":boot:platform:verifyBootConvention")?.outcome,
        )
    }

    private fun write(relativePath: String, content: String) {
        val target = projectDir.resolve(relativePath)
        Files.createDirectories(target.parent)
        Files.writeString(target, content.trimIndent())
    }
}
