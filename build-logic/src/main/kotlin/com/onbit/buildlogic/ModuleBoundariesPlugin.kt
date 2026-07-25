package com.onbit.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.register

class ModuleBoundariesPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            require(this == rootProject) {
                "onbit.module-boundaries must be applied to the root project"
            }

            val verify = tasks.register<VerifyModuleBoundariesTask>(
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
                            verify.configure {
                                projectDependencies.add(
                                    "${source.path}|$targetPath|$configurationName",
                                )
                            }
                        }
                }
            }

            tasks.named("check") {
                dependsOn(verify)
            }
        }
    }
}
