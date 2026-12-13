package com.orlune.app.core.domain.onboarding

/** A denied permission never implies consent to enumerate installed applications. */
object OnboardingPrivacyFlow {
    fun canConfigureApps(usageAccessGranted: Boolean, setupSkipped: Boolean): Boolean =
        usageAccessGranted && !setupSkipped
}
