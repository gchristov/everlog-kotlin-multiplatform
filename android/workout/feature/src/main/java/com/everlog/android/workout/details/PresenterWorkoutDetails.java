package com.everlog.android.workout.details;

import com.everlog.android.common.navigation.RatePrompt;
import com.everlog.android.exercise.data.domain.ExerciseMapperKt;
import com.everlog.android.workoutbuilder.data.domain.ExerciseGroupMapperKt;
import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup;
import com.everlog.android.workout.data.domain.WorkoutMapperKt;
import com.everlog.android.template.data.RoutineChangesKt;
import com.everlog.android.workout.data.WorkoutChangesKt;
import com.everlog.android.exercise.data.navigation.ExerciseDetails;
import com.everlog.android.workout.data.navigation.ShareWorkout;
import com.everlog.android.workoutbuilder.data.navigation.ExerciseGroupsEditor;
import com.everlog.android.common.navigation.NavigatorKt;
import com.everlog.android.common.navigation.Navigator;
import com.everlog.android.common.analytics.Analytics;
import com.everlog.android.template.data.session.OngoingPlanRepository;
import com.everlog.android.workout.WorkoutStats;
import com.everlog.android.settings.data.UserSettings;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.TextUtils;

import com.ahamed.multiviewadapter.DataListManager;
import com.ahamed.multiviewadapter.RecyclerAdapter;
import com.everlog.android.template.data.store.TemplateStores;
import com.everlog.android.workout.R;
import com.everlog.android.common.data.store.OnStoreItemsListener;
import com.everlog.android.workout.data.store.DocStoreWorkoutLoadedEvent;
import com.everlog.android.workout.data.store.WorkoutStores;
import com.everlog.android.template.data.model.RoutineDto;
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto;
import com.everlog.android.workout.data.model.WorkoutDto;
import com.everlog.android.common.mvp.activity.BaseActivityPresenter;
import com.everlog.android.common.kotlin.Utils;
import com.everlog.android.workoutbuilder.ui.summary.ExerciseGroupSummaryAdapter;
import com.everlog.android.exercise.data.navigation.ExerciseTab;
import com.google.firebase.firestore.SetOptions;

import org.apache.commons.lang3.SerializationUtils;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import kotlin.Unit;

public class PresenterWorkoutDetails extends BaseActivityPresenter<MvpViewWorkoutDetails> {

    private final UserSettings settings;
    private final Analytics analytics;
    private final Navigator navigator;
    private final WorkoutStats stats;
    private final OngoingPlanRepository ongoingPlan;
    private final WorkoutStores workoutStores;
    private final TemplateStores templateStores;

    // From the workout loading. Lets the congrats banner, shown about 0.5s in, play before Play's rating
    // dialog covers the screen.
    private static final long RATE_PROMPT_DELAY_MILLIS = 3500;

    private WorkoutDto toEdit;
    private boolean mLoadedItemOnce;

    public PresenterWorkoutDetails(UserSettings settings, Analytics analytics, Navigator navigator, WorkoutStats stats, OngoingPlanRepository ongoingPlan,
                                   WorkoutStores workoutStores, TemplateStores templateStores) {
        this.settings = settings;
        this.analytics = analytics;
        this.navigator = navigator;
        this.stats = stats;
        this.ongoingPlan = ongoingPlan;
        this.workoutStores = workoutStores;
        this.templateStores = templateStores;
    }
    private boolean mBackPressed;
    private boolean mChangesMade;
    private final RecyclerAdapter mAdapter = new RecyclerAdapter();
    private final DataListManager<Object> mDataListManager = new DataListManager<>(mAdapter);

    @Override
    public void init() {
        super.init();
        setupListView();
    }

    @Override
    public void onReady() {
        setupEditedItem();
        observeSaveAsRoutineClick();
        observeDeleteClick();
        observeShareClick();
        loadWorkout();
    }

    @Override
    public void detachView() {
        workoutStores.workoutStore().destroy();
        super.detachView();
    }

    @Override
    public boolean onBackPressedConsumed() {
        mBackPressed = true;
        if (getMvpView().isJustFinished() && !toEdit.getFromRoutine()) {
            // Check if user wants to save session to their workouts
            observeSaveAsRoutineConfirm();
        } else {
            saveChangesAndCloseScreen();
        }
        return true;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        List<ExerciseGroup> picked = ExerciseGroupsEditor.Companion.result(requestCode, resultCode, data);
        List<ExerciseGroupDto> edited = picked == null ? null : ExerciseGroupMapperKt.toDtos(picked);
        if (edited != null) {
            handleEditExercises(edited);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onWorkoutLoaded(DocStoreWorkoutLoadedEvent event) {
        if (isAttachedToView()) {
            if (event.getError() != null) {
                handleError(event.getError());
            } else {
                if (!mLoadedItemOnce || event.isHasPendingWrites()) {
                    toEdit = event.getItem();
                    loadViewData();
                    if (getMvpView().isJustFinished() && !mLoadedItemOnce) {
                        Utils.runWithDelay(() -> {
                            handleCheckWeeklyGoalComplete();
                        }, 500);
                        RatePrompt ratePrompt = WorkoutRatePrompt.forFinished(toEdit, RATE_PROMPT_DELAY_MILLIS);
                        if (ratePrompt != null) {
                            navigator.open(getMvpView().getActivity(), ratePrompt);
                        }
                    }
                }
                mLoadedItemOnce = true;
            }
        }
    }

    RecyclerAdapter getListAdapter() {
        return mAdapter;
    }

    // Observers

    private void observeShareClick() {
        subscriptions.add(getMvpView().onClickShare()
                .compose(applyUISchedulers())
                .subscribe(action -> {
                    analytics.log("workout_details_shared");
                    navigator.open(getMvpView().getActivity(), new ShareWorkout(WorkoutMapperKt.toWorkout(toEdit)));
                }, throwable -> handleError(throwable)));
    }

    private void observeSaveAsRoutineClick() {
        subscriptions.add(getMvpView().onClickSaveAsRoutine()
                .compose(applyUISchedulers())
                .subscribe(action -> handleSaveAsRoutine(), throwable -> handleError(throwable)));
    }

    private void observeSaveAsRoutineConfirm() {
        subscriptions.add(getMvpView().showPrompt(R.string.workout_details_save_title, R.string.workout_details_save_prompt, R.string.workout_details_save_title, com.everlog.android.common.design.R.string.no_thanks)
                .compose(applyUISchedulers())
                .subscribe(action -> {
                    if (action == DialogInterface.BUTTON_POSITIVE) {
                        handleSaveAsRoutine();
                    } else {
                        // This happens only after pressing BACK so safely close the screen.
                        saveChangesAndCloseScreen();
                    }
                }, throwable -> handleError(throwable)));
    }

    private void observeDeleteClick() {
        subscriptions.add(getMvpView().onClickDelete()
                .compose(applyUISchedulers())
                .subscribe(action -> {
                    observeDeleteConfirm(toEdit);
                }, throwable -> handleError(throwable)));
    }

    private void observeDeleteConfirm(WorkoutDto workout) {
        subscriptions.add(getMvpView().showDestructivePrompt(com.everlog.android.common.design.R.string.delete_title, com.everlog.android.common.design.R.string.delete_prompt, com.everlog.android.common.design.R.string.delete, com.everlog.android.common.design.R.string.cancel)
                .compose(applyUISchedulers())
                .subscribe(action -> {
                    if (action == DialogInterface.BUTTON_POSITIVE) {
                        analytics.log("workout_details_deleted");
                        deleteWorkout(workout);
                    }
                }, throwable -> handleError(throwable)));
    }

    private void observeEditNameConfirm() {
        subscriptions.add(getMvpView().showStringPrompt(toEdit.getName(), WorkoutTextField.Name)
                .compose(applyUISchedulers())
                .subscribe(newName -> {
                    toEdit.setName(newName);
                    mAdapter.notifyDataSetChanged();
                    changesMade();
                }));
    }

    private void observeEditDateConfirm() {
        subscriptions.add(getMvpView().showDatePrompt(toEdit.getCompletedDateAsDate())
                .onBackpressureBuffer()
                .compose(applyUISchedulers())
                .subscribe(date -> {
                    if (!WorkoutDatesKt.isFuture(date)) {
                        WorkoutChangesKt.setCompletedDateAsDate(toEdit, date);
                        mAdapter.notifyDataSetChanged();
                        changesMade();
                    } else {
                        getMvpView().showToast(R.string.workout_details_date_future_error);
                    }
                }));
    }

    private void observeEditNoteConfirm() {
        subscriptions.add(getMvpView().showStringPrompt(toEdit.getNote(), WorkoutTextField.Note)
                .compose(applyUISchedulers())
                .subscribe(note -> {
                    toEdit.setNote(TextUtils.isEmpty(note) ? null : note);
                    mAdapter.notifyDataSetChanged();
                    changesMade();
                }));
    }

    // Loading

    private void loadWorkout() {
        loadViewData();
        // Listen for item changes
        workoutStores.workoutStore().getItem(toEdit.getUuid());
    }

    private void loadViewData() {
        // Show routine immediately
        getMvpView().loadItemDetails(toEdit);
        mDataListManager.clear();
        mDataListManager.add(toEdit);
        mDataListManager.addAll(toEdit.getExerciseGroups());
        mAdapter.notifyDataSetChanged();
        handleCheckEmptyState();
    }

    // Saving

    private void deleteWorkout(WorkoutDto workout) {
        workoutStores.workoutStore().delete(workout);
        getMvpView().closeScreen();
    }

    private void saveChangesAndCloseScreen() {
        if (TextUtils.isEmpty(toEdit.getName())) {
            getMvpView().showToast(com.everlog.android.common.design.R.string.create_routine_error_no_title);
        } else {
            if (mChangesMade) {
                workoutStores.workoutStore().create(toEdit, SetOptions.merge());
                getMvpView().showToast(com.everlog.android.common.design.R.string.create_routine_saved);
            }
        }
        getMvpView().closeScreen();
    }

    private void changesMade() {
        mChangesMade = true;
        getMvpView().showSaveChangesTick();
    }

    // Handlers

    private void handleSaveAsRoutine() {
        analytics.log("workout_details_saved_as_routine");
        analytics.log("routine_created");
        // Save routine
        RoutineDto toSave = SerializationUtils.clone(toEdit).getRoutine();
        RoutineChangesKt.convertPerformedStats(toSave);
        templateStores.routineStore().create(toSave, SetOptions.merge());
        // Replace routine for ongoing plan
        ongoingPlan.replaceRoutine(toSave);
        getMvpView().showToast(R.string.workout_details_save_success);
        if (mBackPressed) {
            // If we are coming from the BACK workflow, safely close the screen.
            saveChangesAndCloseScreen();
        }
    }

    private void handleCheckEmptyState() {
        getMvpView().toggleEmptyViewVisible(mDataListManager.isEmpty());
    }

    private void handleCheckWeeklyGoalComplete() {
        // Fetch all workouts.
        workoutStores.workoutsStore().getItems(new OnStoreItemsListener<WorkoutDto>() {

            @Override
            public void onItemsLoaded(List<WorkoutDto> items, boolean fromCache) {
                stats.workoutsThisWeek(items, workoutsThisWeek -> {
                        if (isAttachedToView()) {
                            if (getMvpView().performingFromPlan()) {
                                getMvpView().showWorkoutCompleteCongrats();
                            } else if (settings.weeklyWorkoutsGoal() == workoutsThisWeek) {
                                getMvpView().showWeeklyGoalCompleteCongrats();
                            } else {
                                getMvpView().showWorkoutCompleteCongrats();
                            }
                        }
                    return Unit.INSTANCE;
                }, throwable -> {
                    handleError(throwable);
                    return Unit.INSTANCE;
                });
            }

            @Override
            public void onItemsLoadingError(Throwable throwable) {
                handleError(throwable);
            }
        });
    }

    private void handleEditExercises(List<ExerciseGroupDto> groups) {
        toEdit.setExerciseGroups(groups);
        loadViewData();
        changesMade();
    }

    // Setup

    private void setupListView() {
        mAdapter.addDataManager(mDataListManager);
        mAdapter.registerBinders(new WorkoutDetailsStatsAdapter.Binder(settings.weightUnit(), new WorkoutDetailsStatsAdapter.OnWorkoutDetailsStatsListener() {
            @Override
            public void onClickEditName(WorkoutDto workout) {
                analytics.log("workout_details_name_modified");
                observeEditNameConfirm();
            }

            @Override
            public void onClickEditDate(WorkoutDto workout) {
                analytics.log("workout_details_date_modified");
                observeEditDateConfirm();
            }

            @Override
            public void onClickEditNote(WorkoutDto workout) {
                analytics.log("workout_details_notes_modified");
                observeEditNoteConfirm();
            }

            @Override
            public void onClickEditExercises(WorkoutDto workout) {
                analytics.log("workout_details_exercises_modified");
                NavigatorKt.openForResult(navigator, getMvpView().getActivity(), new ExerciseGroupsEditor(ExerciseGroupMapperKt.toExerciseGroups(workout.getExerciseGroups())));
            }

            @Override
            public void onItemClicked(WorkoutDto item, int position) {}
        }), new ExerciseGroupSummaryAdapter().build(new ExerciseGroupSummaryAdapter.Builder()
                .setShowTemplates(false)
                .setWeightUnit(settings.weightUnit())
                .setOnExerciseClicked((context, exercise) -> {
                    navigator.open(context, new ExerciseDetails(ExerciseMapperKt.toExercise(exercise), ExerciseTab.Info));
                    return Unit.INSTANCE;
                })
        ));
    }

    private void setupEditedItem() {
        toEdit = getMvpView().getItemToEdit();
    }
}