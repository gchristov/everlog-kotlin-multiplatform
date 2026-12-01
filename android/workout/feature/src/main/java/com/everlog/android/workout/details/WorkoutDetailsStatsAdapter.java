package com.everlog.android.workout.details;

import com.everlog.android.workout.data.WorkoutStatsKt;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ahamed.multiviewadapter.ItemBinder;
import com.ahamed.multiviewadapter.ItemViewHolder;
import com.everlog.android.common.kotlin.DateExtKt;
import com.everlog.android.common.kotlin.format.StatsFormatUtils;
import com.everlog.android.common.mvp.list.OnListItemListener;
import com.everlog.android.common.kotlin.WeightUnit;
import com.everlog.android.workout.R;
import com.everlog.android.common.data.model.workout.WorkoutDto;
import com.everlog.android.workout.databinding.RowHeaderWorkoutDetailsBinding;
import com.everlog.android.common.kotlin.format.WeightFormatKt;

public class WorkoutDetailsStatsAdapter {

    public static class Binder extends ItemBinder<WorkoutDto, ViewHolder> {

        private final WeightUnit mWeightUnit;
        private final OnWorkoutDetailsStatsListener mListener;

        public Binder(WeightUnit weightUnit, OnWorkoutDetailsStatsListener listener) {
            this.mWeightUnit = weightUnit;
            this.mListener = listener;
        }

        @Override
        public ViewHolder create(LayoutInflater inflater, ViewGroup parent) {
            return new ViewHolder(inflater.inflate(R.layout.row_header_workout_details, parent, false), mWeightUnit, mListener);
        }

        @Override
        public boolean canBindData(Object item) {
            return item instanceof WorkoutDto;
        }

        @Override
        public void bind(ViewHolder holder, WorkoutDto item) {
            holder.setItem(item);
        }
    }

    static class ViewHolder extends ItemViewHolder<WorkoutDto> {

        private final RowHeaderWorkoutDetailsBinding binding;
        private final WeightUnit mWeightUnit;
        private final OnWorkoutDetailsStatsListener mListener;

        ViewHolder(View itemView, WeightUnit weightUnit, OnWorkoutDetailsStatsListener listener) {
            super(itemView);
            this.mWeightUnit = weightUnit;
            this.mListener = listener;
            binding = RowHeaderWorkoutDetailsBinding.bind(itemView);
            setupClickListeners();
        }

        private void setupClickListeners() {
            binding.nameBtn.setOnClickListener(v -> onClickEditName(getItem()));
            binding.dateBtn.setOnClickListener(v -> onClickEditDate(getItem()));
            binding.notesBtn.setOnClickListener(v -> onClickEditNotes(getItem()));
            binding.exercisesBtn.setOnClickListener(v -> onClickEditExercises(getItem()));
        }

        void onClickEditName(WorkoutDto item) {
            if (mListener != null) {
                mListener.onClickEditName(item);
            }
        }

        void onClickEditDate(WorkoutDto item) {
            if (mListener != null) {
                mListener.onClickEditDate(item);
            }
        }

        void onClickEditNotes(WorkoutDto item) {
            if (mListener != null) {
                mListener.onClickEditNote(item);
            }
        }

        void onClickEditExercises(WorkoutDto item) {
            if (mListener != null) {
                mListener.onClickEditExercises(item);
            }
        }

        public void setItem(WorkoutDto item) {
            renderStats(item);
            renderWorkout(item);
        }

        // Render

        private void renderWorkout(WorkoutDto item) {
            binding.workoutName.setText(item.getName());
            binding.dateLbl.setText(DateExtKt.workoutFormatted(item.getCompletedDateAsDate()));
            binding.noteLbl.setText(item.getNote());
        }

        private void renderStats(WorkoutDto item) {
            // Duration
            binding.totalTimeSummary.setSummary(StatsFormatUtils.Companion.formatTimeStatsLabel(WorkoutStatsKt.getDurationMillis(item)), getContext().getString(com.everlog.android.common.kotlin.R.string.hour), getContext().getString(com.everlog.android.common.design.R.string.workout_details_duration));
            // Weight
            float weight = WorkoutStatsKt.getTotalWeight(item, mWeightUnit);
            binding.totalWeightSummary.setVisibility(weight > 0 ? View.VISIBLE : View.GONE);
            binding.totalWeightSummary.setSummary(StatsFormatUtils.Companion.formatWeightStatsLabel(weight), WeightFormatKt.weightUnitAbbreviation(mWeightUnit), getContext().getString(com.everlog.android.common.design.R.string.weight));
            binding.maxWeightSummary.setVisibility(weight > 0 ? View.VISIBLE : View.GONE);
            binding.maxWeightSummary.setSummary(StatsFormatUtils.Companion.formatWeightStatsLabel(WorkoutStatsKt.getMaxWeight(item, mWeightUnit)), WeightFormatKt.weightUnitAbbreviation(mWeightUnit), getContext().getString(com.everlog.android.common.design.R.string.workout_details_max_weight));
            // Exercises
            binding.exercisesSummary.setVisibility(weight > 0 ? View.GONE : View.VISIBLE);
            binding.exercisesSummary.setSummary(WorkoutStatsKt.getTotalExercises(item) + "", null, getContext().getString(com.everlog.android.common.design.R.string.exercises_title));
            // Separators
            binding.maxWeightSeparator.setVisibility(weight > 0 ? View.VISIBLE : View.GONE);
        }

        private Context getContext() {
            return itemView.getContext();
        }
    }

    public interface OnWorkoutDetailsStatsListener extends OnListItemListener<WorkoutDto> {

        void onClickEditName(WorkoutDto workout);

        void onClickEditDate(WorkoutDto workout);

        void onClickEditNote(WorkoutDto workout);

        void onClickEditExercises(WorkoutDto workout);
    }
}
