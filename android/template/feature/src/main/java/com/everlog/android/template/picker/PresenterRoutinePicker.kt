package com.everlog.android.template.picker

import android.app.Activity
import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.openForResult
import com.everlog.android.template.R
import com.everlog.android.template.TemplateExtras
import com.everlog.android.template.TemplateRequestCodes
import com.everlog.android.template.data.canBePerformed
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.navigation.TemplateEditor
import com.everlog.android.template.data.store.ColStoreRoutinesLoadedEvent
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.template.picker.RoutinePickerAdapter
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import rx.Observable
import java.util.*

class PresenterRoutinePicker(
    private val navigator: Navigator,
    private val stores: TemplateStores,
) : BaseActivityPresenter<MvpViewRoutinePicker>() {

    private var listAdapter: RecyclerAdapter? = null
    private var mDataListManager: DataListManager<RoutineDto>? = null

    override fun init() {
        super.init()
        setupListView()
    }

    override fun onReady() {
        observeAddRoutineClick()
        loadRoutines()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == TemplateRequestCodes.EDIT) {
            if (resultCode == Activity.RESULT_OK && data != null && data.hasExtra(TemplateExtras.ROUTINE)) {
                handlePickRoutine(Objects.requireNonNull(data.getSerializableExtra(TemplateExtras.ROUTINE)) as RoutineDto)
                return
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun shouldCloseOnWorkoutStart(): Boolean {
        return true
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onRoutinesLoaded(event: ColStoreRoutinesLoadedEvent) {
        if (isAttachedToView) {
            if (event.error != null) {
                mvpView?.toggleLoadingOverlay(false)
                handleCheckEmptyState()
                handleError(event.error)
            } else {
                mDataListManager?.clear()
                mDataListManager?.addAll(event.items)
                if (!event.isFromCache) {
                    mvpView?.toggleLoadingOverlay(false)
                    listAdapter?.notifyDataSetChanged()
                    handleCheckEmptyState()
                } else if (mDataListManager?.isEmpty == false) {
                    mvpView?.toggleLoadingOverlay(false)
                    handleCheckEmptyState()
                }
            }
        }
    }

    internal fun getListAdapter(): RecyclerAdapter? {
        return listAdapter
    }

    // Observers

    private fun observeAddRoutineClick() {
        subscriptions.add(Observable.merge(mvpView.onClickAddRoutine(), mvpView.onClickEmptyAction())
                .compose(applyUISchedulers())
                .subscribe { handleAddRoutine() })
    }

    // Loading

    private fun loadRoutines() {
        if (mDataListManager?.isEmpty == true) {
            mvpView?.toggleLoadingOverlay(true)
        }
        // Load initial items
        stores.routinesStore().getItems()
    }

    // Handlers

    private fun handleCheckEmptyState() {
        mvpView?.toggleEmptyState(mDataListManager?.isEmpty ?: true)
    }

    private fun handlePickRoutine(routine: RoutineDto) {
        if (routine.canBePerformed()) {
            val i = Intent()
            i.putExtra(TemplateExtras.ROUTINE, routine)
            mvpView?.setViewResult(Activity.RESULT_OK, i)
            mvpView?.closeScreen()
        } else {
            mvpView?.showOK(R.string.routines_cannot_perform_title, R.string.routines_cannot_perform_prompt)
        }
    }

    private fun handleAddRoutine() {
        mvpView.getActivity()?.let { navigator.openForResult(it, TemplateEditor(showDetailsOnSuccess = false)) }
    }

    // Setup

    private fun setupListView() {
        listAdapter = RecyclerAdapter()
        mDataListManager = DataListManager(listAdapter!!)
        listAdapter?.addDataManager(mDataListManager)
        listAdapter?.registerBinder(RoutinePickerAdapter.Binder { item: RoutineDto, _: Int -> handlePickRoutine(item) })
    }
}