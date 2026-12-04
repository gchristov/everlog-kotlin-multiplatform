package com.everlog.android.plan.details

import android.content.Context
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.mvp.util.GlideImages
import com.everlog.android.plan.details.AppFragmentPagerAdapter
import com.everlog.android.plan.PlanExtras
import com.everlog.android.plan.PlanGraph
import com.everlog.android.plan.PlanScreenNames
import com.everlog.android.plan.R
import com.everlog.android.plan.data.getDaysCount
import com.everlog.android.plan.data.isEditable
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.databinding.ActivityPlanDetailsBinding
import com.everlog.android.plan.details.WeekDaysFragment
import com.google.android.material.appbar.SubtitleCollapsingToolbarLayout
import com.jakewharton.rxbinding.view.RxView
import ru.tinkoff.scrollingpagerindicator.ScrollingPagerIndicator
import rx.Observable
import rx.subjects.PublishSubject

class PlanDetailsActivity : BaseActivity(), MvpViewPlanDetails {

    private val graph by lazy { appGraph<PlanGraph>() }

    companion object {
        @JvmStatic
        fun launchIntent(context: Context, plan: PlanDto): Intent =
            Intent(context, PlanDetailsActivity::class.java).putExtra(PlanExtras.PLAN_UUID, plan.uuid)

        fun launchIntent(context: Context, planUuid: String): Intent =
            Intent(context, PlanDetailsActivity::class.java).putExtra(PlanExtras.PLAN_UUID, planUuid)
    }

    private var mPresenter: PresenterPlanDetails? = null
    private lateinit var binding: ActivityPlanDetailsBinding

    private var mAdapter: WeekPagerAdapter? = null
    private var mAllowDelete = false

    private val mOnClickEdit = PublishSubject.create<Void>()
    private val mOnClickDelete = PublishSubject.create<Void>()

    override fun onActivityCreated() {
        setupTopBar()
        setupPager()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (mAllowDelete) {
            menuInflater.inflate(R.menu.menu_activity_plan_details, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        if (id == R.id.action_edit) {
            mOnClickEdit.onNext(null)
            return true
        } else if (id == R.id.action_delete) {
            mOnClickDelete.onNext(null)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun getLayoutResId(): Int {
        return R.layout.activity_plan_details
    }

    override fun getBindingView(): View? {
        binding = ActivityPlanDetailsBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    override fun onClickEdit(): Observable<Void> {
        return mOnClickEdit
    }

    override fun onClickDelete(): Observable<Void> {
        return mOnClickDelete
    }

    override fun onClickToggleStartPlan(): Observable<Void> {
        return RxView.clicks(binding.root.findViewById(R.id.toggleStartBtn))
    }

    override fun toggleLoadingOverlay(show: Boolean) {
        toggleShimmerLayout(binding.root.findViewById(R.id.topShimmerContainer), show, false)
        toggleShimmerLayout(binding.root.findViewById(R.id.bottomShimmerContainer), show, false, DesignR.color.background_toolbar)
    }

    override fun loadPlanDetails(plan: PlanDto, showStop: Boolean) {
        binding.root.findViewById<SubtitleCollapsingToolbarLayout>(R.id.toolbar_layout).subtitle = (String.format("%s  •  %s  •  %s", plan.name, resources.getQuantityString(R.plurals.weeks, plan.weeks.size, plan.weeks.size), resources.getQuantityString(DesignR.plurals.days, plan.getDaysCount(), plan.getDaysCount())))
        binding.root.findViewById<ScrollingPagerIndicator>(R.id.indicator).visibility = if (plan.weeks.size > 1) View.VISIBLE else View.GONE
        binding.root.findViewById<Button>(R.id.toggleStartBtn).visibility = View.VISIBLE
        // Reattach our pager adapter if the plan changed
        mAdapter = WeekPagerAdapter(supportFragmentManager)
        binding.pager.adapter = mAdapter
        binding.pager.currentItem = 0
        binding.root.findViewById<ScrollingPagerIndicator>(R.id.indicator).reattach()
        mAdapter?.setPlan(plan)
        setPageTitle()
        // Photo
        if (plan.imageUrl != null) {
            GlideImages.loadImage(plan.imageUrl, binding.root.findViewById(R.id.coverImage))
        } else {
            binding.root.findViewById<ImageView>(R.id.coverImage).setImageDrawable(null)
        }
        mAllowDelete = plan.isEditable(graph.userSession.user()?.id)
        invalidateOptionsMenu()
        // Start/Stop
        binding.root.findViewById<Button>(R.id.toggleStartBtn).setText(if (showStop) R.string.plan_details_stop else R.string.plan_details_start)
        binding.root.findViewById<Button>(R.id.toggleStartBtn).setBackgroundResource(if (showStop) DesignR.drawable.rounded_corners_btn_three else DesignR.drawable.rounded_corners_btn_one)
        binding.root.findViewById<Button>(R.id.toggleStartBtn).setTextColor(ContextCompat.getColor(this, if (showStop) DesignR.color.main_accent else DesignR.color.background_card))
    }

    override fun getItemToEditUuid(): String? {
        return intent.getStringExtra(PlanExtras.PLAN_UUID)
    }

    private fun setPageTitle() {
        binding.root.findViewById<SubtitleCollapsingToolbarLayout>(R.id.toolbar_layout).title = getString(R.string.plan_details_week, (binding.pager.currentItem + 1).toString())
    }

    // Setup

    override fun setupPresenter() {
        mPresenter = PresenterPlanDetails(graph.planProgress, graph.analytics, graph.navigator, graph.planStores)
    }

    override fun getRequiredExtras(): List<String> {
        return listOf(PlanExtras.PLAN_UUID)
    }

    override fun getAnalyticsScreenName(): String {
        return PlanScreenNames.DETAILS
    }

    private fun setupTopBar() {
        setSupportActionBar(binding.root.findViewById(R.id.toolbar))
        supportActionBar?.title = ""
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.root.findViewById<SubtitleCollapsingToolbarLayout>(R.id.toolbar_layout).title = ""
        binding.root.findViewById<SubtitleCollapsingToolbarLayout>(R.id.toolbar_layout).subtitle = ""
    }

    private fun setupPager() {
        mAdapter = WeekPagerAdapter(supportFragmentManager)
        binding.pager.adapter = mAdapter
        binding.pager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(p0: Int) {
                // No-op
            }

            override fun onPageScrolled(p0: Int, p1: Float, p2: Int) {
                // No-op
            }

            override fun onPageSelected(p0: Int) {
                setPageTitle()
            }

        })
        binding.root.findViewById<ScrollingPagerIndicator>(R.id.indicator).attachToPager(binding.pager)
    }

    private class WeekPagerAdapter(fragmentManager: FragmentManager) : AppFragmentPagerAdapter(fragmentManager) {

        private var mPlan: PlanDto? = null

        fun setPlan(plan: PlanDto) {
            mPlan = plan
            val frags = ArrayList<Fragment>()
            for (i in plan.weeks.indices) {
                val weekFragment = WeekDaysFragment()
                weekFragment.setData(mPlan, i)
                frags.add(weekFragment)
            }
            setItems(frags)
        }
    }
}