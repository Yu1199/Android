package com.example.accountbook.ui.adapter

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.accountbook.R
import com.example.accountbook.data.model.Category
import com.example.accountbook.data.model.Record
import com.example.accountbook.databinding.ItemRecordBinding
import com.example.accountbook.util.DateUtils

/**
 * RecyclerView 适配器：把数据“画”到列表的每一行
 *
 * RecyclerView 工作原理（类比电影院）：
 * - Adapter    = 放映员（负责把数据画面放入每一帧）
 * - ViewHolder = 放映机（持有控件引用，复用不毁坏）
 * - LayoutManager = 座椅排列方式（Linear 纵向 / Grid 网格）
 */
class RecordAdapter(
    private val onItemClick: (Record) -> Unit,
    private val onItemLongClick: (Record) -> Unit,
    private val onItemSwipe: (Record, Int) -> Unit, // 添加滑动删除回调
    private val categories: List<Category> = emptyList() // 添加分类列表参数
) : ListAdapter<Record, RecordAdapter.RecordViewHolder>(RecordDiffCallback()) {

    // DiffUtil回调类，用于精准计算差异
    class RecordDiffCallback : DiffUtil.ItemCallback<Record>() {
        override fun areItemsTheSame(oldItem: Record, newItem: Record): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Record, newItem: Record): Boolean {
            return oldItem == newItem
        }
    }

    fun updateRecords(newRecords: List<Record>) {
        submitList(newRecords)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding = ItemRecordBinding.bind(itemView)

        fun bind(record: Record) {
            // 优先使用数据库中的分类颜色，如果没有则使用默认颜色
            val color = if (categories.isNotEmpty()) {
                Record.getCategoryColorFromList(categories, record.category)
            } else {
                Record.getCategoryColor(record.category)
            }

            binding.tvCategoryIcon.text = record.category.first().toString()
            (binding.tvCategoryIcon.background.mutate() as? android.graphics.drawable.GradientDrawable)
                ?.setColor(color)

            binding.tvCategoryName.text = record.category
            binding.tvDate.text = DateUtils.formatDate(record.date)

            if (!record.note.isNullOrBlank()) {
                binding.tvNote.text = "备注：${record.note}"
                binding.tvNote.visibility = View.VISIBLE
            } else {
                binding.tvNote.visibility = View.GONE
            }

            val isIncome = record.type == Record.TYPE_INCOME
            val prefix = if (isIncome) "+" else "-"
            binding.tvAmount.text = "${prefix}${DateUtils.formatAmount(record.amount)}"
            binding.tvAmount.setTextColor(Color.parseColor(if (isIncome) "#2ECC71" else "#E74C3C"))

            itemView.setOnClickListener { onItemClick(record) }
            itemView.setOnLongClickListener { onItemLongClick(record); true }
        }
    }

    /**
     * 创建ItemTouchHelper.Callback来处理滑动删除
     */
    fun createItemTouchHelper(): ItemTouchHelper {
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false // 不支持拖拽
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val record = getItem(position)
                    onItemSwipe(record, position)
                }
            }

            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                                   dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                // 绘制滑动背景
                val itemView = viewHolder.itemView
                val paint = Paint()
                
                if (dX > 0) {
                    // 向右滑动 - 显示绿色背景（表示收入）
                    paint.color = Color.parseColor("#2ECC71")
                    c.drawRect(itemView.left.toFloat(), itemView.top.toFloat(), 
                              itemView.left + dX, itemView.bottom.toFloat(), paint)
                    
                    // 绘制删除图标或文字
                    paint.color = Color.WHITE
                    paint.textSize = 48f
                    val text = "删除"
                    val textWidth = paint.measureText(text)
                    c.drawText(text, itemView.left + 32f, 
                              itemView.top + itemView.height / 2f + textWidth / 4, paint)
                } else {
                    // 向左滑动 - 显示红色背景（表示支出）
                    paint.color = Color.parseColor("#E74C3C")
                    c.drawRect(itemView.right + dX, itemView.top.toFloat(), 
                              itemView.right.toFloat(), itemView.bottom.toFloat(), paint)
                    
                    // 绘制删除图标或文字
                    paint.color = Color.WHITE
                    paint.textSize = 48f
                    val text = "删除"
                    val textWidth = paint.measureText(text)
                    c.drawText(text, itemView.right - textWidth - 32f, 
                              itemView.top + itemView.height / 2f + textWidth / 4, paint)
                }
                
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        
        return ItemTouchHelper(simpleCallback)
    }
}