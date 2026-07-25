package com.onbit.buildlogic

internal object ModuleBoundaryPolicy {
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
