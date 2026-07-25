package com.onbit.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

class SpringBootApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("onbit.java-library")
        pluginManager.apply("org.springframework.boot")
    }
}
