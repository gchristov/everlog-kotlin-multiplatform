package com.everlog.data.migration;

import com.everlog.android.template.data.RoutineChangesKt;
import com.everlog.android.workout.data.WorkoutChangesKt;
import com.everlog.data.datastores.AppDatastore;
import com.everlog.android.common.data.store.OnStoreItemsListener;
import com.everlog.android.common.data.model.RoutineDto;
import com.everlog.android.common.data.model.exercise.ExerciseDto;
import com.everlog.android.common.data.model.workout.WorkoutDto;
import com.everlog.managers.firebase.FirestorePathManager;
import com.google.firebase.firestore.SetOptions;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import timber.log.Timber;

public class MultiPartUpdateExercise implements Migration {

    private static final String TAG = "MultiPartUpdateExercise";

    private static MigrationThread mPreviousMigration;

    private ExerciseDto changedExercise;

    public MultiPartUpdateExercise(ExerciseDto changedExercise) {
        this.changedExercise = changedExercise;
    }

    @Override
    public void migrate(@NotNull FirestorePathManager pathManager) {
        if (mPreviousMigration != null) {
            mPreviousMigration.cancel();
        }
        mPreviousMigration = new MigrationThread(changedExercise);
        mPreviousMigration.start();
    }

    private static class MigrationThread extends Thread {

        private ExerciseDto mChangedExercise;
        private boolean mIsCancelled;

        MigrationThread(ExerciseDto changedExercise) {
            this.mChangedExercise = changedExercise;
        }

        public void cancel() {
            mIsCancelled = true;
        }

        @Override
        public void run() {
            Timber.tag(TAG).i("Starting migration in background");
            if (mChangedExercise != null) {
                migrateRoutines(mChangedExercise);
                migrateHistory(mChangedExercise);
            } else {
                Timber.tag(TAG).e("Missing user or exercise");
            }
        }

        private void migrateRoutines(ExerciseDto changedExercise) {
            Timber.tag(TAG).i("Running routines migration");
            AppDatastore.routinesStore().getItems(new OnStoreItemsListener<RoutineDto>() {

                @Override
                public void onItemsLoaded(List<RoutineDto> items, boolean fromCache) {
                    for (RoutineDto routine : items) {
                        if (mIsCancelled) {
                            Timber.tag(TAG).i("Cancelled");
                            return;
                        }
                        if (RoutineChangesKt.updateExercise(routine, changedExercise)) {
                            Timber.tag(TAG).d("Found matching routine, saving");
                            AppDatastore.routineStore().create(routine, SetOptions.merge());
                        }
                    }
                    Timber.tag(TAG).i("Finished routines migration");
                }

                @Override
                public void onItemsLoadingError(Throwable throwable) {
                    Timber.tag(TAG).e("Failed to fetch routines: error=%s", throwable.getMessage());
                }
            });
        }

        private void migrateHistory(ExerciseDto changedExercise) {
            Timber.tag(TAG).i("Running history migration");
            AppDatastore.workoutsStore().getItems(new OnStoreItemsListener<WorkoutDto>() {

                @Override
                public void onItemsLoaded(List<WorkoutDto> items, boolean fromCache) {
                    for (WorkoutDto workout : items) {
                        if (mIsCancelled) {
                            Timber.tag(TAG).i("Cancelled");
                            return;
                        }
                        if (WorkoutChangesKt.updateExercise(workout, changedExercise)) {
                            Timber.tag(TAG).d("Found matching history item, saving");
                            AppDatastore.workoutStore().create(workout, SetOptions.merge());
                        }
                    }
                    Timber.tag(TAG).i("Finished history migration");
                }

                @Override
                public void onItemsLoadingError(Throwable throwable) {
                    Timber.tag(TAG).e("Failed to fetch history: error=%s", throwable.getMessage());
                }
            });
        }
    }
}
