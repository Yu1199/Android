package com.example.accountbook.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accountbook.data.model.Category
import com.example.accountbook.databinding.FragmentCategoryManagementBinding
import com.example.accountbook.ui.adapter.CategoryAdapter
import com.example.accountbook.ui.dialog.EditCategoryDialog
import com.example.accountbook.ui.viewmodel.RecordViewModel

class CategoryManagementFragment : Fragment() {

    private var _binding: FragmentCategoryManagementBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RecordViewModel
    private lateinit var adapter: CategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[RecordViewModel::class.java]

        // 初始化RecyclerView
        adapter = CategoryAdapter(
            onItemClick = { category -> showEditCategoryDialog(category) },
            onItemLongClick = { category -> showDeleteCategoryDialog(category) }
        )
        binding.rvCategories.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCategories.adapter = adapter

        // 观察分类数据
        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            adapter.updateCategories(categories)
        }

        // 添加分类按钮
        binding.fabAddCategory.setOnClickListener {
            showAddCategoryDialog()
        }

        // 返回按钮
        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * 显示添加分类对话框
     */
    private fun showAddCategoryDialog() {
        EditCategoryDialog(
            editCategory = null,
            onSave = { category ->
                viewModel.insertCategory(category)
                Toast.makeText(requireContext(), "分类已添加", Toast.LENGTH_SHORT).show()
            }
        ).show(childFragmentManager, "EditCategoryDialog")
    }

    /**
     * 显示编辑分类对话框
     */
    private fun showEditCategoryDialog(category: Category) {
        EditCategoryDialog(
            editCategory = category,
            onSave = { updatedCategory ->
                viewModel.updateCategory(updatedCategory)
                Toast.makeText(requireContext(), "分类已更新", Toast.LENGTH_SHORT).show()
            },
            allowEditNameAndType = !category.isDefault  // 默认分类不允许修改名称和类型
        ).show(childFragmentManager, "EditCategoryDialog")
    }

    /**
     * 显示删除分类确认对话框
     */
    private fun showDeleteCategoryDialog(category: Category) {
        if (category.isDefault) {
            Toast.makeText(requireContext(), "默认分类不能删除", Toast.LENGTH_SHORT).show()
            return
        }

        // 检查是否有记录使用此分类
        val records = viewModel.allRecords.value ?: emptyList()
        val usingCount = records.count { it.category == category.name }
        
        val message = if (usingCount > 0) {
            "确定要删除分类「${category.name}」吗？\n\n注意：有 $usingCount 条记录使用了此分类，删除后这些记录的分类将保持不变。"
        } else {
            "确定要删除分类「${category.name}」吗？"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("删除确认")
            .setMessage(message)
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteCategory(category)
                Toast.makeText(requireContext(), "分类已删除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
