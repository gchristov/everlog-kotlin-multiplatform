package com.everlog.android.template.picker

import com.everlog.android.common.kotlin.di.SignedIn
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.template.R
import com.everlog.android.template.TemplateGraph
import com.everlog.android.template.TemplateScreenNames
import com.everlog.android.template.databinding.ActivityRoutinePickerBinding
import com.facebook.shimmer.ShimmerFrameLayout
import com.jakewharton.rxbinding.view.RxView
import rx.Observable

class RoutinePickerActivity : BaseActivity(), MvpViewRoutinePicker {

    private var mPresenter: PresenterRoutinePicker? = null
    private lateinit var binding: ActivityRoutinePickerBinding

    public override fun onActivityCreated() {
        setupInsets()
        setupTopBar()
        setupListView()
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val toolbarHeight = resources.getDimensionPixelSize(androidx.appcompat.R.dimen.abc_action_bar_default_height_material)

            binding.appBar.root.updatePadding(top = systemBars.top)
            binding.appBar.root.updateLayoutParams {
                height = toolbarHeight + systemBars.top
            }

            binding.recyclerView.updatePadding(
                bottom = systemBars.bottom + resources.getDimensionPixelSize(DesignR.dimen.footer_bottom_padding)
            )

            binding.addBtn.updateLayoutParams<android.widget.FrameLayout.LayoutParams> {
                bottomMargin = systemBars.bottom + resources.getDimensionPixelSize(DesignR.dimen.activity_margin)
            }

            insets
        }
    }

    public override fun getLayoutResId(): Int {
        return R.layout.activity_routine_picker
    }

    override fun getBindingView(): View? {
        binding = ActivityRoutinePickerBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun signedIn(): SignedIn = appGraph<TemplateGraph>().signedIn

    public override fun getAnalyticsScreenName(): String {
        return TemplateScreenNames.PICKER
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    override fun onClickAddRoutine(): Observable<Void> {
        return RxView.clicks(binding.addBtn)
    }

    override fun onClickEmptyAction(): Observable<Void> {
        return binding.emptyView.onActionClick()
    }

    override fun toggleLoadingOverlay(show: Boolean) {
        toggleShimmerLayout(binding.root.findViewById(R.id.shimmerView), show, true)
    }

    override fun toggleEmptyState(visible: Boolean) {
        binding.recyclerView.visibility = if (visible) View.GONE else View.VISIBLE
        binding.emptyView.visibility = if (visible) View.VISIBLE else View.GONE
        if (visible) {
            binding.addBtn.visibility = View.GONE
        } else {
            binding.addBtn.visibility = View.VISIBLE
        }
    }

    // Setup

    public override fun setupPresenter() {
        mPresenter = appGraph<TemplateGraph>().let { PresenterRoutinePicker(it.navigator, it.templateStores) }
    }

    private fun setupTopBar() {
        setSupportActionBar(binding.appBar.toolbar)
        supportActionBar?.setTitle(DesignR.string.routine_picker_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.appBar.toolbar.setNavigationIcon(DesignR.drawable.ic_clear_white)
    }

    private fun setupListView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = mPresenter?.getListAdapter()
    }
}