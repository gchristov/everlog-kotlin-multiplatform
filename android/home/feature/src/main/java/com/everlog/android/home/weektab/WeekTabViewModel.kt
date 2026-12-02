package com.everlog.android.home.weektab

import com.everlog.android.workout.data.domain.Workout
import com.everlog.android.common.kotlin.Load
import com.everlog.android.common.mvvm.CommonViewModel
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.home.HomeScreenNames
import com.everlog.android.home.HomeConfig
import com.everlog.android.home.data.HomeNotificationTap
import com.everlog.android.home.data.HomeNotifications
import com.everlog.android.home.data.model.HomeNotification
import com.everlog.android.home.data.tap
import com.everlog.android.home.data.week.weekStats
import com.everlog.android.plan.data.PlanNextStep
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.plan.data.currentWeek
import com.everlog.android.plan.data.getProgress
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.nextStep
import com.everlog.android.plan.data.withNextDaySkipped
import com.everlog.android.plan.data.withNextRestDayDone
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.workout.data.WorkoutRepository
import kotlinx.coroutines.CoroutineDispatcher
import org.threeten.bp.LocalDate

/**
 * Home's Week tab: the user's current week (its days, their weekly goal and the week's numbers) from the workouts
 * DataSync keeps, or the plan they're following in its place, and the banner Remote Config sets. Settings, the date,
 * the plan and the banner are read again on [refresh], when the tab shows or they change.
 */
class WeekTabViewModel(
    dispatcher: CoroutineDispatcher,
    workouts: WorkoutRepository,
    private val settings: UserSettings,
    private val planProgress: PlanProgress,
    private val notifications: HomeNotifications,
    private val config: HomeConfig,
    private val analytics: Analytics,
    private val today: () -> LocalDate,
) : CommonViewModel<WeekTabState>(dispatcher, initialState(settings, today())) {

    private var recent: List<Workout> = emptyList()
    private var notification: HomeNotification? = null
    private var shownBannerId: String? = null

    init {
        refreshPlan()
        refreshBanner()
        launchCoroutine {
            workouts.recentWorkouts(RecentMonths).collect { load ->
                when (load) {
                    is Load.Ready -> showWeek(load.value)
                    // Offline before the workouts ever synced: an empty week, as there's nothing to count
                    is Load.Unavailable -> showWeek(emptyList())
                    Load.Loading -> Unit
                }
            }
        }
    }

    fun onShown() {
        refresh()
        analytics.screenViewed(HomeScreenNames.WEEK_V2)
    }

    fun refresh() {
        setState { withWeek(recent) }
        refreshPlan()
        refreshBanner()
    }

    fun onSkipDay() {
        setState { copy(prompt = WeekTabPrompt.SkipDay) }
    }

    fun onSkipDayConfirmed() {
        setState { copy(prompt = null) }
        ongoingPlan()?.let { save(it.withNextDaySkipped()) }
    }

    fun onPromptDismissed() {
        setState { copy(prompt = null) }
    }

    // What the plan's next day opens, for the screen to open it; a rest day is marked done here
    fun onStartDay(): WeekTabPlanStart {
        val plan = ongoingPlan() ?: return WeekTabPlanStart.Nothing
        return when (val step = plan.nextStep()) {
            is PlanNextStep.Workout -> WeekTabPlanStart.Workout(step.routine)
            PlanNextStep.RestDay -> {
                save(plan.withNextRestDayDone())
                analytics.log("plan_day_complete")
                WeekTabPlanStart.Nothing
            }
            PlanNextStep.Finish -> {
                planProgress.clearOngoingPlan()
                analytics.log("plan_completed")
                refreshPlan()
                WeekTabPlanStart.Finished
            }
        }
    }

    // A rest day has nothing to open, so it explains itself; a workout day returns its template to open
    fun onDayTapped(day: WeekTabPlanDay): RoutineDto? {
        if (day.routine == null) setState { copy(prompt = WeekTabPrompt.RestDay) }
        return day.routine
    }

    fun onBannerClosed() {
        val shown = notification ?: return
        analytics.log("notification_home_dismissed", "title" to shown.title)
        hideBanner(shown)
    }

    // What the tap opens, for the screen to open it
    fun onBannerTapped(): HomeNotificationTap {
        val shown = notification ?: return HomeNotificationTap.Nothing
        analytics.log("notification_home_tapped", "title" to shown.title)
        val tap = shown.tap(config.appVersionCode)
        // The user acted on it, or it had nothing to do, so it doesn't show again; one asking for an update stays
        if (tap != HomeNotificationTap.UpdateApp) hideBanner(shown)
        return tap
    }

    private fun showWeek(workouts: List<Workout>) {
        recent = workouts
        setState { withWeek(workouts).copy(loading = false) }
    }

    private fun WeekTabState.withWeek(workouts: List<Workout>): WeekTabState {
        val date = today()
        return copy(
            today = date,
            stats = weekStats(workouts, date, settings.firstDayOfWeek(), settings.weightUnit()),
            weeklyGoal = settings.weeklyWorkoutsGoal(),
            weightUnit = settings.weightUnit(),
        )
    }

    private fun ongoingPlan(): PlanDto? = if (planProgress.hasOngoingPlan()) planProgress.ongoingPlan() else null

    private fun save(plan: PlanDto) {
        planProgress.setOngoingPlan(plan)
        refreshPlan()
    }

    private fun refreshPlan() {
        setState { copy(plan = ongoingPlan()?.toPlan()) }
    }

    private fun PlanDto.toPlan(): WeekTabPlan? {
        val week = currentWeek() ?: return null
        return WeekTabPlan(
            uuid = uuid,
            name = name.orEmpty(),
            progress = getProgress(),
            weekNumber = week.index + 1,
            weekCount = week.weekCount,
            days = week.days.mapIndexed { index, day ->
                WeekTabPlanDay(number = index + 1, routine = day.getRoutine(), complete = day.complete, next = index == week.nextDay)
            },
        )
    }

    private fun refreshBanner() {
        val current = config.notification()?.takeIf(notifications::shouldShow)
        notification = current
        setState { copy(banner = current?.toBanner()) }
        // A refresh shows the same banner again, so only its first showing counts
        if (current != null && current.dismissalId() != shownBannerId) {
            shownBannerId = current.dismissalId()
            analytics.log("notification_home_shown", "title" to current.title)
        }
    }

    private fun hideBanner(shown: HomeNotification) {
        notifications.dismissed(shown)
        notification = null
        setState { copy(banner = null) }
    }

    private fun HomeNotification.toBanner() = WeekTabBanner(
        title = title.orEmpty(),
        description = description.orEmpty(),
        imageUrl = imageUrl?.takeIf { it.isNotBlank() },
        updateRequired = appUpdateRequired(config.appVersionCode),
    )

    private companion object {
        // Reaches back past the start of any week
        const val RecentMonths = 1

        fun initialState(settings: UserSettings, today: LocalDate) = WeekTabState(
            today = today,
            stats = weekStats(emptyList(), today, settings.firstDayOfWeek(), settings.weightUnit()),
            weeklyGoal = settings.weeklyWorkoutsGoal(),
            weightUnit = settings.weightUnit(),
        )
    }
}
