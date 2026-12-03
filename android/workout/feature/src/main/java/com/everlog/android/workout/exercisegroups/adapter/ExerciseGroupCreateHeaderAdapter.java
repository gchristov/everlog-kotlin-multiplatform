package com.everlog.android.workout.exercisegroups.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ahamed.multiviewadapter.ItemBinder;
import com.ahamed.multiviewadapter.ItemViewHolder;
import com.everlog.android.workout.R;
import com.everlog.android.workout.databinding.RowHeaderExerciseGroupCreateBinding;
import com.everlog.android.common.kotlin.format.FormatUtils;
import com.everlog.android.common.mvp.list.OnListItemListener;
import com.everlog.android.workout.exercisegroups.adapter.ExerciseGroupCreateHeader;

public class ExerciseGroupCreateHeaderAdapter {

    public static class Binder extends ItemBinder<ExerciseGroupCreateHeader, ViewHolder> {

        private final OnExerciseGroupCreateHeaderListener mListener;

        public Binder(OnExerciseGroupCreateHeaderListener listener) {
            this.mListener = listener;
        }

        @Override
        public ViewHolder create(LayoutInflater inflater, ViewGroup parent) {
            return new ViewHolder(inflater.inflate(R.layout.row_header_exercise_group_create, parent, false), mListener);
        }

        @Override
        public boolean canBindData(Object item) {
            return item instanceof ExerciseGroupCreateHeader;
        }

        @Override
        public void bind(ViewHolder holder, ExerciseGroupCreateHeader item) {
            holder.render(item);
        }
    }

    static class ViewHolder extends ItemViewHolder<ExerciseGroupCreateHeader> {

        private final RowHeaderExerciseGroupCreateBinding binding;
        private final OnExerciseGroupCreateHeaderListener mListener;

        ViewHolder(View itemView, OnExerciseGroupCreateHeaderListener listener) {
            super(itemView);
            this.mListener = listener;
            binding = RowHeaderExerciseGroupCreateBinding.bind(itemView);
        }

        // Render

        protected void render(ExerciseGroupCreateHeader item) {
            binding.restTimeLbl.setText(FormatUtils.formatRestTime(item.getRestTimeSeconds()));
            binding.exerciseTimeLbl.setText(FormatUtils.formatExerciseTime(item.getExerciseTimeSeconds(), item.getExerciseTimeMixed()));
            // Clicks
            binding.restTimeBtn.setOnClickListener(view -> {
                mListener.onRestTimeClick();
            });
            binding.exerciseTimeBtn.setOnClickListener(view -> {
                mListener.onExerciseTimeClick();
            });
        }
    }

    public interface OnExerciseGroupCreateHeaderListener extends OnListItemListener<ExerciseGroupCreateHeader> {
        void onRestTimeClick();
        void onExerciseTimeClick();
    }
}
