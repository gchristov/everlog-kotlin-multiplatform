package com.everlog.android.workout.exercisegroups

import com.everlog.android.workoutbuilder.data.WorkoutBuilderDefaults
import com.everlog.android.common.navigation.NavigationExtras
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.workoutbuilder.data.domain.toDtos
import com.everlog.android.exercise.data.domain.toExercise
import com.everlog.android.common.design.R as DesignR
import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.RecyclerView
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto
import com.everlog.android.workoutbuilder.data.model.SetType
// import icepick.State
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.exercise.data.navigation.ExerciseDetails
import com.everlog.android.workoutbuilder.data.navigation.ExercisePicker
import com.everlog.android.exercise.data.navigation.ExerciseTab
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.workoutbuilder.data.navigation.SetTypePicker
import com.everlog.android.common.navigation.openForResult
import com.everlog.android.workout.exercisegroups.adapter.ExerciseGroupCreateAdapter
import com.everlog.android.workout.exercisegroups.adapter.ExerciseGroupCreateHeaderAdapter
import com.everlog.android.workout.exercisegroups.adapter.changeSetType
import com.everlog.android.workout.exercisegroups.adapter.ensureEqualSets
import com.everlog.android.workout.exercisegroups.adapter.getCommonExerciseTime
import com.everlog.android.workout.exercisegroups.adapter.isWithOnlyOneExercise
import com.everlog.android.workout.exercisegroups.adapter.setCommonSettings
import com.everlog.android.workout.exercisegroups.adapter.ExerciseGroupCreateHeader
import com.everlog.android.workout.dialog.AppDialogs

abstract class PresenterCreateExerciseGroups<T : MvpViewCreateExerciseGroups>(
    private val navigator: Navigator,
    private val analytics: Analytics,
    private val settings: UserSettings,
) : BaseActivityPresenter<T>() {

    // @State
    @JvmField
    var mChangesMade = false
    // @State
    @JvmField
    var mSelectedGroups = ArrayList<ExerciseGroupDto>()
    // @State
    @JvmField
    var mSelectedGroup: ExerciseGroupDto? = null
    // @State
    @JvmField
    var mSelectedCommonRestTimeSeconds = ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS
    // @State
    @JvmField
    var mSelectedCommonExerciseTimeSeconds = 0 // -1 - mixed, 0 - not set, >0 is the value
    // IcePick doesn't like the LinkedHashMap here so it will be a known bug that selection doesn't persist if activity is killed.
    // By the exercise's uuid, as its sets change while it's selected, which changes what it equals.
    internal var mSelectedExercises = LinkedHashMap<String?, Selected>()

    internal val mAdapter = RecyclerAdapter()
    private val mGroupSettingsDataListManager = DataListManager<ExerciseGroupCreateHeader>(mAdapter)
    internal val mGroupsDataListManager = DataListManager<ExerciseGroupDto>(mAdapter)

    override fun init() {
        super.init()
        setupListView()
    }

    override fun onReady() {
        setupState()
        observeSaveClick()
        observeAddClick()
        observeSelectionCancelClick()
        observeSelectionInfoClick()
        observeSelectionLinkClick()
        observeSelectionDeleteClick()
        checkEditingGroups()
        loadWorkoutSettings()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        // Persist the order of the exercises
        buildExerciseGroups()
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressedConsumed(): Boolean {
        return when {
            mSelectedExercises.isNotEmpty() -> {
                handleSelectionCancel()
                true
            }
            mChangesMade -> {
                observeDiscard()
                true
            }
            else -> super.onBackPressedConsumed()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        ExercisePicker.result(requestCode, resultCode, data)?.let { handleExerciseGroupsSelected(it.toDtos()) }
        SetTypePicker.result(requestCode, resultCode, data)?.let { handleEditSetType(it) }
        mSelectedGroup = null
    }

    internal fun getListAdapter(): RecyclerAdapter {
        return mAdapter
    }

    internal fun isInSelectionMode(): Boolean {
        return mSelectedExercises.isNotEmpty()
    }

    internal open fun allowSetCompletion(): Boolean {
        return false
    }

    internal open fun allowSetTemplates(): Boolean {
        return true
    }

    internal open fun allowWorkoutOptions(): Boolean {
        return true
    }

    // Observers

    private fun observeSaveClick() {
        subscriptions.add(mvpView.onClickSave()
                .compose(applyUISchedulers())
                .subscribe {
                    handleSave()
                })
    }

    private fun observeAddClick() {
        subscriptions.add(mvpView.onClickAdd()
                .compose(applyUISchedulers())
                .subscribe { mvpView.getActivity()?.let { navigator.openForResult(it, ExercisePicker) } })
    }

    private fun observeRestTimeConfirm() {
        subscriptions.add(mvpView.showPickerDuration(mSelectedCommonRestTimeSeconds, if (!allowSetTemplates()) AppDialogs.DurationPickerDialogType.REST_TIME else AppDialogs.DurationPickerDialogType.REST_TIME_REQUIRED)
                .compose(applyUISchedulers())
                .subscribe({ value: Int ->
                    mSelectedCommonRestTimeSeconds = value
                    analytics.log("set_rest_time_modified", "value" to value)
                    changesMade(false)
                    loadWorkoutSettings()
                }) { throwable: Throwable? -> handleError(throwable) } )
    }

    private fun observeExerciseTimeConfirm() {
        val default = if (mSelectedCommonExerciseTimeSeconds <= 0) WorkoutBuilderDefaults.EXERCISE_TIME_SECONDS else mSelectedCommonExerciseTimeSeconds
        subscriptions.add(mvpView.showPickerDuration(default, if (!allowSetTemplates()) AppDialogs.DurationPickerDialogType.EXERCISE_TIME else AppDialogs.DurationPickerDialogType.EXERCISE_TIME_REQUIRED)
                .compose(applyUISchedulers())
                .subscribe({ value: Int ->
                    mSelectedCommonExerciseTimeSeconds = value
                    analytics.log("set_required_time_modified", "value" to value)
                    changesMade(false)
                    // Force the exercise time to all sets
                    buildExerciseGroups()
                    mAdapter.notifyDataSetChanged()
                    loadWorkoutSettings()
                }) { throwable: Throwable? -> handleError(throwable) } )
    }

    private fun observeSelectionCancelClick() {
        subscriptions.add(mvpView.onClickSelectionCancel()
                .compose(applyUISchedulers())
                .subscribe {
                    handleSelectionCancel()
                })
    }

    private fun observeSelectionInfoClick() {
        subscriptions.add(mvpView.onClickSelectionInfo()
                .compose(applyUISchedulers())
                .subscribe {
                    if (mSelectedExercises.isNotEmpty()) {
                        context?.let { navigator.open(it, ExerciseDetails(mSelectedExercises.values.first().exercise.exercise!!.toExercise(), ExerciseTab.Info)) }
                    }
                })
    }

    private fun observeSelectionLinkClick() {
        subscriptions.add(mvpView.onClickSelectionLink()
                .compose(applyUISchedulers())
                .subscribe {
                    mvpView.getActivity()?.let { navigator.openForResult(it, SetTypePicker(mSelectedExercises.size)) }
                })
    }

    private fun observeSelectionDeleteClick() {
        subscriptions.add(mvpView.onClickSelectionDelete()
                .compose(applyUISchedulers())
                .subscribe {
                    handleSelectionDelete()
                })
    }

    private fun observeDiscard() {
        subscriptions.add(mvpView.showDestructivePrompt(DesignR.string.discard_title, DesignR.string.discard_prompt, DesignR.string.discard, DesignR.string.cancel)
                .compose(applyUISchedulers())
                .subscribe({ action: Int ->
                    if (action == DialogInterface.BUTTON_POSITIVE) {
                        mvpView.setViewResult(Activity.RESULT_CANCELED)
                        mvpView.closeScreen()
                    }
                }) { throwable: Throwable? -> handleError(throwable) } )
    }

    // Loading

    protected fun loadExistingGroupsData(items: List<ExerciseGroupDto>) {
        mGroupsDataListManager.clear()
        mGroupsDataListManager.addAll(items)
        mSelectedGroups.clear()
        mSelectedGroups.addAll(items)
        checkOnboarding(true)
        if (items.isNotEmpty()) {
            // Rest time (all groups have the same rest time)
            mSelectedCommonRestTimeSeconds = items.first().restTimeSeconds
            loadWorkoutSettings()
        }
    }

    private fun loadWorkoutSettings() {
        // Recalculate exercise time
        var selectedTime: Int? = null
        mSelectedGroups.forEach {
            if (selectedTime == null) {
                // Initial state
                selectedTime = it.getCommonExerciseTime(allowSetTemplates())
            } else if (selectedTime != it.getCommonExerciseTime(allowSetTemplates())) {
                // Safely return -1 if content is mixed
                selectedTime = -1
                return@forEach
            }
        }
        mSelectedCommonExerciseTimeSeconds = selectedTime ?: mSelectedCommonExerciseTimeSeconds
        // Refresh settings in list
        mGroupSettingsDataListManager.clear()
        if (allowWorkoutOptions()) {
            val settingsHeader = ExerciseGroupCreateHeader(mSelectedCommonRestTimeSeconds, mSelectedCommonExerciseTimeSeconds, mSelectedCommonExerciseTimeSeconds == -1)
            mGroupSettingsDataListManager.add(settingsHeader)
        }
        mAdapter.notifyDataSetChanged()
    }

    // Handlers

    private fun handleSave() {
        buildExerciseGroups()
        performSave(mSelectedGroups)
    }

    protected open fun performSave(exerciseGroups: ArrayList<ExerciseGroupDto>) {
        val intent = Intent()
        intent.putExtra(NavigationExtras.EXERCISE_GROUPS, exerciseGroups)
        mvpView.setViewResult(Activity.RESULT_OK, intent)
        mvpView.closeScreen()
    }

    protected open fun handleExerciseGroupsSelected(groups: List<ExerciseGroupDto>) {
        groups.forEach { group ->
            // Add common group settings
            group.exercises.forEach { routineExercise ->
                if (allowWorkoutOptions()) {
                    // Required exercise time
                    routineExercise.setCommonSettings(mSelectedCommonExerciseTimeSeconds, allowSetTemplates())
                }
            }
            mGroupsDataListManager.add(group)
            mSelectedGroups.add(group)
        }
        analytics.log("routine_exercise_group_added")
        mvpView.scrollToBottom()
        checkOnboarding(false)
        changesMade(true)
    }

    private fun handleEditSetType(type: SetType) {
        if (mSelectedGroup == null) {
            mergeSelection(type)
        } else {
            mSelectedGroup?.changeSetType(type)
        }
        changesMade(true)
    }

    private fun handleSelectionCancel() {
        mSelectedExercises.clear()
        refreshGroupSelection()
    }

    private fun handleSelectionDelete() {
        mSelectedExercises.values.forEach { (exercise, group) ->
            if (group.isWithOnlyOneExercise()) {
                mGroupsDataListManager.remove(group)
                mSelectedGroups.remove(group)
            } else {
                group.exercises.remove(exercise)
                if (group.isWithOnlyOneExercise()) {
                    // Make sure sets with one exercise have appropriate type
                    group.changeSetType(SetType.SINGLE)
                }
            }
        }
        handleSelectionCancel()
        loadWorkoutSettings()
        changesMade(false)
    }

    protected fun buildExerciseGroups() {
        mSelectedGroups.clear()
        for (i in 0 until mGroupsDataListManager.count) {
            val group = mGroupsDataListManager[i]
            if (allowWorkoutOptions()) {
                // Required rest time
                group.restTimeSeconds = mSelectedCommonRestTimeSeconds
                // Required exercise time, only if it's not mixed
                group.setCommonSettings(mSelectedCommonExerciseTimeSeconds, allowSetTemplates())
            }
            mSelectedGroups.add(mGroupsDataListManager[i])
        }
    }

    protected open fun changesMade(refreshList: Boolean) {
        mChangesMade = true
        if (refreshList) {
            mAdapter.notifyDataSetChanged()
        }
    }

    private fun checkEditingGroups() {
        val groups = mvpView.getItemsToEdit()
        if (groups != null
                && groups.isNotEmpty()
                && mSelectedGroups.isEmpty() // This state gets saved so if it's empty here it means we never had a state loaded
        ) {
            loadExistingGroupsData(groups)
        }
    }

    // Selection

    private fun mergeSelection(type: SetType) {
        val newGroup = ExerciseGroupDto.buildDefault(type)
        var first: ExerciseGroupDto? = null
        mSelectedExercises.values.forEach { (exercise, group) ->
            if (first == null) {
                // Keep track of first item
                first = group
            }
            newGroup.exercises.add(exercise)
        }
        newGroup.ensureEqualSets()
        // Add new group at the position of the first linked exercise to make it easier for the user
        val insertIndex = mGroupsDataListManager.indexOf(first)
        if (insertIndex >= 0) {
            mGroupsDataListManager.add(insertIndex, newGroup)
            mSelectedGroups.add(insertIndex, newGroup)
            handleSelectionDelete()
        }
    }

    private fun refreshGroupSelection(refreshList: Boolean? = true) {
        mvpView?.toggleContextToolbar(mSelectedExercises.isNotEmpty(), mSelectedExercises.size)
        if (refreshList == true) {
            mAdapter.notifyDataSetChanged()
        }
        changesMade(false)
    }

    private fun toggleSelectedExercise(exercise: RoutineExerciseDto, group: ExerciseGroupDto) {
        if (mSelectedExercises.containsKey(exercise.uuid)) {
            mSelectedExercises.remove(exercise.uuid)
        } else {
            mSelectedExercises[exercise.uuid] = Selected(exercise, group)
        }
    }

    // Onboarding

    private fun checkOnboarding(atTop: Boolean) {
        mvpView?.getOnboardingController()?.setAtTop(atTop)
        mvpView?.getOnboardingController()?.checkOnboarding()
    }

    // Timer

    internal open fun setTimerStarted(exercise: RoutineExerciseDto, set: SetDto) {
        // No-op
    }

    internal open fun setTimerChanged(exercise: RoutineExerciseDto, set: SetDto) {
        // No-op
    }

    // Set changes

    internal open fun setCompleted(group: ExerciseGroupDto?) {
        // No-op
    }

    internal open fun setAdded(group: ExerciseGroupDto) {
        // No-op
    }

    // Setup

    private fun setupState() {
        mGroupsDataListManager.clear()
        mGroupsDataListManager.addAll(mSelectedGroups)
    }

    internal open fun setupListView() {
        // Group settings
        mAdapter.addDataManager(mGroupSettingsDataListManager)
        mAdapter.registerBinder(ExerciseGroupCreateHeaderAdapter.Binder(object : ExerciseGroupCreateHeaderAdapter.OnExerciseGroupCreateHeaderListener {
            override fun onItemClicked(item: ExerciseGroupCreateHeader, position: Int) {}

            override fun onRestTimeClick() {
                observeRestTimeConfirm()
            }

            override fun onExerciseTimeClick() {
                observeExerciseTimeConfirm()
            }
        }))
        // Exercise groups
        mAdapter.addDataManager(mGroupsDataListManager)
        mAdapter.registerBinders(ExerciseGroupCreateAdapter(analytics, settings, navigator).build(ExerciseGroupCreateAdapter.Builder()
                .setTouchHelper(mAdapter.itemTouchHelper)
                .setAllowSetCompletion(allowSetCompletion())
                .setAllowSetTemplates(allowSetTemplates())
                .setListener(object : ExerciseGroupCreateAdapter.OnExerciseGroupListener {
                    override fun onGroupEdited() {
                        changesMade(false)
                        loadWorkoutSettings()
                    }

                    override fun onGroupDeleted(group: ExerciseGroupDto) {
                        mGroupsDataListManager.remove(group)
                        loadWorkoutSettings()
                    }

                    override fun onClickExercise(group: ExerciseGroupDto, exercise: RoutineExerciseDto) {
                        val wasNotInSelectMode = !hasSelections()
                        toggleSelectedExercise(exercise, group)
                        val isNotInSelectMode = !hasSelections()
                        refreshGroupSelection(wasNotInSelectMode || isNotInSelectMode)
                    }

                    override fun hasSelections(): Boolean {
                        return mSelectedExercises.isNotEmpty()
                    }

                    override fun isSelected(exercise: RoutineExerciseDto): Boolean {
                        return mSelectedExercises.containsKey(exercise.uuid)
                    }

                    override fun onStartTimer(exercise: RoutineExerciseDto, set: SetDto) {
                        setTimerStarted(exercise, set)
                    }

                    override fun onTimeChanged(exercise: RoutineExerciseDto, set: SetDto) {
                        setTimerChanged(exercise, set)
                    }

                    override fun onSetCompleted(group: ExerciseGroupDto) {
                        setCompleted(group)
                    }

                    override fun onSetAdded(group: ExerciseGroupDto) {
                        setAdded(group)
                    }
                })))
    }
}

class DefaultPresenterCreateExerciseGroups(
    navigator: Navigator,
    analytics: Analytics,
    settings: UserSettings,
) : PresenterCreateExerciseGroups<MvpViewCreateExerciseGroups>(navigator, analytics, settings) {
    override fun allowWorkoutOptions(): Boolean {
        return false
    }

    override fun allowSetTemplates(): Boolean {
        return false
    }
}

internal data class Selected(val exercise: RoutineExerciseDto, val group: ExerciseGroupDto)
