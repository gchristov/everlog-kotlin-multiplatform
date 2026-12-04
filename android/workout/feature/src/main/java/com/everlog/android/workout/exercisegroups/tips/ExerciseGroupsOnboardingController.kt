package com.everlog.android.workout.exercisegroups.tips

import com.everlog.android.common.kotlin.di.TestLab
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.everlog.android.workout.R
import com.everlog.android.workout.exercisegroups.tips.BaseOnboardingController
import com.everlog.android.workout.exercisegroups.tips.OnboardManager
import com.everlog.android.workout.exercisegroups.CreateExerciseGroupsActivity
import com.everlog.android.workout.exercisegroups.adapter.ExerciseGroupCreateAdapter
import com.getkeepsafe.taptargetview.TapTargetView
import kotlin.math.max

private const val SEEN_ONBOARD_GROUPS_OPTIONS_EXERCISE = "SEEN_ONBOARD_GROUPS_OPTIONS_EXERCISE"
private const val SEEN_ONBOARD_GROUPS_OPTIONS_SET = "SEEN_ONBOARD_GROUPS_OPTIONS_SET"

open class ExerciseGroupsOnboardingController<T : CreateExerciseGroupsActivity> constructor(context: T, private val tips: OnboardManager, testLab: TestLab): BaseOnboardingController<T>(context, testLab) {

    protected var mAtTop = true

    fun setAtTop(atTop: Boolean) {
        mAtTop = atTop
    }

    override fun doCheckOnboarding() {
        if (!onboardingViewsVisible()) {
            return
        }
        val targetOptionsExercise = getExerciseOptionsView()
        val targetOptionsSet = getSetOptionsView()
        if (!tips.seenOnboard(SEEN_ONBOARD_GROUPS_OPTIONS_EXERCISE) && targetOptionsExercise != null) {
            val target = buildTapTarget(targetOptionsExercise,
                    "Combine Exercises",
                    "Tap to combine two or more exercises into super-sets or to reorder",
                    1)
            if (showTarget(target, object : TapTargetView.Listener() {
                override fun onTargetClick(view: TapTargetView?) {
                    super.onTargetClick(view)
                    targetOptionsExercise.performClick()
                }
            })) {
                tips.setSeenOnboard(SEEN_ONBOARD_GROUPS_OPTIONS_EXERCISE, true)
            }
        } else if (!tips.seenOnboard(SEEN_ONBOARD_GROUPS_OPTIONS_SET) && targetOptionsSet != null) {
            val target = buildTapTarget(targetOptionsSet,
                    "Manage Sets",
                    "Tap to duplicate or delete sets",
                    1)
            if (showTarget(target, object : TapTargetView.Listener() {
                override fun onTargetClick(view: TapTargetView?) {
                    super.onTargetClick(view)
                    targetOptionsSet.performClick()
                }
            })) {
                tips.setSeenOnboard(SEEN_ONBOARD_GROUPS_OPTIONS_SET, true)
            }
        }
    }

    internal open fun onboardingViewsVisible(): Boolean {
        val list = getActivity().getListView()
        return !getActivity().isInSelectionMode()
                && list?.adapter?.itemCount ?: 0 > 0
    }

    private fun getSetOptionsView(): View? {
        val holder = getSetViewHolder()
        return holder?.findViewById(R.id.menuBtn)
    }

    private fun getExerciseOptionsView(): View? {
        val holder = getExerciseViewHolder()
        return holder?.binding?.exerciseImg
    }

    private fun getSelectExerciseView(): View? {
        val holder = getExerciseViewHolder()
        return holder?.binding?.exerciseContainer
    }

    private fun getExerciseGroupViewHolder(): ExerciseGroupCreateAdapter.GroupViewHolder? {
        val list = getActivity().getListView()
        var position = if (mAtTop) 0 else (list?.adapter?.itemCount ?: 0) - 1
        position = max(position, 0)
        list?.getChildAt(position)?.let {
            return list.getChildViewHolder(it) as? ExerciseGroupCreateAdapter.GroupViewHolder
        } ?: run {
            return null
        }
    }

    internal fun getSetViewHolder(): View? {
        val pager = getExerciseGroupViewHolder()?.getPager()
        var position = if (mAtTop) 0 else (pager?.adapter?.count ?: 0) - 1
        position = max(position, 0)
        return pager?.getChildAt(position)
    }

    internal fun getExerciseViewHolder(): ExerciseGroupCreateAdapter.ExerciseViewHolder? {
        val list = getSetViewHolder()?.findViewById<RecyclerView>(R.id.recyclerView)
        var position = if (mAtTop) 0 else (list?.adapter?.itemCount ?: 0) - 1
        position = max(position, 0)
        list?.getChildAt(position)?.let {
            return list.getChildViewHolder(it) as? ExerciseGroupCreateAdapter.ExerciseViewHolder
        } ?: run {
            return null
        }
    }
}
