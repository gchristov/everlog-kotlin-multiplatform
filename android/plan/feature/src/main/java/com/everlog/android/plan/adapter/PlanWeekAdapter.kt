package com.everlog.android.plan.adapter

import com.everlog.android.common.design.R as DesignR
import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.ahamed.multiviewadapter.ItemBinder
import com.ahamed.multiviewadapter.ItemViewHolder
import com.everlog.android.plan.R
import com.everlog.android.plan.data.getTotalWorkouts
import com.everlog.android.plan.data.isValid
import com.everlog.android.plan.data.model.PlanWeekDto
import com.everlog.android.plan.databinding.RowPlanWeekBinding
import com.everlog.android.plan.ui.R as PlanUiR
import com.everlog.android.common.mvp.list.OnListItemListener
import com.everlog.android.common.mvp.view.showPopupMenu

class PlanWeekAdapter {

    class Binder(private val listener: OnPlanWeekListener) : ItemBinder<PlanWeekDto, ViewHolder>() {

        override fun create(inflater: LayoutInflater, parent: ViewGroup): ViewHolder {
            return ViewHolder(inflater.inflate(R.layout.row_plan_week, parent, false), listener)
        }

        override fun canBindData(item: Any): Boolean {
            return item is PlanWeekDto
        }

        override fun bind(holder: ViewHolder, item: PlanWeekDto) {
            holder.render()
        }
    }

    class ViewHolder(itemView: View, private val listener: OnPlanWeekListener) : ItemViewHolder<PlanWeekDto>(itemView) {

        private val binding = RowPlanWeekBinding.bind(itemView)

        private fun openMenu() {
            showPopupMenu(binding.menuBtn, build = { inflate(R.menu.menu_row_plan_week) }) {
                when (it.itemId) {
                    R.id.action_duplicate -> listener.onClickDuplicate(item, absoluteAdapterPosition)
                    R.id.action_delete -> listener.onClickDelete(item, absoluteAdapterPosition)
                }
            }
        }

        // Render

        fun render() {
            renderWeek()
            // Clicks
            itemView.setOnClickListener {
                listener.onItemClicked(item, absoluteAdapterPosition)
            }
            binding.menuBtn.setOnClickListener {
                openMenu()
            }
        }

        private fun renderWeek() {
            val workouts = item.getTotalWorkouts()
            binding.titleField.text = String.format("Week %d", absoluteAdapterPosition + 1)
            binding.detailsLbl.text = if (item.isValid()) itemView.context.resources.getQuantityString(R.plurals.workouts, workouts, workouts) else itemView.context.getText(PlanUiR.string.tap_to_setup)
            binding.detailsLbl.setTypeface(null, if (item.isValid()) Typeface.NORMAL else Typeface.ITALIC)
            binding.detailsLbl.setTextColor(ContextCompat.getColor(itemView.context, if (item.isValid()) DesignR.color.gray_5 else DesignR.color.gray_3))
        }
    }

    interface OnPlanWeekListener : OnListItemListener<PlanWeekDto> {
        fun onClickDuplicate(week: PlanWeekDto, position: Int)
        fun onClickDelete(week: PlanWeekDto, position: Int)
    }
}