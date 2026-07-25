import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

object ModuleBoundaryPolicy {
    fun isForbidden(sourcePath: String, targetPath: String): Boolean {
        val sourceLayer = layerOf(sourcePath)
        val targetLayer = layerOf(targetPath)

        val forbiddenLayer = when (sourceLayer) {
            "common" -> targetLayer in setOf("domain", "data", "infra", "boot")
            "domain" -> targetLayer in setOf("data", "infra", "boot")
            "data", "infra" -> targetLayer == "boot"
            "boot" -> targetLayer == "boot"
            else -> false
        }

        val forbiddenDomainContextDependency =
            sourceLayer == "domain" &&
                targetLayer == "domain" &&
                targetPath != ":domain:shared-kernel"

        return forbiddenLayer || forbiddenDomainContextDependency
    }

    private fun layerOf(projectPath: String): String? =
        projectPath.split(":").getOrNull(1)
}

abstract class VerifyModuleBoundariesTask : DefaultTask() {
    @get:Input
    abstract val projectDependencies: ListProperty<String>

    init {
        projectDependencies.convention(emptyList())
    }

    @TaskAction
    fun verify() {
        val violations = projectDependencies.get()
            .mapNotNull { encoded ->
                val (sourcePath, targetPath, configurationName) =
                    encoded.split("|", limit = 3)

                if (ModuleBoundaryPolicy.isForbidden(sourcePath, targetPath)) {
                    "$sourcePath -> $targetPath ($configurationName)"
                } else {
                    null
                }
            }
            .toSortedSet()

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Forbidden module dependencies:\n${violations.joinToString("\n")}",
            )
        }
    }
}

val verifyModuleBoundaries = tasks.register<VerifyModuleBoundariesTask>(
    "verifyModuleBoundaries",
) {
    group = "verification"
    description = "Verifies allowed dependencies between backend module layers."
}

rootProject.allprojects.forEach { source ->
    source.configurations.configureEach {
        val configurationName = name
        dependencies
            .withType(ProjectDependency::class.java)
            .configureEach {
                val targetPath = path
                verifyModuleBoundaries.configure {
                    projectDependencies.add(
                        "${source.path}|$targetPath|$configurationName",
                    )
                }
            }
    }
}

tasks.named("check") {
    dependsOn(verifyModuleBoundaries)
}
