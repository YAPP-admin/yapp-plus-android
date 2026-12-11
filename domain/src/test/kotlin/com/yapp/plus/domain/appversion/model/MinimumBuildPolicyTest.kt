package com.yapp.plus.domain.appversion.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MinimumBuildPolicyTest {
    @Test
    fun comparesIntegerBuildsAndTreatsZeroAsDisabled() {
        assertTrue(MinimumBuildPolicy(9).requiresUpdate(8))
        assertFalse(MinimumBuildPolicy(8).requiresUpdate(8))
        assertFalse(MinimumBuildPolicy(7).requiresUpdate(8))
        assertFalse(MinimumBuildPolicy(0).requiresUpdate(8))
        assertTrue(MinimumBuildPolicy(Long.MAX_VALUE).requiresUpdate(Int.MAX_VALUE.toLong()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeMinimumBuilds() {
        MinimumBuildPolicy(-1)
    }
}
