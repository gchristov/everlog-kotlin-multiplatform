package com.everlog.android.template.settype;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ahamed.multiviewadapter.ItemBinder;
import com.ahamed.multiviewadapter.ItemViewHolder;
import com.everlog.android.template.R;
import com.everlog.android.workoutbuilder.data.model.SetType;
import com.everlog.android.common.mvp.list.OnListItemListener;
import com.everlog.android.template.settype.SetTypeSummaryView;

public class SetTypeAdapter {

    public static class Binder extends ItemBinder<SetType, ViewHolder> {

        private final OnListItemListener<SetType> mListener;
        private int mSelectedExercisesCount;

        public Binder(OnListItemListener<SetType> actionListener) {
            this.mListener = actionListener;
        }

        public void setSelectedExercisesCount(int count) {
            this.mSelectedExercisesCount = count;
        }

        @Override
        public ViewHolder create(LayoutInflater inflater, ViewGroup parent) {
            return new ViewHolder(inflater.inflate(R.layout.row_set_type, parent, false));
        }

        @Override
        public void bind(ViewHolder holder, SetType item) {
            holder.setItem(item, mSelectedExercisesCount);
            holder.itemView.setOnClickListener(v -> mListener.onItemClicked(item, holder.getAbsoluteAdapterPosition()));
        }

        @Override
        public boolean canBindData(Object item) {
            return item instanceof SetType;
        }
    }

    static class ViewHolder extends ItemViewHolder<SetType> {

        SetTypeSummaryView mSetTypeView;

        private int mSelectedExercisesCount;
        private SetType item;

        ViewHolder(View itemView) {
            super(itemView);
            mSetTypeView = itemView.findViewById(R.id.setTypeView);
        }

        public void setItem(SetType item, int selectedExercisesCount) {
            this.item = item;
            this.mSelectedExercisesCount = selectedExercisesCount;
            renderSet();
            renderSelection();
        }

        // Render

        private void renderSet() {
            mSetTypeView.setSetType(item);
        }

        private void renderSelection() {
            itemView.setAlpha(item.canBeSelected(mSelectedExercisesCount) ? 1f : 0.4f);
        }
    }
}
