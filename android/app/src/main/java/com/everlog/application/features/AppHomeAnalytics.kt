package com.everlog.application.features

import com.everlog.android.home.HomeScreenNames
import com.everlog.android.home.HomeAnalytics
import com.everlog.managers.analytics.AnalyticsConstants
import com.everlog.managers.analytics.AnalyticsManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHomeAnalytics : HomeAnalytics {
    private val analytics = AnalyticsManager.manager

    override fun homeViewed() = analytics.screenName(HomeScreenNames.HOME)

    override fun weekTabViewed() = analytics.screenName(HomeScreenNames.WEEK_V2)

    override fun workoutsTabViewed() = analytics.screenName(HomeScreenNames.WORKOUTS_V2)

    override fun activityTabViewed() = analytics.screenName(HomeScreenNames.ACTIVITY)

    override fun planDayCompleted() = analytics.planDayComplete()

    override fun planCompleted() = analytics.planCompleted()

    override fun notificationShown(title: String?) = analytics.notificationHomeShown(title)

    override fun notificationDismissed(title: String?) = analytics.notificationHomeDismissed(title)

    override fun notificationTapped(title: String?) = analytics.notificationHomeTapped(title)

    override fun workoutsCardShown(kind: String) = analytics.workoutsCardShown(kind)

    override fun workoutsTabStarted(from: String, card: String?, suggested: Boolean) = analytics.workoutsTabStarted(from, card, suggested)

    override fun startWorkoutTapped(fromEmptyWeek: Boolean) =
        if (fromEmptyWeek) analytics.homeAddWeekEmptyStateTapped() else analytics.homeAddFabTapped()

    override fun workoutResumedOnLaunch(setsCompleted: Int) =
        analytics.workoutResumed(AnalyticsConstants.WORKOUT_RESUMED_SOURCE_LAUNCH, setsCompleted)

    override fun ongoingWorkoutPromptShown(setsCompleted: Int) =
        analytics.workoutDiscardPromptShown(AnalyticsConstants.DISCARD_PROMPT_SOURCE_HOME, setsCompleted)

    override fun ongoingWorkoutPromptCancelled() = analytics.workoutDiscardPromptCancelled(AnalyticsConstants.DISCARD_PROMPT_SOURCE_HOME)

    override fun ongoingWorkoutDiscarded() = analytics.workoutStopped()
}
