package com.everlog.android.template.details

import com.everlog.android.common.analytics.Analytics
import android.content.DialogInterface
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.openForResult
import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.exercise.data.navigation.ExerciseDetails
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.template.R
import com.everlog.android.template.data.canBePerformed
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.navigation.TemplateEditor
import com.everlog.android.template.data.session.OngoingPlanRepository
import com.everlog.android.template.data.store.DocStoreRoutineLoadedEvent
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.template.data.toRoutine
import com.everlog.android.workout.data.navigation.StartWorkout
import com.everlog.android.workoutbuilder.ui.summary.ExerciseGroupSummaryAdapter
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

open class PresenterRoutineDetails<T : MvpViewRoutineDetails>(
    private val settings: UserSettings,
    private val analytics: Analytics,
    private val navigator: Navigator,
    private val ongoingPlan: OngoingPlanRepository,
    private val stores: TemplateStores,
) : BaseActivityPresenter<T>() {

    private var toEdit: RoutineDto? = null
    private var loadedItemOnce = false
    @JvmField
    protected val mAdapter = RecyclerAdapter()
    @JvmField
    protected val mDataListManager = DataListManager<Any>(mAdapter)

    override fun init() {
        super.init()
        setupListView()
    }

    override fun onReady() {
        setupEditedItem()
        observeEditClick()
        observeDeleteClick()
        observePerformClick()
        loadRoutine()
    }

    override fun shouldCloseOnWorkoutStart(): Boolean {
        return true
    }

    override fun detachView() {
        stores.routineStore().destroy()
        super.detachView()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onRoutineLoaded(event: DocStoreRoutineLoadedEvent) {
        if (isAttachedToView) {
            if (event.error != null) {
                handleError(event.error)
            } else {
                if (!loadedItemOnce || event.isHasPendingWrites) {
                    toEdit = event.item
                    loadViewData()
                }
                loadedItemOnce = true
            }
        }
    }

    fun getListAdapter(): RecyclerAdapter {
        return mAdapter
    }

    // Observers

    private fun observeEditClick() {
        subscriptions.add(mvpView.onClickEdit()
                .compose(applyUISchedulers())
                .subscribe {
                    mvpView.getActivity()?.let { navigator.openForResult(it, TemplateEditor(toEdit?.toRoutine(), showDetailsOnSuccess = false)) }
                })
    }

    private fun observeDeleteClick() {
        subscriptions.add(mvpView.onClickDelete()
                .compose(applyUISchedulers())
                .subscribe {
                    if (toEdit != null) {
                        observeDeleteConfirm(toEdit!!)
                    }
                })
    }

    private fun observeDeleteConfirm(routine: RoutineDto) {
        subscriptions.add(mvpView.showDestructivePrompt(DesignR.string.delete_title, DesignR.string.delete_prompt, DesignR.string.delete, DesignR.string.cancel)
                .compose(applyUISchedulers())
                .subscribe { action: Int ->
                    if (action == DialogInterface.BUTTON_POSITIVE) {
                        handleDeleteRoutine(routine)
                    }
                })
    }

    private fun observePerformClick() {
        subscriptions.add(mvpView.onClickPerform()
                .compose(applyUISchedulers())
                .subscribe {
                    if (toEdit?.canBePerformed() == true) {
                        mvpView.getActivity()?.let { navigator.open(it, StartWorkout(toEdit!!.toRoutine(), performingFromPlan())) }
                    } else {
                        mvpView.showOK(R.string.routines_cannot_perform_title, R.string.routines_cannot_perform_prompt)
                    }
                })
    }

    // Loading

    private fun loadRoutine() {
        loadViewData()
        // Listen for item changes
        stores.routineStore().getItem(toEdit!!.uuid)
    }

    protected open fun loadViewData() {
        // Show routine immediately
        mvpView?.loadItemDetails(toEdit!!)
        mDataListManager.clear()
        mDataListManager.addAll(toEdit!!.exerciseGroups)
        mAdapter.notifyDataSetChanged()
        handleCheckEmptyState()
    }

    // Handlers

    private fun handleCheckEmptyState() {
        mvpView?.toggleEmptyViewVisible(mDataListManager.isEmpty)
    }

    private fun handleDeleteRoutine(routine: RoutineDto) {
        stores.routineStore().delete(routine)
        analytics.log("routine_deleted")
        // Replace routine for ongoing plan
        ongoingPlan.removeRoutine(routine)
        mvpView?.closeScreen()
    }

    protected open fun performingFromPlan(): Boolean {
        return false
    }

    // Setup

    protected open fun setupListView() {
        mAdapter.addDataManager(mDataListManager)
        mAdapter.registerBinders(ExerciseGroupSummaryAdapter().build(ExerciseGroupSummaryAdapter.Builder()
                .setShowTemplates(true)
                .setWeightUnit(settings.weightUnit())
                .setOnExerciseClicked { context, exercise -> navigator.open(context, ExerciseDetails(exercise.toExercise())) }
        ))
    }

    private fun setupEditedItem() {
        toEdit = mvpView.getItemToEdit()
    }
}