package com.example.accountbook.ui.dialog

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.example.accountbook.R
import com.example.accountbook.data.model.Category
import com.example.accountbook.databinding.DialogEditCategoryBinding
import com.example.accountbook.util.ColorManager

/**
 * 编辑/添加分类对话框
 */
class EditCategoryDialog(
    private val editCategory: Category? = null,  // null表示添加，有值表示编辑
    private val onSave: (Category) -> Unit,      // 保存回调
    private val allowEditNameAndType: Boolean = true  // 是否允许编辑名称和类型（默认分类为false）
) : DialogFragment() {

    private var _binding: DialogEditCategoryBinding? = null
    private val binding get() = _binding!!
    
    private var selectedColor: Int = 0xFF999999.toInt()  // 默认灰色

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogEditCategoryBinding.inflate(LayoutInflater.from(context))
        
        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupMode()
        setupListeners()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * 设置对话框模式（添加或编辑）
     */
    private fun setupMode() {
        if (editCategory != null) {
            // 编辑模式：填充已有数据
            if (editCategory.isDefault) {
                binding.tvDialogTitle.text = "编辑分类（仅可修改颜色）"
            } else {
                binding.tvDialogTitle.text = "编辑分类"
            }
            
            binding.etCategoryName.setText(editCategory.name)
            
            // 设置类型
            if (editCategory.type == Category.TYPE_EXPENSE) {
                binding.rgType.check(binding.rbExpense.id)
            } else {
                binding.rgType.check(binding.rbIncome.id)
            }
            
            // 设置颜色
            selectedColor = editCategory.color
            updateColorPreview()
            
            // 如果是不允许编辑名称和类型的情况（默认分类）
            if (!allowEditNameAndType) {
                binding.etCategoryName.isEnabled = false
                binding.etCategoryName.hint = "默认分类不可修改名称"
                binding.rgType.isEnabled = false
                binding.rbExpense.isEnabled = false
                binding.rbIncome.isEnabled = false
            }
        } else {
            // 添加模式：使用默认值
            binding.tvDialogTitle.text = "添加分类"
            binding.rgType.check(binding.rbExpense.id)
            selectedColor = Color.parseColor("#FF6B6B")  // 默认红色
            updateColorPreview()
        }
    }

    /**
     * 设置事件监听器
     */
    private fun setupListeners() {
        // 取消按钮
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        // 保存按钮
        binding.btnSave.setOnClickListener {
            saveCategory()
        }

        // 选择颜色按钮
        binding.btnPickColor.setOnClickListener {
            showColorPicker()
        }
    }

    /**
     * 保存分类
     */
    private fun saveCategory() {
        // 获取分类名称
        val name = binding.etCategoryName.text?.toString()?.trim()
        if (name.isNullOrEmpty()) {
            binding.etCategoryName.error = "请输入分类名称"
            return
        }

        // 获取类型
        val type = if (binding.rgType.checkedRadioButtonId == binding.rbExpense.id) {
            Category.TYPE_EXPENSE
        } else {
            Category.TYPE_INCOME
        }

        // 创建或更新分类对象
        val category = if (editCategory != null) {
            // 编辑模式：保留ID和isDefault状态
            editCategory.copy(
                name = name,
                type = type,
                color = selectedColor
            )
        } else {
            // 添加模式：创建新分类
            Category(
                name = name,
                type = type,
                color = selectedColor,
                isDefault = false
            )
        }

        // 调用保存回调
        onSave(category)
        dismiss()
    }

    /**
     * 显示颜色选择器
     */
    private fun showColorPicker() {
        // 从 ColorManager 获取颜色列表
        val colorNames = ColorManager.getColorNames()
        val colorValues = ColorManager.getColorValues()
        
        AlertDialog.Builder(requireContext())
            .setTitle("选择颜色")
            .setItems(colorNames) { _, which ->
                selectedColor = colorValues[which]
                updateColorPreview()
            }
            .show()
    }

    /**
     * 更新颜色预览
     */
    private fun updateColorPreview() {
        val drawable = binding.viewColorPreview.background.mutate() as? android.graphics.drawable.GradientDrawable
        drawable?.setColor(selectedColor)
    }
}
