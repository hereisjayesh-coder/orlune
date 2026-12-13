package com.orlune.app.feature.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingPrivacyNavigationTest {
    @Test fun `skipped setup never renders picker or permission detours`() {
        listOf(OnboardingDestination.Overlay, OnboardingDestination.FocusNotification,
            OnboardingDestination.PickApps, OnboardingDestination.DailyLimit).forEach {
            assertEquals(OnboardingDestination.Finish, privacySafeOnboardingDestination(it, false))
        }
    }
    @Test fun `optional configured flow remains reachable`() {
        assertEquals(OnboardingDestination.PickApps,
            privacySafeOnboardingDestination(OnboardingDestination.PickApps, true))
    }
    @Test fun `privacy information and completion remain available`() {
        listOf(OnboardingDestination.Privacy, OnboardingDestination.LegalCenter,
            OnboardingDestination.UsageAccess, OnboardingDestination.Finish).forEach {
            assertEquals(it, privacySafeOnboardingDestination(it, false))
        }
    }
}
