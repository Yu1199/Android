package com.example.accountbook.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.accountbook.data.model.Record
import com.example.accountbook.databinding.FragmentBillsBinding
import com.example.accountbook.ui.adapter.RecordAdapter
import com.example.accountbook.ui.dialog.AddEditRecordDialog
import com.example.accountbook.ui.viewmodel.RecordViewModel
import com.example.accountbook.util.DateUtils
import com.example.accountbook.util.ExportUtils

class BillsFragment : Fragment() {

    private var _binding: FragmentBillsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RecordViewModel
    private lateinit var adapter: RecordAdapter
    private var allCategories: List<com.example.accountbook.data.model.Category> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[RecordViewModel::class.java]

        // 观察分类数据
        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            allCategories = categories
            // 更新adapter的分类数据
            adapter = RecordAdapter(
                onItemClick = { record -> showEditDialog(record) },
                onItemLongClick = { record -> showDeleteConfirmDialog(record) },
                onItemSwipe = { record, position -> handleSwipeDelete(record, position) },
                categories = allCategories
            )
            binding.rvRecords.adapter = adapter
            
            // 重新设置滑动删除功能
            val itemTouchHelper = adapter.createItemTouchHelper()
            itemTouchHelper.attachToRecyclerView(binding.rvRecords)
        }

        // 初始化adapter（初始时没有分类数据）
        adapter = RecordAdapter(
            onItemClick = { record -> showEditDialog(record) },
            onItemLongClick = { record -> showDeleteConfirmDialog(record) },
            onItemSwipe = { record, position -> handleSwipeDelete(record, position) }
        )
        binding.rvRecords.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecords.adapter = adapter
        
        // 设置滑动删除功能
        val itemTouchHelper = adapter.createItemTouchHelper()
        itemTouchHelper.attachToRecyclerView(binding.rvRecords)

        viewModel.allRecords.observe(viewLifecycleOwner) { records ->
            adapter.updateRecords(records)
        }
        
        // 观察筛选结果
        viewModel.filteredRecords.observe(viewLifecycleOwner) { records ->
            adapter.updateRecords(records)
        }

        binding.fabAdd.setOnClickListener { showAddDialog() }
        
        // 设置导出按钮点击事件
        binding.btnExport.setOnClickListener { exportData() }
        
        // 初始化筛选器
        setupFilterSpinner()
        
        // 初始化搜索框
        setupSearchBox()
        
        // 初始化月份选择器
        setupMonthSpinner()
        
        // 设置下拉刷新
        setupSwipeRefresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** 弹出添加弹窗 */
    private fun showAddDialog() {
        AddEditRecordDialog(
            editRecord = null,
            onSave = { record ->
                viewModel.insert(record)
                Toast.makeText(requireContext(), "记录已添加", Toast.LENGTH_SHORT).show()
            }
        ).show(parentFragmentManager, "AddEditDialog")
    }

    /** 弹出编辑弹窗 */
    private fun showEditDialog(record: Record) {
        AddEditRecordDialog(
            editRecord = record,
            onSave = { updatedRecord ->
                viewModel.update(updatedRecord)
                Toast.makeText(requireContext(), "记录已更新", Toast.LENGTH_SHORT).show()
            }
        ).show(parentFragmentManager, "AddEditDialog")
    }

    /** 处理滑动删除 */
    private fun handleSwipeDelete(record: Record, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除确认")
            .setMessage("确定要删除「${record.category}」的这条记录吗？\n金额：¥${DateUtils.formatAmount(record.amount)}")
            .setPositiveButton("删除") { _, _ ->
                viewModel.delete(record)
                Toast.makeText(requireContext(), "记录已删除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消") { _, _ ->
                // 如果用户取消，恢复列表项
                adapter.notifyItemChanged(position)
            }
            .show()
    }

    /** 删除确认对话框 */
    private fun showDeleteConfirmDialog(record: Record) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除确认")
            .setMessage("确定要删除「${record.category}」的这条记录吗？\n金额：¥${DateUtils.formatAmount(record.amount)}")
            .setPositiveButton("删除") { _, _ ->
                viewModel.delete(record)
                Toast.makeText(requireContext(), "记录已删除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /** 导出数据为CSV */
    private fun exportData() {
        // 使用当前显示的数据（可能是筛选后的）
        val records = viewModel.filteredRecords.value ?: viewModel.allRecords.value ?: emptyList()
        
        if (records.isEmpty()) {
            Toast.makeText(requireContext(), "没有数据可导出", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(requireContext(), "正在导出 ${records.size} 条记录...", Toast.LENGTH_SHORT).show()
        
        val result = ExportUtils.exportToCsv(requireContext(), records)
        result.onSuccess { filePath ->
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                Toast.makeText(
                    requireContext(), 
                    "✅ 导出成功！\n共 ${records.size} 条记录\n📁 文件位置：下载文件夹\n📄 文件名：$filePath", 
                    Toast.LENGTH_LONG
                ).show()
            }, 300)
        }.onFailure { error ->
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                Toast.makeText(
                    requireContext(), 
                    "❌ 导出失败：${error.message}\n请检查存储权限", 
                    Toast.LENGTH_LONG
                ).show()
                error.printStackTrace()
            }, 300)
        }
    }

    /** 初始化筛选器 */
    private fun setupFilterSpinner() {
        val filterOptions = listOf("全部", "仅收入", "仅支出")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            filterOptions
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilter.adapter = adapter

        binding.spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> viewModel.resetFilter() // 全部
                    1 -> viewModel.filterByType(Record.TYPE_INCOME) // 仅收入
                    2 -> viewModel.filterByType(Record.TYPE_EXPENSE) // 仅支出
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    /** 初始化搜索框 */
    private fun setupSearchBox() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val keyword = s?.toString()?.trim() ?: ""
                viewModel.searchRecords(keyword)
            }
        })
    }

    /** 初始化月份选择器 */
    private fun setupMonthSpinner() {
        // 生成最近12个月的选项
        val months = mutableListOf("全部月份")
        val calendar = java.util.Calendar.getInstance()
        for (i in 0 until 12) {
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH) + 1
            months.add(String.format("%d-%02d", year, month))
            calendar.add(java.util.Calendar.MONTH, -1)
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            months
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMonth.adapter = adapter

        binding.spinnerMonth.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position == 0) {
                    viewModel.resetFilter() // 全部月份
                } else {
                    val selectedMonth = months[position]
                    viewModel.filterByMonth(selectedMonth)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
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