package com.example.accountbook.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.accountbook.data.model.Category
import com.example.accountbook.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onItemClick: (Category) -> Unit,
    private val onItemLongClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private val categories = mutableListOf<Category>()

    fun updateCategories(newCategories: List<Category>) {
        categories.clear()
        categories.addAll(newCategories)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = categories.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(com.example.accountbook.R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding = ItemCategoryBinding.bind(itemView)

        fun bind(category: Category) {
            binding.tvCategoryName.text = category.name
            binding.tvCategoryType.text = if (category.type == Category.TYPE_EXPENSE) "支出" else "收入"
            
            // 设置颜色
            val colorDrawable = binding.viewColor.background.mutate() as? android.graphics.drawable.GradientDrawable
            colorDrawable?.setColor(category.color)
            
            // 显示是否为默认分类
            binding.tvDefaultIndicator.visibility = if (category.isDefault) View.VISIBLE else View.GONE

            // 设置长按提示
            itemView.setOnLongClickListener {
                if (category.isDefault) {
                    Toast.makeText(itemView.context, "默认分类不能删除", Toast.LENGTH_SHORT).show()
                } else {
                    onItemLongClick(category)
                }
                true
            }
            
            // 点击编辑（默认分类只能修改颜色）
            itemView.setOnClickListener {
                onItemClick(category)
            }
        }
    }
}
