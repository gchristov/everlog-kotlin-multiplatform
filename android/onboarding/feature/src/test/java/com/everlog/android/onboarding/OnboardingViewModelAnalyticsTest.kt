package com.everlog.android.onboarding

import arrow.core.Either
import com.everlog.android.common.test.FakeAnalytics
import com.everlog.android.common.test.FakeCoroutineDispatcher
import com.everlog.android.onboarding.data.RealBuildStarterRoutinesUseCase
import com.everlog.android.onboarding.data.RealSaveStarterRoutinesUseCase
import com.everlog.android.onboarding.data.StarterRoutineGenerator
import com.everlog.android.exercise.testfixtures.FakeExerciseRepository
import com.everlog.android.onboarding.OnboardingQuestions
import com.everlog.android.onboarding.OnboardingViewModel
import com.everlog.android.template.testfixtures.FakeRoutineRepository
import com.everlog.android.onboarding.testfixtures.exerciseLibrary
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.IOException

class OnboardingViewModelAnalyticsTest {

    private val analytics = FakeAnalytics()
    private val exerciseRepository = FakeExerciseRepository()
    private val routineRepository = FakeRoutineRepository()

    private fun viewModel() = OnboardingViewModel(
        dispatcher = FakeCoroutineDispatcher,
        buildStarterRoutinesUseCase = RealBuildStarterRoutinesUseCase(FakeCoroutineDispatcher, exerciseRepository),
        saveStarterRoutinesUseCase = RealSaveStarterRoutinesUseCase(FakeCoroutineDispatcher, routineRepository),
        settings = FakeOnboardingSettings(),
        analytics = analytics,
        now = { 0L },
    )

    // Every question answered with these, so the exercise library can hold the week they build
    private fun OnboardingViewModel.answerAll() {
        onOptionSelect(OnboardingQuestions.Units, OnboardingQuestions.Kilograms)
        onSubmit()
        onDaysSelect(OnboardingQuestions.Days, 3)
        onSubmit()
        onOptionSelect(OnboardingQuestions.Where, OnboardingQuestions.Gym)
        onSubmit()
        onSkip()
        onOptionSelect(OnboardingQuestions.Goal, OnboardingQuestions.BuildMuscle)
        onSubmit()
    }

    private fun libraryForAnswers() {
        val answers = viewModel().run {
            onStart()
            answerAll()
            state.value.answers
        }
        exerciseRepository.globalExercises = Either.Right(exerciseLibrary(StarterRoutineGenerator.generate(OnboardingQuestions.starterProfile(answers))))
        analytics.events.clear()
    }

    @Test
    fun `logs each step viewed once and each answer`() {
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.answerAll()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_viewed step=welcome",
            "onboarding_step_completed step=welcome",
            "onboarding_step_viewed step=units",
            "onboarding_step_completed step=units value=kg",
            "onboarding_step_viewed step=days",
            "onboarding_step_completed step=days value=3",
            "onboarding_step_viewed step=where",
            "onboarding_step_completed step=where value=gym",
            "onboarding_step_viewed step=experience",
            "onboarding_step_skipped step=experience",
            "onboarding_step_viewed step=goal",
            "onboarding_step_completed step=goal value=muscle",
        ).inOrder()
    }

    @Test
    fun `editing an answer logs the edit, not the question again`() {
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.onOptionSelect(OnboardingQuestions.Units, OnboardingQuestions.Kilograms)
        viewModel.onSubmit()
        analytics.events.clear()

        viewModel.onEdit(OnboardingQuestions.Units)
        viewModel.onOptionSelect(OnboardingQuestions.Units, OnboardingQuestions.Pounds)
        viewModel.onSubmit()

        assertThat(analytics.logged()).containsExactly("onboarding_question_reopened step=units", "onboarding_question_edited step=units value=lb").inOrder()
    }

    @Test
    fun `skip setup logs the prompt and where it finished`() {
        val viewModel = viewModel()
        viewModel.onSkipSetup()
        viewModel.onKeepGoing()
        viewModel.onStart()
        viewModel.onSkipSetup()
        viewModel.onConfirmSkipSetup()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_viewed step=welcome",
            "onboarding_skip_prompt_shown step=welcome",
            "onboarding_skip_prompt_cancelled step=welcome",
            "onboarding_step_completed step=welcome",
            "onboarding_step_viewed step=units",
            "onboarding_skip_prompt_shown step=units",
            "onboarding_finished outcome=skipped step=units routines=0",
        ).inOrder()
        assertThat(viewModel.state.value.finished).isTrue()
    }

    @Test
    fun `looks good logs building, the reveal, saving and the starter templates outcome`() {
        libraryForAnswers()
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.answerAll()
        analytics.events.clear()

        viewModel.onBuild()
        viewModel.onBuildShown()
        viewModel.onRoutineToggle(1)
        viewModel.onLooksGood()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_viewed step=building",
            "onboarding_step_completed step=building",
            "onboarding_step_viewed step=reveal",
            "onboarding_template_toggled open=true",
            "onboarding_step_completed step=reveal value=looks_good",
            "onboarding_step_viewed step=saving",
            "onboarding_step_completed step=saving",
            "onboarding_finished outcome=starter_templates step=saving routines=3",
        ).inOrder()
    }

    @Test
    fun `build my own template logs the own template outcome`() {
        libraryForAnswers()
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.answerAll()
        viewModel.onBuild()
        viewModel.onBuildShown()
        analytics.events.clear()

        viewModel.onBuildOwn()
        viewModel.onRoutineBuilderOpened()
        viewModel.onOwnRoutineSaved()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_completed step=reveal value=build_own",
            "onboarding_finished outcome=own_template step=reveal routines=1",
        ).inOrder()
    }

    @Test
    fun `a failed build logs the failure, the retry and the skip`() {
        exerciseRepository.globalExercises = Either.Left(IOException("Offline"))
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.answerAll()
        analytics.events.clear()

        viewModel.onBuild()
        viewModel.onRetryBuild()
        viewModel.onSkipBuild()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_viewed step=building",
            "onboarding_step_failed step=building",
            "onboarding_step_retried step=building",
            "onboarding_step_failed step=building",
            "onboarding_step_skipped step=building",
            "onboarding_finished outcome=skipped step=building routines=0",
        ).inOrder()
    }

    @Test
    fun `a failed save logs the failure and the skip`() {
        libraryForAnswers()
        routineRepository.saveRoutines = Either.Left(IOException("Offline"))
        val viewModel = viewModel()
        viewModel.onStart()
        viewModel.answerAll()
        viewModel.onBuild()
        viewModel.onBuildShown()
        analytics.events.clear()

        viewModel.onLooksGood()
        viewModel.onRetrySave()
        viewModel.onSkipSave()

        assertThat(analytics.logged()).containsExactly(
            "onboarding_step_completed step=reveal value=looks_good",
            "onboarding_step_viewed step=saving",
            "onboarding_step_failed step=saving",
            "onboarding_step_retried step=saving",
            "onboarding_step_failed step=saving",
            "onboarding_step_skipped step=saving",
            "onboarding_finished outcome=skipped step=saving routines=0",
        ).inOrder()
    }
}
