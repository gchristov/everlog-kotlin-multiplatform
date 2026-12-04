package com.everlog.android.home.screen

import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.home.update.AppUpdateController
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.compose.SignedInComposeActivity
import com.everlog.android.common.navigation.Destination
import com.everlog.android.common.navigation.NewPlan
import com.everlog.android.common.navigation.StartEmptyWorkout
import com.everlog.android.home.HomeGraph
import com.everlog.android.template.data.navigation.TemplateEditor
import com.everlog.android.template.data.navigation.TemplatePicker
import com.everlog.android.workout.data.navigation.ResumeWorkout
import com.everlog.android.workout.data.navigation.StartWorkoutConfirmation
import kotlinx.coroutines.Dispatchers

// Home (HomeScreen), which the navigator opens for Home
class HomeActivity : SignedInComposeActivity() {
    private val graph by lazy { appGraph<HomeGraph>() }

    override val signedIn: SignedIn get() = graph.signedIn

    private val viewModel by viewModels<HomeViewModel> {
        viewModelFactory {
            initializer {
                HomeViewModel(
                    dispatcher = Dispatchers.Main,
                    savedState = createSavedStateHandle(),
                    ongoingWorkouts = graph.ongoingWorkoutRepository,
                    workoutNotification = graph.ongoingWorkoutNotification,
                    exerciseImages = graph.exerciseImageStorage,
                    planProgress = graph.planProgress,
                    launches = graph.appLaunches,
                    analytics = graph.analytics,
                )
            }
        }
    }

    private val updateFlow = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        appUpdates?.onFlowResult(result.resultCode)
    }
    private var appUpdates: HomeAppUpdates? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isOpened) return
        appUpdates = AppUpdateController(this, updateFlow, viewModel::onUpdateReady, graph.appUpdateCooldown, graph.analytics)
    }

    @Composable
    override fun Content() {
        // The template picked from the start menu opens on its start screen
        val pickTemplate = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            TemplatePicker.read(result.data)?.let { navigate(StartWorkoutConfirmation(it, fromPlan = false)) }
        }
        HomeScreen(
            viewModel = viewModel,
            sheetActions = HomeSheetActions(
                startFromTemplate = { pickTemplate.launch(graph.navigator.intent(this, TemplatePicker)) },
                startEmpty = { navigate(StartEmptyWorkout) },
                newTemplate = { navigate(TemplateEditor()) },
                newPlan = { navigate(NewPlan) },
                resume = { navigate(ResumeWorkout) },
            ),
            onRestartForUpdate = { appUpdates?.restart() },
        )
    }

    override fun onResume() {
        super.onResume()
        if (!isOpened) return
        when (val resume = viewModel.onResumed()) {
            HomeResume.Reopen -> navigate(ResumeWorkout)
            HomeResume.CheckForUpdate -> appUpdates?.check()
            HomeResume.Nothing -> Unit
        }
    }

    override fun onDestroy() {
        appUpdates?.release()
        // Home closing rather than turning: the old data stores' listeners go
        if (!isChangingConfigurations) {
            graph.workoutStores.destroy()
            graph.templateStores.destroy()
            graph.planStores.destroy()
            graph.authStores.destroy()
        }
        super.onDestroy()
    }

    private fun navigate(destination: Destination) = graph.navigator.open(this, destination)
}
