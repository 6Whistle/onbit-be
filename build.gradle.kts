import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    base
    id("org.springframework.boot") version "4.1.0" apply false
}

allprojects {
    group = "com.onbit"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

val backendModules = subprojects.filter { project ->
    project.path.count { character -> character == ':' } == 2
}

configure(backendModules) {
    group = "com.onbit.${path.split(":")[1]}"

    apply(plugin = "java-library")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    dependencies {
        add("implementation", platform("org.springframework.boot:spring-boot-dependencies:4.1.0"))
        add("testImplementation", platform("org.springframework.boot:spring-boot-dependencies:4.1.0"))
        add("testImplementation", "org.junit.jupiter:junit-jupiter")
        add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

val verifyModuleBoundaries = tasks.register("verifyModuleBoundaries") {
    group = "verification"
    description = "Verifies allowed dependencies between backend module layers."

    doLast {
        val violations = sortedSetOf<String>()

        subprojects.forEach { source ->
            source.configurations.forEach { configuration ->
                configuration.dependencies
                    .withType(ProjectDependency::class.java)
                    .forEach { dependency ->
                        val target = dependency.path
                        val sourceLayer = source.path.split(":").getOrNull(1)
                        val targetLayer = target.split(":").getOrNull(1)

                        val forbiddenLayer = when (sourceLayer) {
                            "common" -> targetLayer in setOf("domain", "data", "infra", "boot")
                            "domain" -> targetLayer in setOf("data", "infra", "boot")
                            "data", "infra" -> targetLayer == "boot"
                            "boot" -> targetLayer == "boot"
                            else -> false
                        }

                        val forbiddenDomainContextDependency =
                            source.path.startsWith(":domain:") &&
                                target.startsWith(":domain:") &&
                                target != ":domain:shared-kernel"

                        if (forbiddenLayer || forbiddenDomainContextDependency) {
                            violations += "${source.path} -> $target (${configuration.name})"
                        }
                    }
            }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Forbidden module dependencies:\n${violations.joinToString("\n")}",
            )
        }
    }
}

tasks.named("check") {
    dependsOn(verifyModuleBoundaries)
    dependsOn(backendModules.map { module -> "${module.path}:check" })
}

tasks.named("clean") {
    dependsOn(backendModules.map { module -> "${module.path}:clean" })
}
