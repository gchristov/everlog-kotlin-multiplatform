package com.everlog.managers.analytics

import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.workoutbuilder.data.model.SetType
import com.everlog.application.EverlogApplication
import com.everlog.managers.appupdate.AppUpdateController

class AnalyticsManager {

    companion object {

        @JvmField
        val manager = AnalyticsManager()
    }

    private val analytics: AppAnalytics
        get() = EverlogApplication.graph.appAnalytics

    private fun logEvent(name: String) = analytics.log(name)

    private fun logEvent(name: String, data: Map<String, Any?>) = analytics.log(name, *data.toList().toTypedArray())

    fun remoteConfigFetched() {
        logEvent(AnalyticsConstants.EVENT_REMOTE_CONFIG_FETCHED)
    }

    fun notificationHomeShown(title: String?) {
        logEvent(AnalyticsConstants.EVENT_NOTIFICATION_HOME_SHOWN, notificationHomeParams(title))
    }

    fun notificationHomeTapped(title: String?) {
        logEvent(AnalyticsConstants.EVENT_NOTIFICATION_HOME_TAPPED, notificationHomeParams(title))
    }

    fun notificationHomeDismissed(title: String?) {
        logEvent(AnalyticsConstants.EVENT_NOTIFICATION_HOME_DISMISSED, notificationHomeParams(title))
    }

    fun workoutsCardShown(kind: String) {
        logEvent(AnalyticsConstants.EVENT_WORKOUTS_CARD_SHOWN, mapOf(AnalyticsConstants.PROPERTY_CARD to kind))
    }

    fun workoutsTabStarted(from: String, card: String?, suggested: Boolean) {
        logEvent(
            AnalyticsConstants.EVENT_WORKOUTS_TAB_STARTED,
            mapOf(
                AnalyticsConstants.PROPERTY_FROM to from,
                AnalyticsConstants.PROPERTY_CARD to card,
                // Firebase has no booleans in event parameters
                AnalyticsConstants.PROPERTY_SUGGESTED to if (suggested) 1L else 0L,
            ),
        )
    }

    private fun notificationHomeParams(title: String?): Map<String, Any?> {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_TITLE] = title
        return map
    }

    fun appUsageReminderShown(attempt: Int, title: String?) {
        logEvent(AnalyticsConstants.EVENT_APP_USAGE_REMINDER_SHOWN, appUsageReminderParams(attempt, title))
    }

    fun appUsageReminderOpened(attempt: Int, title: String?) {
        logEvent(AnalyticsConstants.EVENT_APP_USAGE_REMINDER_OPENED, appUsageReminderParams(attempt, title))
    }

    private fun appUsageReminderParams(attempt: Int, title: String?): Map<String, Any?> {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_ATTEMPT] = attempt
        map[AnalyticsConstants.PROPERTY_TITLE] = title
        return map
    }

    fun ratePromptTriggered(source: String, promptNumber: Int) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        // Firebase only takes String, Long and Double values
        map[AnalyticsConstants.PROPERTY_PROMPT_NUMBER] = promptNumber.toLong()
        logEvent(AnalyticsConstants.EVENT_APP_RATE_PROMPT_TRIGGERED, map)
    }

    fun feedbackOpened(source: String) {
        logEvent(AnalyticsConstants.EVENT_FEEDBACK_OPENED, mapOf(AnalyticsConstants.PROPERTY_SOURCE to source))
    }

    fun screenName(screenName: String) {
        analytics.screenViewed(screenName)
    }

    fun userRegister(userId: String?, method: String) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_USER_ID] = userId
        map[AnalyticsConstants.PROPERTY_METHOD] = method
        logEvent(AnalyticsConstants.EVENT_USER_REGISTER, map)
    }

    fun userLogin(userId: String?, method: String) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_METHOD] = method
        logEvent(AnalyticsConstants.EVENT_USER_LOGIN, map)
    }

    fun userIdentify(userId: String?) {
        analytics.identify(userId)
    }

    fun userLogout() {
        logEvent(AnalyticsConstants.EVENT_USER_LOGOUT)
    }

    fun routineCreated() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_CREATED)
    }

    fun routineModified() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_MODIFIED)
    }

    fun routineLeavePromptShown() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_LEAVE_PROMPT_SHOWN)
    }

    fun routineLeavePromptSaved() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_LEAVE_PROMPT_SAVED)
    }

    fun routineLeavePromptDiscarded() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_LEAVE_PROMPT_DISCARDED)
    }

    fun routineLeavePromptCancelled() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_LEAVE_PROMPT_CANCELLED)
    }

    fun routineDeleted() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_DELETED)
    }

    fun routineExerciseGroupAdded() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_EXERCISE_GROUP_ADDED)
    }

    fun routineExerciseModified() {
        logEvent(AnalyticsConstants.EVENT_ROUTINE_EXERCISE_MODIFIED)
    }

    fun setTypeSelected(type: SetType?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_TYPE] = type?.name
        logEvent(AnalyticsConstants.EVENT_SET_TYPE_SELECTED, map)
    }

    fun setWeightModified(value: Float?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_WEIGHT_MODIFIED, map)
    }

    fun setRequiredRepsModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_REQUIRED_REPS_MODIFIED, map)
    }

    fun setRepsModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_REPS_MODIFIED, map)
    }

    fun setRequiredTimeModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_REQUIRED_TIME_MODIFIED, map)
    }

    fun setTimeModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_TIME_MODIFIED, map)
    }

    fun setRestTimeModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SET_REST_TIME_MODIFIED, map)
    }

    fun setAdded() {
        logEvent(AnalyticsConstants.EVENT_SET_ADDED)
    }

    fun setDeleted() {
        logEvent(AnalyticsConstants.EVENT_SET_DELETED)
    }

    fun setCompleted(source: String, type: SetType?, timed: Boolean) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        map[AnalyticsConstants.PROPERTY_SET_TYPE] = type?.name
        // Firebase params are strings or numbers
        map[AnalyticsConstants.PROPERTY_TIMED] = if (timed) 1 else 0
        logEvent(AnalyticsConstants.EVENT_SET_COMPLETED, map)
    }

    fun setGroupCompleted(source: String, type: SetType?, exercises: Int) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        map[AnalyticsConstants.PROPERTY_SET_TYPE] = type?.name
        map[AnalyticsConstants.PROPERTY_EXERCISES] = exercises
        logEvent(AnalyticsConstants.EVENT_SET_GROUP_COMPLETED, map)
    }

    fun setEdited(type: SetType?, timed: Boolean) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SET_TYPE] = type?.name
        map[AnalyticsConstants.PROPERTY_TIMED] = if (timed) 1 else 0
        logEvent(AnalyticsConstants.EVENT_SET_EDITED, map)
    }

    fun statisticsRangeModified(range: String) {
        val map = HashMap<String, Any?>()
        // A name, as analytics drops a parameter that isn't text or a number
        map[AnalyticsConstants.PROPERTY_TYPE] = range
        logEvent(AnalyticsConstants.EVENT_STATISTICS_RANGE_MODIFIED, map)
    }

    fun settingsMuscleGoalModified(value: MuscleGoal?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value?.name
        logEvent(AnalyticsConstants.EVENT_SETTINGS_MUSCLE_GOAL_MODIFIED, map)
    }

    fun settingsWeightModified(value: Float?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SETTINGS_WEIGHT_MODIFIED, map)
    }

    fun settingsWeeklyGoalModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SETTINGS_WEEKLY_GOAL_MODIFIED, map)
    }

    fun settingsRestTimeModified(value: Int?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SETTINGS_REST_TIME_MODIFIED, map)
    }

    fun settingsWeightUnitModified(value: String?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SETTINGS_WEIGHT_UNIT_MODIFIED, map)
    }

    fun settingsFirstWeekDayModified(value: String?) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        logEvent(AnalyticsConstants.EVENT_SETTINGS_FIRST_WEEK_DAY_MODIFIED, map)
    }

    fun settingsKeepScreenOnModified(value: Boolean) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = if (value) 1 else 0
        logEvent(AnalyticsConstants.EVENT_SETTINGS_KEEP_SCREEN_ON_MODIFIED, map)
    }

    fun homeAddFabTapped() {
        logEvent(AnalyticsConstants.EVENT_HOME_ADD_FAB_TAPPED)
    }

    fun homeAddWeekEmptyStateTapped() {
        logEvent(AnalyticsConstants.EVENT_HOME_ADD_WEEK_EMPTY_STATE_TAPPED)
    }

    fun appUpdatePromptShown(versionCode: Int) {
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_PROMPT_SHOWN, appUpdateParams(versionCode))
    }

    fun appUpdateAccepted(versionCode: Int) {
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_ACCEPTED, appUpdateParams(versionCode))
    }

    fun appUpdateDeclined(versionCode: Int) {
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_DECLINED, appUpdateParams(versionCode))
    }

    fun appUpdateDownloaded() {
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_DOWNLOADED)
    }

    fun appUpdateRestartTapped() {
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_RESTART_TAPPED)
    }

    fun appUpdateFailed(failure: AppUpdateController.Failure, errorCode: Int) {
        val map = appUpdateParams(errorCode)
        map[AnalyticsConstants.PROPERTY_TYPE] = failure.name
        logEvent(AnalyticsConstants.EVENT_APP_UPDATE_FAILED, map)
    }

    private fun appUpdateParams(value: Int): MutableMap<String, Any?> {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_VALUE] = value
        return map
    }

    fun workoutStarted(source: String) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        logEvent(AnalyticsConstants.EVENT_WORKOUT_STARTED, map)
    }

    fun workoutStopped() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_STOPPED)
    }

    fun workoutCompleted() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_COMPLETED)
    }

    fun workoutDiscardPromptShown(source: String, setsCompleted: Int) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        map[AnalyticsConstants.PROPERTY_SETS_COMPLETED] = setsCompleted
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DISCARD_PROMPT_SHOWN, map)
    }

    fun workoutDiscardPromptFinished() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DISCARD_PROMPT_FINISHED)
    }

    fun workoutDiscardPromptCancelled(source: String) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DISCARD_PROMPT_CANCELLED, map)
    }

    fun workoutResumed(source: String, setsCompleted: Int) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_SOURCE] = source
        map[AnalyticsConstants.PROPERTY_SETS_COMPLETED] = setsCompleted
        logEvent(AnalyticsConstants.EVENT_WORKOUT_RESUMED, map)
    }

    fun workoutNextExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_NEXT_EXERCISE)
    }

    fun workoutPrevExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_PREV_EXERCISE)
    }

    fun workoutRepsModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_REPS_MODIFIED)
    }

    fun workoutTimeModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_TIME_MODIFIED)
    }

    fun workoutWeightModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_WEIGHT_MODIFIED)
    }

    fun workoutServiceNextExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_NEXT_EXERCISE)
    }

    fun workoutServicePrevExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_PREV_EXERCISE)
    }

    fun workoutServiceRepsModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_REPS_MODIFIED)
    }

    fun workoutServiceWeightModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_WEIGHT_MODIFIED)
    }

    fun workoutServiceWorkoutCompleted() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_WORKOUT_COMPLETED)
    }

    fun workoutServiceTimerStartedExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_TIMER_STARTED_EXERCISE)
    }

    fun workoutServiceTimerStoppedExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_TIMER_STOPPED_EXERCISE)
    }

    fun workoutServiceTimerStoppedRest() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_SERVICE_TIMER_STOPPED_REST)
    }

    fun workoutChangeMuscleGoal() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_CHANGE_MUSCLE_GOAL)
    }

    fun workoutKeypadShown(source: String) {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_KEYPAD_SHOWN, mapOf(AnalyticsConstants.PROPERTY_SOURCE to source))
    }

    fun workoutKeypadHidden(source: String) {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_KEYPAD_HIDDEN, mapOf(AnalyticsConstants.PROPERTY_SOURCE to source))
    }

    fun workoutHistoryLoaded(exercises: Int, durationMillis: Long, outcome: String) {
        logEvent(
            AnalyticsConstants.EVENT_WORKOUT_HISTORY_LOADED,
            mapOf(
                AnalyticsConstants.PROPERTY_EXERCISES to exercises.toLong(),
                AnalyticsConstants.PROPERTY_DURATION_MS to durationMillis,
                AnalyticsConstants.PROPERTY_OUTCOME to outcome,
            ),
        )
    }

    fun dataSynced(collection: String, work: String, documents: Int, durationMillis: Long, outcome: String) {
        logEvent(
            AnalyticsConstants.EVENT_DATA_SYNCED,
            mapOf(
                AnalyticsConstants.PROPERTY_COLLECTION to collection,
                AnalyticsConstants.PROPERTY_WORK to work,
                AnalyticsConstants.PROPERTY_DOCUMENTS to documents.toLong(),
                AnalyticsConstants.PROPERTY_DURATION_MS to durationMillis,
                AnalyticsConstants.PROPERTY_OUTCOME to outcome,
            ),
        )
    }

    fun workoutTimerStartedExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_TIMER_STARTED_EXERCISE)
    }

    fun workoutTimerStoppedExercise() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_TIMER_STOPPED_EXERCISE)
    }

    fun workoutTimerStartedRest() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_TIMER_STARTED_REST)
    }

    fun workoutTimerStoppedRest() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_TIMER_STOPPED_REST)
    }

    fun workoutDetailsNameModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_NAME_MODIFIED)
    }

    fun workoutDetailsDateModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_DATE_MODIFIED)
    }

    fun workoutDetailsNotesModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_NOTES_MODIFIED)
    }

    fun workoutDetailsExercisesModified() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_EXERCISES_MODIFIED)
    }

    fun workoutDetailsShared() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_SHARED)
    }

    fun workoutDetailsSavedAsRoutine() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_SAVED_AS_ROUTINE)
    }

    fun workoutDetailsDeleted() {
        logEvent(AnalyticsConstants.EVENT_WORKOUT_DETAILS_DELETED)
    }

    fun exerciseCreated() {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_CREATED)
    }

    fun exerciseCreatedSuggestion() {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_CREATED_SUGGESTION)
    }

    fun exerciseModified() {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_MODIFIED)
    }

    fun exerciseDeleted() {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_DELETED)
    }

    fun proBuyMonth() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_MONTH)
    }

    fun proBuyYear() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_YEAR)
    }

    fun proBuyPurchased() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_PURCHASED)
    }

    fun proBuyCancelled() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_CANCELLED)
    }

    fun proBuyAlreadyOwned() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_ALREADY_OWNED)
    }

    fun proBuyRestore() {
        logEvent(AnalyticsConstants.EVENT_PRO_BUY_RESTORE)
    }

    fun proManageSubscription() {
        logEvent(AnalyticsConstants.EVENT_PRO_MANAGE_SUBSCRIPTION)
    }

    fun planCreated() {
        logEvent(AnalyticsConstants.EVENT_PLAN_CREATED)
    }

    fun planModified() {
        logEvent(AnalyticsConstants.EVENT_PLAN_MODIFIED)
    }

    fun planDeleted() {
        logEvent(AnalyticsConstants.EVENT_PLAN_DELETED)
    }

    fun planWeekAdded() {
        logEvent(AnalyticsConstants.EVENT_PLAN_WEEK_ADDED)
    }

    fun planWeekDeleted() {
        logEvent(AnalyticsConstants.EVENT_PLAN_WEEK_DELETED)
    }

    fun planWeekDaySetRoutine() {
        logEvent(AnalyticsConstants.EVENT_PLAN_WEEK_DAY_SET_ROUTINE)
    }

    fun planWeekDaySetRest() {
        logEvent(AnalyticsConstants.EVENT_PLAN_WEEK_DAY_SET_REST)
    }

    fun planStarted() {
        logEvent(AnalyticsConstants.EVENT_PLAN_STARTED)
    }

    fun planStopped() {
        logEvent(AnalyticsConstants.EVENT_PLAN_STOPPED)
    }

    fun planCompleted() {
        logEvent(AnalyticsConstants.EVENT_PLAN_COMPLETED)
    }

    fun planDayComplete() {
        logEvent(AnalyticsConstants.EVENT_PLAN_DAY_COMPLETE)
    }

    fun planCoverModified() {
        logEvent(AnalyticsConstants.EVENT_PLAN_COVER_MODIFIED)
    }

    fun onboardingStepViewed(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_STEP_VIEWED, step)
    }

    fun onboardingStepCompleted(step: String, value: String?) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_STEP_COMPLETED, step, value)
    }

    fun onboardingStepSkipped(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_STEP_SKIPPED, step)
    }

    fun onboardingStepFailed(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_STEP_FAILED, step)
    }

    fun onboardingStepRetried(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_STEP_RETRIED, step)
    }

    fun onboardingQuestionReopened(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_QUESTION_REOPENED, step)
    }

    fun onboardingQuestionEdited(step: String, value: String?) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_QUESTION_EDITED, step, value)
    }

    fun onboardingSkipPromptShown(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_SKIP_PROMPT_SHOWN, step)
    }

    fun onboardingSkipPromptCancelled(step: String) {
        logOnboardingStep(AnalyticsConstants.EVENT_ONBOARDING_SKIP_PROMPT_CANCELLED, step)
    }

    fun onboardingTemplateToggled(open: Boolean) {
        val map = HashMap<String, Any?>()
        // Firebase only takes String, Long and Double values
        map[AnalyticsConstants.PROPERTY_OPEN] = if (open) 1L else 0L
        logEvent(AnalyticsConstants.EVENT_ONBOARDING_TEMPLATE_TOGGLED, map)
    }

    fun onboardingFinished(outcome: String, step: String, routines: Int) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_OUTCOME] = outcome
        map[AnalyticsConstants.PROPERTY_STEP] = step
        map[AnalyticsConstants.PROPERTY_ROUTINES] = routines.toLong()
        logEvent(AnalyticsConstants.EVENT_ONBOARDING_FINISHED, map)
    }

    fun exercisePickerFilterAdded(filter: String, value: String, source: String) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_FILTER_ADDED, hashMapOf(
            AnalyticsConstants.PROPERTY_FILTER to filter,
            AnalyticsConstants.PROPERTY_VALUE to value,
            AnalyticsConstants.PROPERTY_SOURCE to source,
        ))
    }

    fun exercisePickerFilterRemoved(filter: String) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_FILTER_REMOVED, hashMapOf(AnalyticsConstants.PROPERTY_FILTER to filter))
    }

    fun exercisePickerFilterOperatorChanged(filter: String, not: Boolean) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_FILTER_OPERATOR_CHANGED, hashMapOf(
            AnalyticsConstants.PROPERTY_FILTER to filter,
            AnalyticsConstants.PROPERTY_NOT to if (not) 1L else 0L,
        ))
    }

    fun exercisePickerSearched(words: Int, results: Int) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_SEARCHED, hashMapOf(
            AnalyticsConstants.PROPERTY_WORDS to words.toLong(),
            AnalyticsConstants.PROPERTY_RESULTS to results.toLong(),
        ))
    }

    fun exercisePickerNoResults(text: String?, filters: Int) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_NO_RESULTS, hashMapOf(
            // What people look for that the library lacks feeds the next import list; Firebase takes up to 100 characters
            AnalyticsConstants.PROPERTY_TEXT to text?.trim()?.take(100),
            AnalyticsConstants.PROPERTY_FILTERS to filters.toLong(),
        ))
    }

    fun exercisePickerExercisePicked(section: String, position: Int) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_EXERCISE_PICKED, hashMapOf(
            AnalyticsConstants.PROPERTY_SECTION to section,
            AnalyticsConstants.PROPERTY_POSITION to position.toLong(),
        ))
    }

    fun exercisePickerCreateTapped(source: String) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_CREATE_TAPPED, hashMapOf(AnalyticsConstants.PROPERTY_SOURCE to source))
    }

    fun exercisePickerAdded(count: Int, setType: String, filters: Int, hadText: Boolean) {
        logEvent(AnalyticsConstants.EVENT_EXERCISE_PICKER_ADDED, hashMapOf(
            AnalyticsConstants.PROPERTY_COUNT to count.toLong(),
            AnalyticsConstants.PROPERTY_SET_TYPE to setType,
            AnalyticsConstants.PROPERTY_FILTERS to filters.toLong(),
            AnalyticsConstants.PROPERTY_HAD_TEXT to if (hadText) 1L else 0L,
        ))
    }

    fun setSuggestionsHowOpened() {
        logEvent(AnalyticsConstants.EVENT_SET_SUGGESTIONS_HOW_OPENED)
    }

    private fun logOnboardingStep(eventName: String, step: String, value: String? = null) {
        val map = HashMap<String, Any?>()
        map[AnalyticsConstants.PROPERTY_STEP] = step
        if (value != null) {
            map[AnalyticsConstants.PROPERTY_VALUE] = value
        }
        logEvent(eventName, map)
    }
}