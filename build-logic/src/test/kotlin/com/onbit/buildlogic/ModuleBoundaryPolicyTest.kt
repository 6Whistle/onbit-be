package com.onbit.buildlogic

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ModuleBoundaryPolicyTest {
    @Test
    fun `allows boot to depend on domain`() {
        assertFalse(
            ModuleBoundaryPolicy.isForbidden(
                ":boot:platform",
                ":domain:identity",
            ),
        )
    }

    @Test
    fun `forbids domain to depend on data`() {
        assertTrue(
            ModuleBoundaryPolicy.isForbidden(
                ":domain:identity",
                ":data:platform-data",
            ),
        )
    }

    @Test
    fun `forbids direct dependencies between domain contexts`() {
        assertTrue(
            ModuleBoundaryPolicy.isForbidden(
                ":domain:identity",
                ":domain:community",
            ),
        )
    }

    @Test
    fun `allows domain to depend on shared kernel`() {
        assertFalse(
            ModuleBoundaryPolicy.isForbidden(
                ":domain:identity",
                ":domain:shared-kernel",
            ),
        )
    }

    @Test
    fun `forbids common to depend on infra`() {
        assertTrue(
            ModuleBoundaryPolicy.isForbidden(
                ":common:core",
                ":infra:redis",
            ),
        )
    }

    @Test
    fun `forbids boot modules to depend on each other`() {
        assertTrue(
            ModuleBoundaryPolicy.isForbidden(
                ":boot:platform",
                ":boot:streaming",
            ),
        )
    }
}
