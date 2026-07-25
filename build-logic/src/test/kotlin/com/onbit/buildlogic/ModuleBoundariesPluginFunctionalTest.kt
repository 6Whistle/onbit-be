package com.onbit.buildlogic

import java.nio.file.Files
import java.nio.file.Path
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class ModuleBoundariesPluginFunctionalTest {
    @TempDir
    lateinit var projectDir: Path

    @Test
    fun `allows boot to depend on domain and reuses configuration cache`() {
        val fixture = fixture(
            name = "allowed-boot-domain",
            sourcePath = ":boot:platform",
            targetPath = ":domain:identity",
        )

        runner(fixture, "verifyModuleBoundaries", "--configuration-cache").build()
        val second =
            runner(fixture, "verifyModuleBoundaries", "--configuration-cache").build()

        assertEquals(
            TaskOutcome.SUCCESS,
            second.task(":verifyModuleBoundaries")?.outcome,
        )
        assertTrue(second.output.contains("Reusing configuration cache."))
    }

    @Test
    fun `rejects domain to data dependency with a stable message`() {
        val fixture = fixture(
            name = "forbidden-domain-data",
            sourcePath = ":domain:identity",
            targetPath = ":data:core",
        )

        val result = runner(fixture, "verifyModuleBoundaries").buildAndFail()

        assertTrue(
            result.output.contains(
                ":domain:identity -> :data:core (implementation)",
            ),
        )
    }

    @Test
    fun `rejects direct dependencies between domain contexts`() {
        val fixture = fixture(
            name = "forbidden-domain-context",
            sourcePath = ":domain:identity",
            targetPath = ":domain:community",
        )

        val result = runner(fixture, "verifyModuleBoundaries").buildAndFail()

        assertTrue(
            result.output.contains(
                ":domain:identity -> :domain:community (implementation)",
            ),
        )
    }

    @Test
    fun `allows a domain context to depend on shared kernel`() {
        val fixture = fixture(
            name = "allowed-shared-kernel",
            sourcePath = ":domain:identity",
            targetPath = ":domain:shared-kernel",
        )

        val result = runner(fixture, "verifyModuleBoundaries").build()

        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":verifyModuleBoundaries")?.outcome,
        )
    }

    @Test
    fun `root check executes module boundary verification`() {
        val fixture = fixture(
            name = "root-check",
            sourcePath = ":boot:platform",
            targetPath = ":domain:identity",
        )

        val result = runner(fixture, "check").build()

        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":verifyModuleBoundaries")?.outcome,
        )
    }

    private fun fixture(
        name: String,
        sourcePath: String,
        targetPath: String,
    ): Path {
        val root = projectDir.resolve(name)
        write(
            root,
            "settings.gradle.kts",
            """
            rootProject.name = "fixture"
            include("$sourcePath", "$targetPath")
            """,
        )
        write(
            root,
            "build.gradle.kts",
            """
            plugins {
                base
                id("onbit.module-boundaries")
            }
            """,
        )
        write(
            root,
            "${projectDirectory(sourcePath)}/build.gradle.kts",
            """
            plugins {
                `java-library`
            }

            dependencies {
                implementation(project("$targetPath"))
            }
            """,
        )
        write(
            root,
            "${projectDirectory(targetPath)}/build.gradle.kts",
            """
            plugins {
                `java-library`
            }
            """,
        )
        return root
    }

    private fun runner(projectRoot: Path, vararg arguments: String): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectRoot.toFile())
            .withArguments(*arguments, "--stacktrace")
            .withPluginClasspath()

    private fun projectDirectory(projectPath: String): String =
        projectPath.removePrefix(":").replace(":", "/")

    private fun write(root: Path, relativePath: String, content: String) {
        val target = root.resolve(relativePath)
        Files.createDirectories(target.parent)
        Files.writeString(target, content.trimIndent())
    }
}
