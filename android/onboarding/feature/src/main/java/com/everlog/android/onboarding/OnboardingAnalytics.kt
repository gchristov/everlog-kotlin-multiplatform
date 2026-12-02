package com.everlog.android.onboarding

// The values the onboarding's analytics events carry
object OnboardingAnalyticsValues {
    // Onboarding steps, besides the questions, which are their question's id (e.g. units, days)
    const val STEP_WELCOME = "welcome"
    const val STEP_BUILDING = "building"
    const val STEP_REVEAL = "reveal"
    const val STEP_SAVING = "saving"

    // The reveal's buttons, as its step's completed value
    const val REVEAL_LOOKS_GOOD = "looks_good"
    const val REVEAL_BUILD_OWN = "build_own"

    // How the onboarding ended: the starter templates saved, the user's own template saved, or
    // skipped (Skip setup, or Skip after building or saving failed)
    const val OUTCOME_STARTER_TEMPLATES = "starter_templates"
    const val OUTCOME_OWN_TEMPLATE = "own_template"
    const val OUTCOME_SKIPPED = "skipped"
}

// The names analytics already has for the onboarding's screens
object OnboardingScreenNames {
    const val WELCOME = "screen_onboarding_welcome"
    const val QUESTIONS = "screen_onboarding_questions"
    const val BUILDING = "screen_onboarding_building"
    const val REVEAL = "screen_onboarding_reveal"
    const val SAVING = "screen_onboarding_saving"
}

internal val OnboardingStep.screenName: String
    get() = when (this) {
        OnboardingStep.Welcome -> OnboardingScreenNames.WELCOME
        OnboardingStep.Questions -> OnboardingScreenNames.QUESTIONS
        OnboardingStep.Building -> OnboardingScreenNames.BUILDING
        OnboardingStep.Reveal -> OnboardingScreenNames.REVEAL
        OnboardingStep.Saving -> OnboardingScreenNames.SAVING
    }
