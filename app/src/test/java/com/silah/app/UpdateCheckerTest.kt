package com.silah.app

import org.junit.Assert.*
import org.junit.Test

class UpdateCheckerTest {
    @Test fun comparesVersionsNumerically() {
        assertTrue(UpdateChecker.newer("v0.10.0","0.9.9"))
        assertTrue(UpdateChecker.newer("1.0.0","0.99.9"))
        assertFalse(UpdateChecker.newer("v0.7.0","0.7.0"))
        assertFalse(UpdateChecker.newer("v0.6.9","0.7.0"))
        assertFalse(UpdateChecker.newer("invalid","0.7.0"))
        assertFalse(UpdateChecker.newer("v0.8.0-rc1","0.7.0"))
    }
}
