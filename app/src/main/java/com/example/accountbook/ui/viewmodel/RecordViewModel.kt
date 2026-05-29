package com.example.accountbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.accountbook.data.dao.CategorySummary
import com.example.accountbook.data.dao.MonthlyStats
import com.example.accountbook.data.database.AppDatabase
import com.example.accountbook.data.model.Category
import com.example.accountbook.data.model.Record
import com.example.accountbook.data.repository.CategoryRepository
import com.example.accountbook.data.repository.RecordRepository
import kotlinx.coroutines.launch

class RecordViewModel(application: Application) : AndroidViewModel(application) {

    // 数据层对象
    private val repository: RecordRepository
    private val categoryRepository: CategoryRepository

    // 内部可修改，外部只读
    private val _allRecords = MutableLiveData<List<Record>>(emptyList())
    val allRecords: LiveData<List<Record>> get() = _allRecords

    // 筛选后的记录
    private val _filteredRecords = MutableLiveData<List<Record>>(emptyList())
    val filteredRecords: LiveData<List<Record>> get() = _filteredRecords

    private val _totalIncome = MutableLiveData(0.0)
    val totalIncome: LiveData<Double> get() = _totalIncome

    private val _totalExpense = MutableLiveData(0.0)
    val totalExpense: LiveData<Double> get() = _totalExpense

    // 支出分类汇总（给饼图用，Day 5 和进阶 X1 会用到）
    private val _expenseCategorySummary = MutableLiveData<List<CategorySummary>>(emptyList())
    val expenseCategorySummary: LiveData<List<CategorySummary>> get() = _expenseCategorySummary

    // 分类管理
    private val _allCategories = MutableLiveData<List<Category>>(emptyList())
    val allCategories: LiveData<List<Category>> get() = _allCategories

    private val _expenseCategories = MutableLiveData<List<Category>>(emptyList())
    val expenseCategories: LiveData<List<Category>> get() = _expenseCategories

    private val _incomeCategories = MutableLiveData<List<Category>>(emptyList())
    val incomeCategories: LiveData<List<Category>> get() = _incomeCategories

    // 月度统计数据
    private val _monthlyStats = MutableLiveData<List<MonthlyStats>>(emptyList())
    val monthlyStats: LiveData<List<MonthlyStats>> get() = _monthlyStats

    init {
        val database = AppDatabase.getInstance(application)
        val dao = database.recordDao()
        val categoryDao = database.categoryDao()
        repository = RecordRepository(dao)
        categoryRepository = CategoryRepository(categoryDao)
        refreshData()
        refreshCategories()
        initializeDefaultCategories()
    }

    // 公开刷新数据方法（供下拉刷新调用）
    fun refreshData() {
        // 启动协程
        viewModelScope.launch {
            // 到数据层获取数据，转为状态数据LiveData
            _allRecords.postValue(repository.getAllRecords())
            _totalIncome.postValue(repository.getTotalIncome() ?: 0.0)
            _totalExpense.postValue(repository.getTotalExpense() ?: 0.0)
            _expenseCategorySummary.postValue(repository.getCategorySummary(Record.TYPE_EXPENSE))
            _monthlyStats.postValue(repository.getMonthlyStats())
        }
    }

    // 刷新分类数据
    private fun refreshCategories() {
        viewModelScope.launch {
            _allCategories.postValue(categoryRepository.getAllCategories())
            _expenseCategories.postValue(categoryRepository.getCategoriesByType(Category.TYPE_EXPENSE))
            _incomeCategories.postValue(categoryRepository.getCategoriesByType(Category.TYPE_INCOME))
        }
    }

    // 初始化默认分类
    private fun initializeDefaultCategories() {
        viewModelScope.launch {
            val existingCategories = categoryRepository.getAllCategories()
            if (existingCategories.isEmpty()) {
                val defaultCategories = listOf(
                    // 支出分类
                    Category(name = "餐饮", type = Category.TYPE_EXPENSE, color = 0xFFFF6B6B.toInt(), isDefault = true),
                    Category(name = "交通", type = Category.TYPE_EXPENSE, color = 0xFF4ECDC4.toInt(), isDefault = true),
                    Category(name = "购物", type = Category.TYPE_EXPENSE, color = 0xFF45B7D1.toInt(), isDefault = true),
                    Category(name = "娱乐", type = Category.TYPE_EXPENSE, color = 0xFF96CEB4.toInt(), isDefault = true),
                    Category(name = "住房", type = Category.TYPE_EXPENSE, color = 0xFFFFEAA7.toInt(), isDefault = true),
                    Category(name = "医疗", type = Category.TYPE_EXPENSE, color = 0xFFDDA0DD.toInt(), isDefault = true),
                    Category(name = "教育", type = Category.TYPE_EXPENSE, color = 0xFF98D8C8.toInt(), isDefault = true),
                    Category(name = "其他", type = Category.TYPE_EXPENSE, color = 0xFFBBBBBB.toInt(), isDefault = true),
                    // 收入分类
                    Category(name = "工资", type = Category.TYPE_INCOME, color = 0xFF2ECC71.toInt(), isDefault = true),
                    Category(name = "兼职", type = Category.TYPE_INCOME, color = 0xFF3498DB.toInt(), isDefault = true),
                    Category(name = "理财", type = Category.TYPE_INCOME, color = 0xFFF39C12.toInt(), isDefault = true),
                    Category(name = "红包", type = Category.TYPE_INCOME, color = 0xFFE74C3C.toInt(), isDefault = true),
                    Category(name = "其他", type = Category.TYPE_INCOME, color = 0xFF95A5A6.toInt(), isDefault = true)
                )
                categoryRepository.insertDefaultCategories(defaultCategories)
                refreshCategories()
            }
        }
    }

    // 添加数据业务
    fun insert(record: Record) {
        viewModelScope.launch {
            repository.insert(record)
            refreshData()
        }
    }

    // 更新数据业务
    fun update(record: Record) {
        viewModelScope.launch {
            repository.update(record)
            refreshData()
        }
    }

    // 删除数据业务
    fun delete(record: Record) {
        viewModelScope.launch {
            repository.delete(record)
            refreshData()
        }
    }

    // 筛选功能
    fun filterByCategory(category: String) {
        viewModelScope.launch {
            val filtered = repository.getRecordsByCategory(category)
            _filteredRecords.postValue(filtered)
        }
    }

    fun filterByType(type: Int) {
        viewModelScope.launch {
            val filtered = repository.getRecordsByType(type)
            _filteredRecords.postValue(filtered)
        }
    }

    fun filterByCategoryAndType(category: String, type: Int) {
        viewModelScope.launch {
            val filtered = repository.getRecordsByCategoryAndType(category, type)
            _filteredRecords.postValue(filtered)
        }
    }

    fun resetFilter() {
        _filteredRecords.postValue(_allRecords.value ?: emptyList())
    }

    // 按月份筛选
    fun filterByMonth(month: String) {
        viewModelScope.launch {
            val filtered = repository.getRecordsByMonth(month)
            _filteredRecords.postValue(filtered)
        }
    }

    // 智能搜索 - 按关键词搜索
    fun searchRecords(keyword: String) {
        viewModelScope.launch {
            if (keyword.isBlank()) {
                resetFilter()
            } else {
                val results = repository.searchRecords(keyword)
                _filteredRecords.postValue(results)
            }
        }
    }

    // 分类管理方法
    fun insertCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.insert(category)
            refreshCategories()
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.update(category)
            refreshCategories()
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.delete(category)
            refreshCategories()
        }
    }
}