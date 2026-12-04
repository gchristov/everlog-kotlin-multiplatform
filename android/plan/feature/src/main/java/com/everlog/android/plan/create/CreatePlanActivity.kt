package com.everlog.android.plan.create

import com.everlog.android.common.kotlin.di.SignedIn
import android.content.Context
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.everlog.android.auth.data.isPro
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.mvp.R as MvpR
import com.everlog.android.common.mvp.activity.BaseActivity
import com.everlog.android.common.mvp.activity.BaseActivityMvpView
import com.everlog.android.common.mvp.activity.BaseActivityPresenter
import com.everlog.android.common.mvp.util.GlideImages
import com.everlog.android.plan.PlanExtras
import com.everlog.android.plan.PlanGraph
import com.everlog.android.plan.PlanScreenNames
import com.everlog.android.plan.R
import com.everlog.android.plan.create.WarningNotificationView
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.databinding.ActivityPlanCreateBinding
import com.everlog.android.plan.hasWeeksWithWorkouts
import com.everlog.android.plan.ui.R as PlanUiR
import com.facebook.shimmer.ShimmerFrameLayout
import com.jakewharton.rxbinding.view.RxView
import com.jakewharton.rxbinding.widget.RxTextView
import rx.Observable

class CreatePlanActivity : BaseActivity(), MvpViewCreatePlan {

    private val graph by lazy { appGraph<PlanGraph>() }

    companion object {
        // A new plan when [plan] is null
        @JvmStatic
        fun launchIntent(context: Context, plan: PlanDto?): Intent =
            Intent(context, CreatePlanActivity::class.java).apply { plan?.let { putExtra(PlanExtras.PLAN_UUID, it.uuid) } }
    }

    enum class Flow {
        INFO, WEEKS, DAYS
    }

    private var mPresenter: PresenterCreatePlan? = null
    private lateinit var binding: ActivityPlanCreateBinding

    override fun onActivityCreated() {
        setupTopBar()
        setupListView()
        setupBottomInsets()
    }

    private fun setupBottomInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Weeks container: Padding for list and Margin for FAB
            binding.weeksContainer.weeksList.updatePadding(bottom = systemBars.bottom + resources.getDimensionPixelSize(DesignR.dimen.footer_bottom_padding))
            binding.weeksContainer.addBtn.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = systemBars.bottom + resources.getDimensionPixelSize(DesignR.dimen.activity_margin)
            }

            // Days container: Padding for list and Margin for Pro prompt
            binding.daysContainer.daysList.updatePadding(bottom = systemBars.bottom + resources.getDimensionPixelSize(DesignR.dimen.footer_bottom_padding))
            binding.daysContainer.proUpgradePrompt.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = systemBars.bottom
            }

            insets
        }
    }

    override fun getLayoutResId(): Int {
        return R.layout.activity_plan_create
    }

    override fun getBindingView(): View? {
        binding = ActivityPlanCreateBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun signedIn(): SignedIn = graph.signedIn

    override fun getAnalyticsScreenName(): String {
        return PlanScreenNames.CREATE
    }

    override fun <T : BaseActivityMvpView> getPresenter(): BaseActivityPresenter<T>? {
        return mPresenter as? BaseActivityPresenter<T>
    }

    override fun loadPlanDetails(plan: PlanDto) {
        // Name
        binding.root.findViewById<EditText>(R.id.nameField).setText(plan.name)
        // Photo
        binding.root.findViewById<ImageView>(R.id.photoPrompt).visibility = if (plan.imageUrl != null) View.GONE else View.VISIBLE
        if (plan.imageUrl != null) {
            GlideImages.loadImage(plan.imageUrl, binding.root.findViewById(R.id.imageView))
        } else {
            binding.root.findViewById<ImageView>(R.id.imageView).setImageDrawable(null)
        }
        // Weeks
        binding.root.findViewById<TextView>(R.id.weeksField).text = if (plan.hasWeeksWithWorkouts()) resources.getQuantityString(R.plurals.weeks, plan.weeks.size, plan.weeks.size) else getString(PlanUiR.string.tap_to_setup)
        // Pro upgrade
        binding.daysContainer.proUpgradePrompt.setType(WarningNotificationView.WarningType.PRO_PLAN_DAYS)
        binding.daysContainer.proUpgradePrompt.visibility = if (graph.userSession.user()?.isPro() == true) View.GONE else View.VISIBLE
    }

    override fun getItemToEditUuid(): String? {
        return intent.getStringExtra(PlanExtras.PLAN_UUID)
    }

    override fun onClickSave(): Observable<Void> {
        return RxView.clicks(binding.root.findViewById(MvpR.id.saveBtn))
    }

    override fun onClickCover(): Observable<Void> {
        return RxView.clicks(binding.root.findViewById(R.id.coverImage))
    }

    override fun onClickWeeks(): Observable<Void> {
        return RxView.clicks(binding.root.findViewById(R.id.weeksBtn))
    }

    override fun onClickAddWeek(): Observable<Void> {
        return RxView.clicks(binding.weeksContainer.addBtn)
    }

    override fun getPlanName(): String {
        return binding.root.findViewById<EditText>(R.id.nameField).text.toString()
    }

    override fun onNameChanged(): Observable<CharSequence> {
        return RxTextView.textChanges(binding.root.findViewById(R.id.nameField))
    }

    override fun toggleLoadingOverlay(show: Boolean) {
        toggleShimmerLayout(binding.root.findViewById(R.id.infoContainer), show, false)
    }

    override fun togglePanel(flow: Flow, weekNumber: Int) {
        when (flow) {
            Flow.INFO -> {
                supportActionBar?.title = getString(if (isEditMode()) R.string.create_plan_title_edit else DesignR.string.create_plan_title)
                binding.root.findViewById<ShimmerFrameLayout>(R.id.infoContainer).visibility = View.VISIBLE
                binding.weeksContainer.root.visibility = View.GONE
                binding.daysContainer.root.visibility = View.GONE
                binding.weeksContainer.weeksList.layoutManager?.scrollToPosition(0)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setText(DesignR.string.save)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setBackgroundResource(DesignR.drawable.rounded_corners_btn_one)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setTextColor(ContextCompat.getColor(this, DesignR.color.background_card))
            }
            Flow.WEEKS -> {
                supportActionBar?.title = getString(R.string.create_plan_weeks)
                binding.root.findViewById<ShimmerFrameLayout>(R.id.infoContainer).visibility = View.GONE
                binding.weeksContainer.root.visibility = View.VISIBLE
                binding.daysContainer.root.visibility = View.GONE
                binding.weeksContainer.weeksList.layoutManager?.scrollToPosition(0)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setText(DesignR.string.done)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setBackgroundResource(DesignR.drawable.rounded_corners_btn_three)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setTextColor(ContextCompat.getColor(this, DesignR.color.main_accent))
            }
            Flow.DAYS -> {
                supportActionBar?.title = String.format("Week %d", weekNumber + 1)
                binding.root.findViewById<ShimmerFrameLayout>(R.id.infoContainer).visibility = View.GONE
                binding.weeksContainer.root.visibility = View.GONE
                binding.daysContainer.root.visibility = View.VISIBLE
                binding.daysContainer.daysList.layoutManager?.scrollToPosition(0)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setText(DesignR.string.done)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setBackgroundResource(DesignR.drawable.rounded_corners_btn_three)
                binding.root.findViewById<Button>(MvpR.id.saveBtn).setTextColor(ContextCompat.getColor(this, DesignR.color.main_accent))
            }
        }
    }

    private fun isEditMode(): Boolean {
        return getItemToEditUuid() != null
    }

    // Setup

    override fun setupPresenter() {
        mPresenter = PresenterCreatePlan(graph.planProgress, graph.userSession, graph.analytics, graph.navigator, graph.planStores)
    }

    private fun setupTopBar() {
        val toolbar = binding.root.findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationIcon(DesignR.drawable.ic_clear_white)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(if (isEditMode()) R.string.create_plan_title_edit else DesignR.string.create_plan_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val appBar = toolbar.parent as? View
        appBar?.let {
            ViewCompat.setOnApplyWindowInsetsListener(it) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.updatePadding(top = systemBars.top)
                insets
            }
        }
    }

    private fun setupListView() {
        // Weeks
        val mWeeksLayoutManager = LinearLayoutManager(this)
        binding.weeksContainer.weeksList.layoutManager = mWeeksLayoutManager
        binding.weeksContainer.weeksList.adapter = mPresenter?.getWeeksListAdapter()
        // Days
        val mDaysLayoutManager = LinearLayoutManager(this)
        binding.daysContainer.daysList.layoutManager = mDaysLayoutManager
        binding.daysContainer.daysList.adapter = mPresenter?.getDaysListAdapter()
    }
}