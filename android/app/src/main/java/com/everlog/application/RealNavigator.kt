package com.everlog.application

import com.everlog.android.common.kotlin.AppVersion
import com.everlog.config.FeedbackForms
import com.everlog.android.common.remoteconfig.json
import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.android.rating.data.RatePromptManager
import com.everlog.android.rating.RatePromptController
import com.everlog.android.common.navigation.RatePrompt
import com.everlog.android.common.analytics.Analytics
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import com.everlog.BuildConfig
import com.everlog.R
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.isPro
import com.everlog.android.auth.login.LoginActivity
import com.everlog.android.common.mvp.dialog.DialogBuilder
import com.everlog.android.common.mvp.dialog.ToastBuilder
import com.everlog.android.common.navigation.AppSettingsPrompt
import com.everlog.android.common.navigation.CommonDestination
import com.everlog.android.common.navigation.DesignSystem
import com.everlog.android.common.navigation.Destination
import com.everlog.android.common.navigation.ExerciseLibrary
import com.everlog.android.common.navigation.FeedbackForm
import com.everlog.android.common.navigation.FeedbackSource
import com.everlog.android.common.navigation.Home
import com.everlog.android.common.navigation.Login
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.NewPlan
import com.everlog.android.common.navigation.Onboarding
import com.everlog.android.common.navigation.PlanCongratulations
import com.everlog.android.common.navigation.PlanDetails
import com.everlog.android.common.navigation.PlayStoreListing
import com.everlog.android.common.navigation.PrivacyPolicy
import com.everlog.android.common.navigation.ProBuy
import com.everlog.android.common.navigation.ProBuyOrManage
import com.everlog.android.common.navigation.ProCongratulations
import com.everlog.android.common.navigation.ResultDestination
import com.everlog.android.common.navigation.SetSuggestions
import com.everlog.android.common.navigation.ShareApp
import com.everlog.android.common.navigation.StartEmptyWorkout
import com.everlog.android.common.navigation.Terms
import com.everlog.android.common.navigation.WebLink
import com.everlog.android.exercise.data.domain.toDto
import com.everlog.android.exercise.data.navigation.ExerciseDestination
import com.everlog.android.exercise.data.navigation.ExerciseDetails
import com.everlog.android.exercise.data.navigation.ExerciseTab
import com.everlog.android.exercise.page.ExercisePageActivity
import com.everlog.android.exercise.page.ExercisePageTab
import com.everlog.android.exercise.picker.ExercisePickerActivity
import com.everlog.android.home.screen.HomeActivity
import com.everlog.android.onboarding.OnboardingActivity
import com.everlog.android.plan.congratulate.CongratulateActivity
import com.everlog.android.plan.create.CreatePlanActivity
import com.everlog.android.plan.details.PlanDetailsActivity
import com.everlog.android.pro.ProActivity
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.showcase.DesignSystemActivity
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.navigation.TemplateDestination
import com.everlog.android.template.data.navigation.TemplateDetails
import com.everlog.android.template.data.navigation.TemplateEditor
import com.everlog.android.template.data.navigation.TemplatePicker
import com.everlog.android.template.data.toDto
import com.everlog.android.template.details.RoutineDetailsActivity
import com.everlog.android.template.editor.TemplateEditorActivity
import com.everlog.android.template.perform.PerformRoutineActivity
import com.everlog.android.template.picker.RoutinePickerActivity
import com.everlog.android.template.settype.SetTypePickerActivity
import com.everlog.android.workout.WorkoutExtras
import com.everlog.android.workout.data.domain.toDto
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.navigation.ResumeWorkout
import com.everlog.android.workout.data.navigation.ShareWorkout
import com.everlog.android.workout.data.navigation.StartWorkout
import com.everlog.android.workout.data.navigation.StartWorkoutConfirmation
import com.everlog.android.workout.data.navigation.WorkoutDestination
import com.everlog.android.workout.data.navigation.WorkoutDetails
import com.everlog.android.workout.data.newEmptyWorkoutRoutine
import com.everlog.android.workout.data.newWorkoutFromRoutine
import com.everlog.android.workout.details.WorkoutDetailsActivity
import com.everlog.android.workout.log.WorkoutLogActivity
import com.everlog.android.workout.setsuggestions.SetSuggestionsActivity
import com.everlog.android.workoutbuilder.data.domain.toDtos
import com.everlog.android.workoutbuilder.data.navigation.ExerciseGroupsEditor
import com.everlog.android.workoutbuilder.data.navigation.ExercisePicker
import com.everlog.android.workoutbuilder.data.navigation.SetTypePicker
import com.everlog.android.workoutbuilder.data.navigation.WorkoutBuilderDestination
import com.everlog.constants.AppConstants
import com.everlog.constants.AppRequestCodes
import com.everlog.android.workout.exercisegroups.DefaultCreateExerciseGroupsActivity
import com.everlog.ui.activities.home.web.WebViewActivity
import com.everlog.ui.share.shareWorkout
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import rx.Observable
import timber.log.Timber

@ContributesBinding(AppScope::class)
@Inject
class RealNavigator(
    private val userSession: UserSession,
    private val userSettings: UserSettings,
    private val analytics: Analytics,
    private val ratePrompts: RatePromptManager,
    private val remoteConfig: RemoteConfig,
    private val appVersion: AppVersion,
) : Navigator {

    override fun open(context: Context, destination: Destination) {
        when (destination) {
            is CommonDestination -> openCommon(context, destination)
            is ExerciseDestination -> openExercise(context, destination)
            is WorkoutBuilderDestination -> context.startActivity(workoutBuilderIntent(context, destination))
            is TemplateDestination -> context.startActivity(templateIntent(context, destination))
            is WorkoutDestination -> openWorkout(context, destination)
            else -> error("RealNavigator doesn't open ${destination::class.simpleName}'s family of destinations yet")
        }
    }

    override fun canOpen(destination: Destination): Boolean = when (destination) {
        is FeedbackForm -> feedbackFormUrl(destination.source) != null
        else -> true
    }

    override fun intent(context: Context, destination: ResultDestination<*>): Intent = when (destination) {
        is WorkoutBuilderDestination -> workoutBuilderIntent(context, destination)
        is TemplateDestination -> templateIntent(context, destination)
        else -> error("RealNavigator doesn't open ${destination::class.simpleName}'s family of destinations for a result yet")
    }

    private fun openCommon(context: Context, destination: CommonDestination) {
        when (destination) {
            is RatePrompt -> requestRatePrompt(context, destination)
            Home -> replaceScreen(context, Intent(context, HomeActivity::class.java))
            Login -> replaceScreen(context, Intent(context, LoginActivity::class.java))
            // The splash screen reads onboarding's result to know whether it was finished
            Onboarding -> startForResult(context, Intent(context, OnboardingActivity::class.java), AppRequestCodes.REQUEST_ONBOARDING)
            is Terms -> openWebView(context, AppConstants.URL_TERMS, destination.title)
            is PrivacyPolicy -> openWebView(context, AppConstants.URL_PRIVACY, destination.title)
            PlayStoreListing -> openPlayStoreListing(context)
            is WebLink -> openUrl(context, destination.url)
            ShareApp -> shareApp(context)
            is AppSettingsPrompt -> promptForAppSettings(context, destination.rationale)
            is FeedbackForm -> openFeedbackForm(context, destination.source)
            SetSuggestions -> context.startActivity(SetSuggestionsActivity.launchIntent(context))
            DesignSystem -> context.startActivity(Intent(context, DesignSystemActivity::class.java))
            ProBuy -> context.startActivity(Intent(context, ProActivity::class.java))
            ProBuyOrManage -> openProBuyOrManage(context)
            ProCongratulations -> openCongratulations(context, CongratulateActivity.Type.PRO)
            is PlanDetails -> context.startActivity(PlanDetailsActivity.launchIntent(context, destination.planUuid))
            PlanCongratulations -> openCongratulations(context, CongratulateActivity.Type.PLAN_FINISH)
            NewPlan -> context.startActivity(CreatePlanActivity.launchIntent(context, null))
            ExerciseLibrary -> context.startActivity(ExercisePickerActivity.launchIntent(context, false))
            StartEmptyWorkout -> startWorkout(context, newEmptyWorkoutRoutine(), fromRoutine = false, fromPlan = false)
        }
    }

    private fun openExercise(context: Context, destination: ExerciseDestination) {
        when (destination) {
            is ExerciseDetails -> context.startActivity(
                ExercisePageActivity.launchIntent(
                    context,
                    destination.exercise.toDto(),
                    when (destination.tab) {
                        ExerciseTab.Info -> ExercisePageTab.Info
                        ExerciseTab.History -> ExercisePageTab.History
                    },
                ),
            )
        }
    }

    private fun workoutBuilderIntent(context: Context, destination: WorkoutBuilderDestination): Intent = when (destination) {
        ExercisePicker -> ExercisePickerActivity.launchIntent(context, true)
        is SetTypePicker -> Intent(context, SetTypePickerActivity::class.java)
            .putExtra(AppConstants.EXTRA_NUMBER_OF_ITEMS, destination.exerciseCount)
        is ExerciseGroupsEditor -> DefaultCreateExerciseGroupsActivity.launchIntent(
            context,
            DefaultCreateExerciseGroupsActivity.Companion.Properties().groups(destination.groups.toDtos()),
        )
    }

    private fun templateIntent(context: Context, destination: TemplateDestination): Intent = when (destination) {
        is TemplateDetails -> RoutineDetailsActivity.launchIntent(context, destination.routine.toDto(), destination.viewOnly)
        TemplatePicker -> Intent(context, RoutinePickerActivity::class.java)
        is TemplateEditor -> TemplateEditorActivity.launchIntent(context, destination.routine?.uuid, destination.showDetailsOnSuccess)
    }

    private fun openWorkout(context: Context, destination: WorkoutDestination) {
        when (destination) {
            is StartWorkout -> startWorkout(context, destination.routine.toDto(), fromRoutine = true, fromPlan = destination.fromPlan)
            // The workout screen opens on the ongoing workout it saved
            ResumeWorkout -> openWorkout(context, workout = null, fromPlan = null)
            is StartWorkoutConfirmation -> context.startActivity(
                Intent(context, PerformRoutineActivity::class.java)
                    .putExtra(AppConstants.EXTRA_ROUTINE, destination.routine.toDto())
                    .putExtra(WorkoutExtras.FROM_PLAN, destination.fromPlan),
            )
            is WorkoutDetails -> context.startActivity(
                Intent(context, WorkoutDetailsActivity::class.java)
                    .putExtra(WorkoutExtras.WORKOUT, destination.workout.toDto())
                    .putExtra(WorkoutExtras.JUST_FINISHED, destination.justFinished)
                    .putExtra(WorkoutExtras.FROM_PLAN, destination.fromPlan),
            )
            is ShareWorkout -> shareWorkout(context as Activity, destination.workout.toDto(), userSettings.weightUnit())
        }
    }

    // Home and login start the app's flow again, so the screen that opened them closes
    private fun replaceScreen(context: Context, intent: Intent) {
        context.startActivity(intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        (context as? Activity)?.finish()
    }

    private fun startForResult(context: Context, intent: Intent, requestCode: Int) {
        (context as? Activity)?.startActivityForResult(intent, requestCode)
    }

    private fun startWorkout(context: Context, routine: RoutineDto, fromRoutine: Boolean, fromPlan: Boolean) {
        analytics.log(
            "workout_started",
            "source" to when {
                fromPlan -> "plan"
                fromRoutine -> "routine"
                else -> "quick"
            },
        )
        openWorkout(context, newWorkoutFromRoutine(routine, fromRoutine), fromPlan)
    }

    // A resumed workout already knows whether it came from a plan, so it's opened without
    private fun openWorkout(context: Context, workout: WorkoutDto?, fromPlan: Boolean?) {
        val intent = Intent(context, WorkoutLogActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        workout?.let { intent.putExtra(WorkoutExtras.WORKOUT, it) }
        fromPlan?.let { intent.putExtra(WorkoutExtras.FROM_PLAN, it) }
        context.startActivity(intent)
    }

    private fun openWebView(context: Context, url: String, title: String) {
        context.startActivity(
            Intent(context, WebViewActivity::class.java)
                .putExtra(AppConstants.EXTRA_WEB_URL, url)
                .putExtra(AppConstants.EXTRA_WEB_TITLE, title),
        )
    }

    private fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Timber.tag(TAG).w(e, "No activity found to open url: %s", url)
        }
    }

    private fun openPlayStoreListing(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_RATE.format(APP_PACKAGE))))
        } catch (e: ActivityNotFoundException) {
            ToastBuilder.showToast(context, R.string.error_play_store)
        }
    }

    private fun shareApp(context: Context) {
        context.startActivity(
            Intent(Intent.ACTION_SEND)
                .putExtra(Intent.EXTRA_TEXT, SHARE_APP_TEXT.format(URL_PLAY_STORE.format(APP_PACKAGE)))
                .setType("text/plain"),
        )
    }

    private fun promptForAppSettings(context: Context, @StringRes rationale: Int) {
        Observable.just(
            DialogBuilder.showPrompt(
                context,
                context.getString(R.string.everlog_app_name),
                context.getString(rationale),
                context.getString(R.string.settings_permission_grant),
                context.getString(com.everlog.android.common.design.R.string.cancel),
            ).subscribe { button ->
                if (button == DialogInterface.BUTTON_POSITIVE) {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.fromParts("package", BuildConfig.APPLICATION_ID, null)),
                    )
                }
            },
        )
    }

    private fun requestRatePrompt(context: Context, prompt: RatePrompt) {
        if (context is AppCompatActivity) {
            RatePromptController(context, ratePrompts, analytics, BuildConfig.DEBUG).request(prompt)
        } else {
            Timber.tag(TAG).e(IllegalStateException("Can't show rating prompt without an activity: source=${prompt.source}"))
        }
    }

    // The form for a source, or null when there's none and the entry point is hidden
    private fun feedbackFormUrl(source: FeedbackSource): String? =
        remoteConfig.json<FeedbackForms>("feedback_forms")?.url(source, appVersion.name)

    private fun openFeedbackForm(context: Context, source: FeedbackSource) {
        val url = feedbackFormUrl(source) ?: return
        analytics.log("feedback_opened", "source" to source.id)
        openUrl(context, url)
    }

    private fun openProBuyOrManage(context: Context) {
        val user = userSession.user()
        if (user?.isPro() == true) {
            analytics.log("pro_manage_subscription")
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_SUBSCRIPTION.format(user.subscription?.sku, APP_PACKAGE))))
        } else {
            context.startActivity(Intent(context, ProActivity::class.java))
        }
    }

    private fun openCongratulations(context: Context, type: CongratulateActivity.Type) {
        context.startActivity(CongratulateActivity.launchIntent(context, CongratulateActivity.Companion.Properties().type(type)))
    }

    private companion object {
        const val TAG = "RealNavigator"
        const val APP_PACKAGE = "com.everlog"
        const val URL_PLAY_STORE = "https://play.google.com/store/apps/details?id=%s"
        const val URL_RATE = "market://details?id=%s"
        const val URL_SUBSCRIPTION = "https://play.google.com/store/account/subscriptions?sku=%s&package=%s"
        const val SHARE_APP_TEXT = "Track and plan your workouts like a pro with Everlog!\n\n%s"
    }
}
