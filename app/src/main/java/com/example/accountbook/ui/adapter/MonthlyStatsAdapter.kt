package com.example.accountbook.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.accountbook.R
import com.example.accountbook.data.dao.MonthlyStats
import com.example.accountbook.databinding.ItemMonthlyStatsBinding
import com.example.accountbook.util.DateUtils

class MonthlyStatsAdapter : RecyclerView.Adapter<MonthlyStatsAdapter.MonthlyStatsViewHolder>() {

    private val stats = mutableListOf<MonthlyStats>()
    private var maxAmount: Double = 0.0

    fun updateStats(newStats: List<MonthlyStats>) {
        stats.clear()
        stats.addAll(newStats)
        
        // 计算最大值用于比例显示
        maxAmount = if (stats.isNotEmpty()) {
            stats.maxOf { maxOf(it.income, it.expense) }
        } else {
            1.0
        }
        
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = stats.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthlyStatsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_monthly_stats, parent, false)
        return MonthlyStatsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthlyStatsViewHolder, position: Int) {
        holder.bind(stats[position])
    }

    inner class MonthlyStatsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding = ItemMonthlyStatsBinding.bind(itemView)

        fun bind(stat: MonthlyStats) {
            binding.tvMonth.text = stat.month
            binding.tvIncome.text = "¥${DateUtils.formatAmount(stat.income)}"
            binding.tvExpense.text = "¥${DateUtils.formatAmount(stat.expense)}"

            // 计算条形图宽度比例
            val incomeWidth = if (maxAmount > 0) (stat.income / maxAmount).toFloat() else 0f
            val expenseWidth = if (maxAmount > 0) (stat.expense / maxAmount).toFloat() else 0f

            // 设置条形图宽度（需要将Float转换为Int）
            val parentWidth = binding.viewIncomeBar.parent as View
            binding.viewIncomeBar.layoutParams.width = 
                (parentWidth.width * incomeWidth).toInt()
            binding.viewExpenseBar.layoutParams.width = 
                (parentWidth.width * expenseWidth).toInt()
            
            // 强制重新布局
            binding.viewIncomeBar.requestLayout()
            binding.viewExpenseBar.requestLayout()
        }
    }
}
