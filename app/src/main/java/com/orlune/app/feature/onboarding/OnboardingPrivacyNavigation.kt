package com.orlune.app.feature.onboarding

internal fun privacySafeOnboardingDestination(
    requested: OnboardingDestination,
    canConfigureApps: Boolean
): OnboardingDestination = if (!canConfigureApps && requested in listOf(
        OnboardingDestination.Overlay, OnboardingDestination.FocusNotification,
        OnboardingDestination.PickApps, OnboardingDestination.DailyLimit
    )) OnboardingDestination.Finish else requested
