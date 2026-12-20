package com.cozybitsksr.peechekasach

import org.junit.Assert.assertEquals
import org.junit.Test

class Phase1SmokeTest {
    @Test
    fun packageNamespace_matchesSpec() {
        assertEquals("com.cozybitsksr.peechekasach", BuildConfig.APPLICATION_ID)
    }
}
