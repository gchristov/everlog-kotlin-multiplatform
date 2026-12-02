package com.everlog.android.home.weektab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.everlog.android.common.compose.elements.AppBarHeader
import com.everlog.android.common.compose.elements.AppExample
import com.everlog.android.common.compose.elements.AppExampleLabel
import com.everlog.android.common.compose.elements.AppSectionHeader
import com.everlog.android.common.compose.theme.Theme
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.home.R
import com.everlog.android.home.data.HomeNotificationTap
import com.everlog.android.template.data.model.RoutineDto

// What the Week tab opens, which the fragment wires to the Home screen and the navigator
class WeekTabActions(
    val showStatistics: () -> Unit,
    val showSettings: () -> Unit,
    val showStartWorkout: () -> Unit,
    val open: (HomeNotificationTap) -> Unit,
    val showPlan: (uuid: String) -> Unit,
    val showTemplate: (RoutineDto) -> Unit,
    val startPlanDay: (WeekTabPlanStart) -> Unit,
)

@Composable
internal fun WeekTabScreen(viewModel: WeekTabViewModel, actions: WeekTabActions, bottomPadding: Dp) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WeekTabContent(
        state = state,
        actions = actions,
        bottomPadding = bottomPadding,
        onBannerClose = viewModel::onBannerClosed,
        onBannerTap = { actions.open(viewModel.onBannerTapped()) },
        onDayClick = { day -> viewModel.onDayTapped(day)?.let(actions.showTemplate) },
        onSkip = viewModel::onSkipDay,
        onStart = { actions.startPlanDay(viewModel.onStartDay()) },
    )
    WeekTabSheets(
        prompt = state.prompt,
        onSkipConfirmed = viewModel::onSkipDayConfirmed,
        onDismiss = viewModel::onPromptDismissed,
    )
}

@Composable
internal fun WeekTabContent(
    state: WeekTabState,
    actions: WeekTabActions,
    // Room for the host's button over the end of the list
    bottomPadding: Dp,
    onBannerClose: () -> Unit,
    onBannerTap: () -> Unit,
    onDayClick: (WeekTabPlanDay) -> Unit,
    onSkip: () -> Unit,
    onStart: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        AppBarHeader(title = stringResource(if (state.plan != null) R.string.home_week_plan else DesignR.string.home_week))
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(Theme.spacing.large),
        ) {
            val margin = Modifier.padding(horizontal = Theme.spacing.large)
            state.banner?.let {
                WeekTabBannerCard(banner = it, onTap = onBannerTap, onClose = onBannerClose, modifier = margin)
            }
            val plan = state.plan
            if (plan != null) {
                WeekTabPlanList(
                    plan = plan,
                    onPlanClick = { plan.uuid?.let(actions.showPlan) },
                    onDayClick = onDayClick,
                    onSkip = onSkip,
                    onStart = onStart,
                    modifier = margin,
                )
            } else {
                WeekContent(state = state, actions = actions, margin = margin)
            }
        }
    }
}

@Composable
private fun WeekContent(state: WeekTabState, actions: WeekTabActions, margin: Modifier) {
    WeekDays(state = state, onClick = actions.showStatistics, modifier = margin)
    if (state.loading) {
        WeekStatsLoading(contentPadding = PaddingValues(horizontal = Theme.spacing.large))
    } else {
        AppSectionHeader(text = stringResource(DesignR.string.statistics_title), modifier = margin)
        val example = state.example
        if (example != null) {
            AppExampleLabel(modifier = margin.testTag(WeekTabTags.Example))
            AppExample {
                WeekStatCards(state = example, onGoalClick = {}, onStatsClick = {}, contentPadding = PaddingValues(horizontal = Theme.spacing.large))
            }
        } else {
            WeekStatCards(
                state = state,
                onGoalClick = actions.showSettings,
                onStatsClick = actions.showStatistics,
                contentPadding = PaddingValues(horizontal = Theme.spacing.large),
            )
        }
    }
    if (state.empty) {
        EmptyWeekCard(today = state.today, onStart = actions.showStartWorkout, modifier = margin)
    }
}

internal object WeekTabColors {
    // The goal ring's track and a done plan day's line: as grey as the XML tab's, which the separator colour is
    // too faint for
    val line: Color
        @Composable get() = Theme.contentColors.secondary.copy(alpha = 0.45f)
}

internal object WeekTabSizes {
    val StatCardWidth = 154.dp
    val StatCardHeight = 170.dp
    val DayWidth = 36.dp
    val GoalTrackWidth = 4.dp
    val GoalProgressWidth = 8.dp
    val BannerImage = 52.dp
    val StatIcon = 20.dp
    val StartIcon = 24.dp
    val DayCorner = 4.dp
    val LoadingHeaderWidth = 120.dp
    val LoadingHeaderHeight = 20.dp
    // A line of body text, and a stat's value
    val LoadingLineHeight = 14.dp
    val LoadingValueHeight = 22.dp
    val CardElevation = 2.dp
    val PlanProgressHeight = 6.dp
    val Marker = 27.dp
    val MarkerBorder = 1.dp
    val MarkerTick = 18.dp
    // Lines a day's marker up with its card's first line
    val MarkerTop = 14.dp
    val DoneLineWidth = 1.dp
    val DoneLineHeight = 40.dp
    val None = 0.dp
}
