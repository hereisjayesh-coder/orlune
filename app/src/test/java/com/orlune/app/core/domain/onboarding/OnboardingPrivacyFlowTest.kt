package com.orlune.app.core.domain.onboarding

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingPrivacyFlowTest {
    @Test fun `denied usage access bypasses app setup`() {
        assertFalse(OnboardingPrivacyFlow.canConfigureApps(false, false))
    }
    @Test fun `explicit skip remains effective if permission changes`() {
        assertFalse(OnboardingPrivacyFlow.canConfigureApps(true, true))
    }
    @Test fun `revocation blocks previously enabled setup`() {
        assertTrue(OnboardingPrivacyFlow.canConfigureApps(true, false))
        assertFalse(OnboardingPrivacyFlow.canConfigureApps(false, false))
    }
    @Test fun `denied and skipped cannot configure apps`() {
        assertFalse(OnboardingPrivacyFlow.canConfigureApps(false, true))
    }
}
