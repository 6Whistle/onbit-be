package com.onbit.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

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
