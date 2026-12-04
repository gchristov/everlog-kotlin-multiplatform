package com.everlog.android.plan.create

import com.everlog.android.common.analytics.Analytics
import com.everlog.android.template.data.toDto
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.DialogInterface
import android.content.Intent
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.Utils
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.mvp.util.KeyboardUtils
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.template.data.navigation.TemplatePicker
import com.everlog.android.common.navigation.openForResult
import com.everlog.android.plan.data.addNewWeek
import com.everlog.android.plan.duplicatePreviousWeek
import com.everlog.android.plan.duplicateWeek
import com.everlog.android.plan.hasWeeksWithWorkouts
import com.everlog.android.plan.removeWeek
import com.everlog.android.plan.PlanExtras
import com.everlog.android.plan.PlanRequestCodes
import com.everlog.android.plan.R
import com.everlog.android.plan.ui.PlanDayAdapter
import com.everlog.android.plan.adapter.PlanWeekAdapter
import com.everlog.android.plan.ui.applyProLock
import com.everlog.android.plan.cover.CoverImagePickerActivity
import com.everlog.android.plan.data.PlanBroadcasts
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.model.PlanDayDto
import com.everlog.android.plan.data.model.PlanWeekDto
import com.everlog.android.plan.data.store.DocStorePlanLoadedEvent
import com.everlog.android.plan.data.store.PlanStores
import com.everlog.android.plan.details.PlanDetailsActivity
import com.google.firebase.firestore.SetOptions
import com.imagepick.dialog.PickerDialog
// import icepick.State
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class PresenterCreatePlan(
    private val planProgress: PlanProgress,
    private val session: UserSession,
    private val analytics: Analytics,
    private val navigator: Navigator,
    private val stores: PlanStores,
) : BaseActivityPresenter<MvpViewCreatePlan>() {


    // @State
    @JvmField
    var mChangesMade = false
    // @State
    @JvmField
    var mShowingPanel = CreatePlanActivity.Flow.INFO
    // @State
    @JvmField
    var toEdit: PlanDto? = null
    // @State
    @JvmField
    var mSelectedWeek: Int? = null
    // @State
    @JvmField
    var mSelectedDay: Int? = null
    // @State
    @JvmField
    var mInitialDataSet = false
    // @State
    @JvmField
    var mLoadedItemOnce = false
    private var mEditMode = false
    private var mSavePressed = false

    // Weeks

    private val mWeeksAdapter = RecyclerAdapter()
    private val mWeeksDataListManager = DataListManager<PlanWeekDto>(mWeeksAdapter)

    // Days

    private val mDaysAdapter = RecyclerAdapter()
    private val mDaysDataListManager = DataListManager<PlanDayDto>(mDaysAdapter)

    override fun init() {
        super.init()
        setupListViews()
    }

    override fun onReady() {
        setupEditedItem()
        setupState()
        observeDynamicChanges()
        observeSaveClick()
        observeCoverClick()
        observeWeeksClick()
        observeAddWeekClick()
        loadPlan()
    }

    override fun onBackPressedConsumed(): Boolean {
        if (!attemptBack()) {
            if (mChangesMade) {
                observeDiscard()
            } else {
                checkShouldDiscard()
            }
        }
        return true
    }

    override fun detachView() {
        stores.planStore().destroy()
        super.detachView()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == PlanRequestCodes.PICK_COVER_IMAGE) {
            if (resultCode == RESULT_OK) {
                val url = data?.getStringExtra(PlanExtras.COVER_IMAGE)
                handleImagePicked(url)
            }
            return
        }
        TemplatePicker.result(requestCode, resultCode, data)?.let { handleRoutinePicked(it.toDto()) }
        super.onActivityResult(requestCode, resultCode, data)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onPlanLoaded(event: DocStorePlanLoadedEvent) {
        if (isAttachedToView) {
            mvpView?.toggleLoadingOverlay(false)
            if (event.error != null) {
                handleError(event.error)
            } else {
                if (!mLoadedItemOnce || event.isHasPendingWrites) {
                    toEdit = event.item
                    if (planProgress.isOngoing(toEdit)) {
                        toEdit = planProgress.ongoingPlan()
                    }
                }
                loadViewData()
                mLoadedItemOnce = true
            }
        }
    }

    internal fun getWeeksListAdapter(): RecyclerAdapter? {
        return mWeeksAdapter
    }

    internal fun getDaysListAdapter(): RecyclerAdapter? {
        return mDaysAdapter
    }

    // Observers

    private fun observeAddWeekClick() {
        subscriptions.add(mvpView.onClickAddWeek()
                .compose(applyUISchedulers())
                .subscribe {
                    if (toEdit != null) {
                        handleAddWeek()
                    }
                })
    }

    private fun observeWeeksClick() {
        subscriptions.add(mvpView.onClickWeeks()
                .compose(applyUISchedulers())
                .subscribe {
                    KeyboardUtils.hideKeyboard(mvpView?.getActivity())
                    if (toEdit != null) {
                        if (canShowWeeksList()) {
                            showWeeks()
                        } else {
                            val week = toEdit?.weeks?.first()
                            showDays(week, 0)
                        }
                    }
                })
    }

    private fun canShowWeeksList(): Boolean {
        return toEdit?.hasWeeksWithWorkouts() == true || toEdit?.weeks?.size!! > 1
    }

    private fun observeCoverClick() {
        subscriptions.add(mvpView.onClickCover()
                .compose(applyUISchedulers())
                .subscribe {
                    if (toEdit != null) {
                        if (toEdit?.imageUrl != null) {
                            handleChangeImage()
                        } else {
                            mvpView?.getActivity()?.let { it.startActivityForResult(CoverImagePickerActivity.launchIntent(it), PlanRequestCodes.PICK_COVER_IMAGE) }
                        }
                    }
                })
    }

    private fun observeDynamicChanges() {
        subscriptions.add(mvpView.onNameChanged()
                .filter { text -> text.toString() != toEdit?.name ?: "" }
                .compose(applyUISchedulers())
                .subscribe({ changesMade() }, { throwable -> handleError(throwable) }))
    }

    private fun observeDiscard() {
        subscriptions.add(mvpView.showDestructivePrompt(DesignR.string.discard_title, DesignR.string.discard_prompt, DesignR.string.discard, DesignR.string.cancel)
                .compose(applyUISchedulers())
                .subscribe({ action ->
                    if (action == DialogInterface.BUTTON_POSITIVE) {
                        checkShouldDiscard()
                    }
                }, { throwable -> handleError(throwable) }))
    }

    private fun observeSaveClick() {
        subscriptions.add(mvpView.onClickSave()
                .compose(applyUISchedulers())
                .subscribe {
                    if (toEdit != null) {
                        if (!attemptBack()) {
                            handleSavePlan()
                        }
                    }
                })
    }

    // Loading

    private fun loadPlan() {
        if (mEditMode) {
            mvpView?.toggleLoadingOverlay(true)
            // Listen for item changes
            stores.planStore().getItem(getPlanUuid())
        } else {
            // New plan is already created in firebase, so refresh UI
            mvpView?.toggleLoadingOverlay(false)
            loadViewData()
        }
    }

    private fun loadViewData() {
        mvpView?.loadPlanDetails(toEdit!!)
        Utils.runWithDelay({ mInitialDataSet = true }, 300)
    }

    private fun refreshInfo() {
        changesMade()
        loadViewData()
    }

    private fun refreshLists() {
        mWeeksAdapter.notifyDataSetChanged()
        mDaysAdapter.notifyDataSetChanged()
    }

    private fun getPlanUuid(): String {
        val uuid = mvpView.getItemToEditUuid()
        if (uuid != null) {
            return uuid
        }
        return toEdit!!.uuid!!
    }

    // Handlers

    private fun handleSavePlan() {
        KeyboardUtils.hideKeyboard(mvpView?.getActivity())
        val name = mvpView?.getPlanName()
        if (name?.isEmpty() == true) {
            mvpView?.showToast(R.string.create_plan_error_no_title)
        } else {
            savePlan()
        }
    }

    private fun savePlan() {
        if (mChangesMade) {
            // Save plan.
            val toSave = buildChangedItem()
            stores.planStore().create(toSave, SetOptions.merge())
            mvpView?.showToast(R.string.create_plan_saved)
            // Update local plan
            if (planProgress.isOngoing(toEdit)) {
                planProgress.setOngoingPlan(toEdit)
                sendBroadcast(Intent(PlanBroadcasts.CURRENT_PLAN_CHANGED))
            }
            if (mEditMode) {
                analytics.log("plan_modified")
            } else {
                analytics.log("plan_created")
                toEdit?.let { plan -> mvpView?.getActivity()?.let { it.startActivity(PlanDetailsActivity.launchIntent(it, plan)) } }
            }
        }
        mSavePressed = true
        mvpView?.closeScreen()
    }

    private fun handleImagePicked(url: String?) {
        toEdit?.imageUrl = url
        refreshInfo()
    }

    private fun changesMade() {
        toEdit?.name = mvpView.getPlanName()
        if (mInitialDataSet) {
            mChangesMade = true
        }
    }

    private fun handleChangeImage() {
        PickerDialog.withActivity(mvpView?.getActivity())
                .title(R.string.cover_picker_edit_image_title)
                .menuLayout(R.menu.menu_sheet_edit_cover_image)
                .actionListener { which ->
                    if (which == R.id.action_choose) {
                        mvpView?.getActivity()?.let { it.startActivityForResult(CoverImagePickerActivity.launchIntent(it), PlanRequestCodes.PICK_COVER_IMAGE) }
                    } else if (which == R.id.action_remove) {
                        handleImagePicked(null)
                    }
                }
                .show()
    }

    private fun handleAddWeek() {
        PickerDialog.withActivity(mvpView.getActivity())
                .title(R.string.create_plan_add_week_prompt)
                .menuLayout(R.menu.menu_sheet_plan_week_new)
                .actionListener { which ->
                    var week: PlanWeekDto? = null
                    if (which == R.id.action_copy_previous) {
                        week = toEdit?.duplicatePreviousWeek()
                    } else if (which == R.id.action_new) {
                        week = toEdit?.addNewWeek()
                    }
                    addWeek(week)
                }
                .show()
    }

    private fun handleRoutinePicked(routine: RoutineDto?) {
        toEdit!!.weeks[mSelectedWeek!!].getDays()[mSelectedDay!!].setRoutine(routine)
        refreshInfo()
        refreshLists()
        analytics.log("plan_week_day_set_routine")
    }

    private fun showPanel(flow: CreatePlanActivity.Flow, weekNumber: Int = -1) {
        mShowingPanel = flow
        mvpView?.togglePanel(flow, weekNumber)
    }

    private fun addWeek(week: PlanWeekDto?) {
        if (week != null) {
            mWeeksDataListManager.add(week)
            analytics.log("plan_week_added")
        } else {
            mvpView?.showToast(R.string.create_plan_error_max_weeks)
        }
        refreshInfo()
    }

    private fun deleteWeek(index: Int) {
        toEdit?.removeWeek(index)
        mWeeksDataListManager.remove(index)
        analytics.log("plan_week_deleted")
        mvpView?.showToast(R.string.create_plan_week_deleted)
        refreshInfo()
        Utils.runWithDelay({
            mWeeksAdapter.notifyDataSetChanged()
        }, 500)
    }

    private fun checkShouldDiscard() {
        if (!mSavePressed && !mEditMode) {
            stores.planStore().delete(toEdit!!)
            Utils.runWithDelay({
                closeScreen()
            }, 300)
        } else {
            closeScreen()
        }
    }

    private fun closeScreen() {
        mvpView?.setViewResult(Activity.RESULT_CANCELED)
        mvpView?.closeScreen()
    }

    // Panels

    private fun showInfo() {
        mSelectedDay = null
        mSelectedWeek = null
        showPanel(CreatePlanActivity.Flow.INFO)
    }

    private fun showWeeks() {
        mSelectedDay = null
        mSelectedWeek = null
        mWeeksDataListManager.clear()
        mWeeksDataListManager.addAll(toEdit?.weeks ?: ArrayList())
        mWeeksAdapter.notifyDataSetChanged()
        showPanel(CreatePlanActivity.Flow.WEEKS)
    }

    private fun showDays(week: PlanWeekDto?, weekIndex: Int) {
        mSelectedWeek = weekIndex
        mDaysDataListManager.clear()
        week?.applyProLock(session.user())
        mDaysDataListManager.addAll(week?.getDays() ?: ArrayList())
        mDaysAdapter.notifyDataSetChanged()
        showPanel(CreatePlanActivity.Flow.DAYS, weekIndex)
    }

    private fun attemptBack(): Boolean {
        return when (mShowingPanel) {
            CreatePlanActivity.Flow.DAYS -> {
                if (canShowWeeksList()) {
                    showWeeks()
                } else {
                    showInfo()
                }
                true
            }
            CreatePlanActivity.Flow.WEEKS -> {
                showInfo()
                true
            }
            else -> false
        }
    }

    // Item changes

    private fun buildChangedItem(): PlanDto {
        toEdit?.name = mvpView.getPlanName()
        return toEdit!!
    }

    // Setup

    private fun setupState() {
        if (mSelectedWeek != null) {
            showDays(toEdit!!.weeks[mSelectedWeek!!], mSelectedWeek!!)
        } else if (mShowingPanel == CreatePlanActivity.Flow.WEEKS) {
            showWeeks()
        }
    }

    private fun setupEditedItem() {
        val uuid = mvpView.getItemToEditUuid()
        mEditMode = uuid != null
        if (uuid == null) {
            /*
             We're not in edit mode so create a new plan. This approach is used because Intents can
             only have a limited amount of information passed and plans are estimated to have lots
             of days and workouts attached, which will definitely go over at some point.
            */
            if (toEdit == null) {
                toEdit = PlanDto.newPlan(session.requireUserId())
                stores.planStore().create(toEdit!!, SetOptions.merge())
            }
        }
    }

    private fun setupListViews() {
        // Weeks
        mWeeksAdapter.addDataManager(mWeeksDataListManager)
        mWeeksAdapter.registerBinder(PlanWeekAdapter.Binder(object : PlanWeekAdapter.OnPlanWeekListener {
            override fun onItemClicked(item: PlanWeekDto, position: Int) {
                showDays(item, position)
            }

            override fun onClickDuplicate(week: PlanWeekDto, position: Int) {
                addWeek(toEdit?.duplicateWeek(week))
            }

            override fun onClickDelete(week: PlanWeekDto, position: Int) {
                if (toEdit?.weeks?.size!! <= 1) {
                    mvpView?.showToast(R.string.create_plan_cannot_be_empty_prompt)
                } else {
                    deleteWeek(position)
                }
            }
        }))
        // Days
        mDaysAdapter.addDataManager(mDaysDataListManager)
        mDaysAdapter.registerBinder(PlanDayAdapter.Binder(analytics, navigator, session, object : PlanDayAdapter.OnPlanDayListener {
            override fun onClickChooseRoutine(day: PlanDayDto, position: Int) {
                mSelectedDay = position
                mvpView?.getActivity()?.let { navigator.openForResult(it, TemplatePicker) }
            }

            override fun onDayEdited() {
                changesMade()
            }

            override fun onItemClicked(item: PlanDayDto, position: Int) {}

            override fun onClickSkip(day: PlanDayDto) {}

            override fun onClickStart(day: PlanDayDto) {}
        }).setEdit(true))
    }
}