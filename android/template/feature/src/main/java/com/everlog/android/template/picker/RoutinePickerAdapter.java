package com.everlog.android.template.picker;

import com.everlog.android.template.data.RoutineStatsKt;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ahamed.multiviewadapter.ItemBinder;
import com.ahamed.multiviewadapter.ItemViewHolder;
import com.everlog.android.template.data.model.RoutineDto;
import com.everlog.android.workoutbuilder.ui.format.SummaryFormatKt;
import com.everlog.android.template.databinding.RowRoutinePickerBinding;
import com.everlog.android.common.mvp.list.OnListItemListener;

public class RoutinePickerAdapter {

    public static class Binder extends ItemBinder<RoutineDto, ViewHolder> {

        private final OnListItemListener<RoutineDto> mListener;

        public Binder(OnListItemListener<RoutineDto> actionListener) {
            this.mListener = actionListener;
        }

        @Override
        public ViewHolder create(LayoutInflater inflater, ViewGroup parent) {
            return new ViewHolder(inflater.inflate(com.everlog.android.template.R.layout.row_routine_picker, parent, false));
        }

        @Override
        public boolean canBindData(Object item) {
            return item instanceof RoutineDto;
        }

        @Override
        public void bind(ViewHolder holder, RoutineDto item) {
            holder.setItem(item);
            holder.itemView.setOnClickListener(v -> {
                if (mListener != null) {
                    mListener.onItemClicked(item, holder.getAbsoluteAdapterPosition());
                }
            });
        }
    }

    static class ViewHolder extends ItemViewHolder<RoutineDto> {

        private final RowRoutinePickerBinding binding;

        ViewHolder(View itemView) {
            super(itemView);
            binding = RowRoutinePickerBinding.bind(itemView);
        }

        public void setItem(RoutineDto item) {
            renderSummary(item);
            renderPickerMode();
        }

        private void renderPickerMode() {
            binding.rightArrow.setVisibility(View.VISIBLE);
        }

        private void renderSummary(RoutineDto item) {
            binding.routineName.setText(item.getName());
            binding.routineSummary.setText(SummaryFormatKt.routineSummary(binding.getRoot().getContext(), RoutineStatsKt.getTotalExercises(item), RoutineStatsKt.getTotalSets(item)));
        }
    }
}
