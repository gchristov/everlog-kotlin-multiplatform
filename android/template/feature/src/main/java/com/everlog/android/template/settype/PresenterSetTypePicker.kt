package com.everlog.android.template.settype

import com.everlog.android.common.analytics.Analytics
import android.app.Activity.RESULT_OK
import android.content.Intent
import com.ahamed.multiviewadapter.DataListManager
import com.ahamed.multiviewadapter.RecyclerAdapter
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.format.ArrayResourceTypeUtils
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.navigation.FeedbackForm
import com.everlog.android.common.navigation.FeedbackSource
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.common.navigation.launcher
import com.everlog.android.template.R
import com.everlog.android.template.TemplateExtras
import com.everlog.android.template.settype.Footer
import com.everlog.android.template.settype.FooterAdapter
import com.everlog.android.template.settype.SetTypeAdapter
import com.everlog.android.workoutbuilder.data.model.SetType

class PresenterSetTypePicker(
    private val analytics: Analytics,
    private val navigator: Navigator,
) : BaseActivityPresenter<MvpViewSetTypePicker>() {

    private val feedback by lazy { mvpView.getActivity()?.let { navigator.launcher(it, FeedbackForm(FeedbackSource.SET_TYPES)) } }

    private var mBinder: SetTypeAdapter.Binder? = null
    private val mAdapter = RecyclerAdapter()
    private val mDataListManager = DataListManager<Any>(mAdapter)

    init {
        setupListView()
    }

    override fun onReady() {
        mBinder?.setSelectedExercisesCount(mvpView.getSelectedExercisesCount())
        loadSetTypes()
    }

    internal fun getListAdapter(): RecyclerAdapter {
        return mAdapter
    }

    // Loading

    private fun loadSetTypes() {
        val items = ArrayList<Any>()
        for (typeString in ArrayResourceTypeUtils.withSetTypes().types) {
            items.add(SetType.valueOf(typeString))
        }
        if (feedback != null) {
            items.add(Footer(R.string.select_set_type_footer, DesignR.string.exercises_footer_link))
        }
        mDataListManager.addAll(items)
    }

    // Handlers

    private fun handleSetTypeSelected(type: SetType) {
        if (type.canBeSelected(mvpView.getSelectedExercisesCount())) {
            analytics.log("set_type_selected", "type" to type?.name)
            val i = Intent()
            i.putExtra(TemplateExtras.SET_TYPE, type)
            mvpView.setViewResult(RESULT_OK, i)
            mvpView.closeScreen()
        } else {
            mvpView.showToast(R.string.select_set_type_error_exercises)
        }
    }

    private fun handleFooterClick() {
        feedback?.invoke()
    }

    // Setup

    private fun setupListView() {
        mAdapter.addDataManager(mDataListManager)
        mBinder = SetTypeAdapter.Binder { item, _ -> handleSetTypeSelected(item) }
        mAdapter.registerBinder(mBinder)
        mAdapter.registerBinder(FooterAdapter.Binder { _, _ -> handleFooterClick() })
    }
}