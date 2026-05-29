package com.example.accountbook.ui.fragment



import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accountbook.databinding.FragmentStatisticsBinding
import com.example.accountbook.ui.adapter.MonthlyStatsAdapter
import com.example.accountbook.ui.fragment.CategoryManagementFragment
import com.example.accountbook.ui.viewmodel.RecordViewModel
import com.example.accountbook.util.DateUtils
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
class StatisticsFragment : Fragment() {
    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RecordViewModel
    private lateinit var monthlyStatsAdapter: MonthlyStatsAdapter
    private lateinit var pieChart: PieChart
    private lateinit var lineChart: LineChart

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ★ 必须用 requireActivity() 才能和 BillsFragment 共享同一个 ViewModel
        viewModel = ViewModelProvider(requireActivity())[RecordViewModel::class.java]

        observeData()
        
        // 初始化图表
        pieChart = binding.pieChart
        lineChart = binding.lineChart
        setupPieChart()
        setupLineChart()
        
        // 初始化月度统计RecyclerView
        monthlyStatsAdapter = MonthlyStatsAdapter()
        binding.rvMonthlyStats.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMonthlyStats.adapter = monthlyStatsAdapter
        
        // 观察月度统计数据
        viewModel.monthlyStats.observe(viewLifecycleOwner) { stats ->
            monthlyStatsAdapter.updateStats(stats)
            updateLineChart(stats)
        }
        
        // 观察支出分类汇总数据
        viewModel.expenseCategorySummary.observe(viewLifecycleOwner) { summary ->
            updatePieChart(summary)
        }
        
        // 设置分类管理按钮点击事件
        binding.btnManageCategories.setOnClickListener {
            // 导航到分类管理页面
            val fragment = CategoryManagementFragment()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(com.example.accountbook.R.id.main, fragment)
                .addToBackStack(null)
                .commit()
        }
        
        // 设置下拉刷新
        setupSwipeRefresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observeData() {
        // 观察总收入 → 更新显示
        viewModel.totalIncome.observe(viewLifecycleOwner) { income ->
            binding.tvIncome.text = "¥${DateUtils.formatAmount(income)}"
            updateBalance()
        }

        // 观察总支出 → 更新显示
        viewModel.totalExpense.observe(viewLifecycleOwner) { expense ->
            binding.tvExpense.text = "¥${DateUtils.formatAmount(expense)}"
            updateBalance()
        }
    }

    /** 计算结余 = 收入 - 支出 */
    private fun updateBalance() {
        val income = viewModel.totalIncome.value ?: 0.0
        val expense = viewModel.totalExpense.value ?: 0.0
        val balance = income - expense
        binding.tvBalance.text = "¥${DateUtils.formatAmount(balance)}"
    }

    /** 初始化饼图 */
    private fun setupPieChart() {
        pieChart.apply {
            description.isEnabled = false
            setUsePercentValues(true)
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            holeRadius = 50f
            transparentCircleRadius = 55f
            
            // 设置图例
            legend.apply {
                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                orientation = Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)
                textSize = 12f
            }
            
            // 禁用触摸交互
            setTouchEnabled(false)
            isRotationEnabled = false
        }
    }

    /** 更新饼图数据 */
    private fun updatePieChart(summary: List<com.example.accountbook.data.dao.CategorySummary>) {
        if (summary.isEmpty()) {
            pieChart.clear()
            pieChart.setNoDataText("暂无支出数据")
            return
        }

        val entries = summary.mapIndexed { index, item ->
            PieEntry(item.total.toFloat(), item.category)
        }

        val dataSet = PieDataSet(entries, "支出分类").apply {
            colors = listOf(
                Color.parseColor("#FF6B6B"),
                Color.parseColor("#4ECDC4"),
                Color.parseColor("#45B7D1"),
                Color.parseColor("#96CEB4"),
                Color.parseColor("#FFEAA7"),
                Color.parseColor("#DDA0DD"),
                Color.parseColor("#98D8C8"),
                Color.parseColor("#F39C12"),
                Color.parseColor("#E74C3C"),
                Color.parseColor("#3498DB")
            )
            valueTextSize = 14f
            valueTextColor = Color.WHITE
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "${value.toInt()}%"
                }
            }
        }

        pieChart.data = PieData(dataSet)
        pieChart.invalidate() // 刷新图表
    }

    /** 初始化折线图 */
    private fun setupLineChart() {
        lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(false)
            isDragEnabled = false
            setScaleEnabled(false)
            
            // 设置X轴
            xAxis.apply {
                position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                labelCount = 6
                textSize = 10f
            }
            
            // 设置Y轴
            axisLeft.apply {
                textSize = 12f
                setDrawGridLines(true)
            }
            axisRight.isEnabled = false
            
            // 设置图例
            legend.apply {
                verticalAlignment = Legend.LegendVerticalAlignment.TOP
                horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
                orientation = Legend.LegendOrientation.VERTICAL
                setDrawInside(false)
                textSize = 12f
            }
        }
    }

    /** 更新折线图数据 */
    private fun updateLineChart(stats: List<com.example.accountbook.data.dao.MonthlyStats>) {
        if (stats.isEmpty()) {
            lineChart.clear()
            lineChart.setNoDataText("暂无月度数据")
            return
        }

        // 反转列表，使时间从左到右递增
        val reversedStats = stats.reversed()
        
        // 准备收入数据
        val incomeEntries = reversedStats.mapIndexed { index, stat ->
            Entry(index.toFloat(), stat.income.toFloat())
        }
        
        // 准备支出数据
        val expenseEntries = reversedStats.mapIndexed { index, stat ->
            Entry(index.toFloat(), stat.expense.toFloat())
        }
        
        // 创建数据集
        val incomeDataSet = LineDataSet(incomeEntries, "收入").apply {
            color = Color.parseColor("#2ECC71")
            setCircleColor(Color.parseColor("#2ECC71"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        
        val expenseDataSet = LineDataSet(expenseEntries, "支出").apply {
            color = Color.parseColor("#E74C3C")
            setCircleColor(Color.parseColor("#E74C3C"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        
        // 设置X轴标签
        val months = reversedStats.map { it.month }
        lineChart.xAxis.valueFormatter = object : ValueFormatter() {
            private val mMonths = months.toTypedArray()
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < mMonths.size) mMonths[index] else ""
            }
        }
        
        // 组合数据
        val lineData = LineData(incomeDataSet, expenseDataSet)
        lineChart.data = lineData
        lineChart.invalidate() // 刷新图表
    }

    /** 设置下拉刷新 */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            // 刷新数据
            viewModel.refreshData()
            
            // 延迟关闭刷新动画，等待数据加载完成
            binding.swipeRefresh.postDelayed({
                binding.swipeRefresh.isRefreshing = false
            }, 500)
        }
        
        // 设置刷新颜色
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }
}