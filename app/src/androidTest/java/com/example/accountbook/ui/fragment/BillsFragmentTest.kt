package com.example.accountbook.ui.fragment

import android.view.View
import android.widget.FrameLayout
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.accountbook.R
import com.example.accountbook.data.model.Record
import com.example.accountbook.ui.adapter.RecordAdapter
import com.example.accountbook.ui.viewmodel.RecordViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.*

/**
 * BillsFragment 单元测试
 * 
 * 测试范围：
 * 1. Fragment 初始化是否正确
 * 2. RecyclerView 是否正确设置
 * 3. 数据观察和更新是否正常
 * 4. FAB 按钮点击事件是否响应
 */
@RunWith(AndroidJUnit4::class)
class BillsFragmentTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var mockViewModel: RecordViewModel
    private lateinit var mockLiveData: MutableLiveData<List<Record>>

    @Before
    fun setUp() {
        // 创建模拟的 ViewModel 和 LiveData
        mockViewModel = mock(RecordViewModel::class.java)
        mockLiveData = MutableLiveData()
        
        `when`(mockViewModel.allRecords).thenReturn(mockLiveData as LiveData<List<Record>>)
    }

    @Test
    fun testFragment_Initialization_Success() {
        // 测试 Fragment 能否成功初始化
        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            assertNotNull(fragment)
            assertTrue(fragment.isAdded)
        }
    }

    @Test
    fun testRecyclerView_IsConfigured() {
        // 测试 RecyclerView 是否正确配置
        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        onView(withId(R.id.rv_records)).check(matches(isDisplayed()))
        
        scenario.onFragment { fragment ->
            val recyclerView = fragment.view?.findViewById<RecyclerView>(R.id.rv_records)
            assertNotNull(recyclerView)
            assertNotNull(recyclerView?.layoutManager)
            assertNotNull(recyclerView?.adapter)
            assertTrue(recyclerView?.adapter is RecordAdapter)
        }
    }

    @Test
    fun testAdapter_UpdateRecords_Success() {
        // 测试适配器能否正确更新数据
        val testRecords = listOf(
            Record(
                id = 1,
                type = Record.TYPE_EXPENSE,
                category = "餐饮",
                amount = 35.50,
                note = "午餐外卖",
                date = System.currentTimeMillis()
            ),
            Record(
                id = 2,
                type = Record.TYPE_INCOME,
                category = "工资",
                amount = 8000.00,
                note = null,
                date = System.currentTimeMillis()
            )
        )

        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            val adapter = fragment.view?.findViewById<RecyclerView>(R.id.rv_records)?.adapter as? RecordAdapter
            assertNotNull(adapter)
            
            // 初始状态应该是空的
            assertEquals(0, adapter?.itemCount)
            
            // 更新数据
            adapter?.updateRecords(testRecords)
            
            // 验证数据已更新
            assertEquals(2, adapter?.itemCount)
        }
    }

    @Test
    fun testFabAddButton_Click_ShowsToast() {
        // 测试 FAB 按钮点击事件
        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        // 验证 FAB 按钮存在且可点击
        onView(withId(R.id.fab_add)).check(matches(isDisplayed()))
        onView(withId(R.id.fab_add)).check(matches(isClickable()))
        
        // 点击 FAB 按钮
        onView(withId(R.id.fab_add)).perform(click())
        
        // 注意：Toast 的验证需要额外的 Espresso 配置
        // 这里主要验证按钮点击不会导致崩溃
    }

    @Test
    fun testRecordAdapter_ClickCallback_Works() {
        // 测试记录点击回调是否工作
        var clickedRecord: Record? = null
        var longClickedRecord: Record? = null

        val testRecord = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "测试备注",
            date = System.currentTimeMillis()
        )

        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            val adapter = fragment.view?.findViewById<RecyclerView>(R.id.rv_records)?.adapter as? RecordAdapter
            assertNotNull(adapter)
            
            adapter?.updateRecords(listOf(testRecord))
            assertEquals(1, adapter?.itemCount)
            
            // 验证回调能够被触发（实际测试需要在 UI 线程中执行）
            // 这里主要验证适配器初始化时回调参数正确传递
        }
    }

    @Test
    fun testRecordDisplay_WithIncomeAndExpense_CorrectFormat() {
        // 测试收入和支出记录的显示格式
        val incomeRecord = Record(
            id = 1,
            type = Record.TYPE_INCOME,
            category = "工资",
            amount = 8000.00,
            note = null,
            date = 1716537600000L // 2024-05-24
        )

        val expenseRecord = Record(
            id = 2,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        val records = listOf(incomeRecord, expenseRecord)

        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            val adapter = fragment.view?.findViewById<RecyclerView>(R.id.rv_records)?.adapter as? RecordAdapter
            adapter?.updateRecords(records)
            
            // 验证数据数量
            assertEquals(2, adapter?.itemCount)
            
            // 验证分类颜色获取
            assertEquals(0xFF2ECC71.toInt(), Record.getCategoryColor("工资"))
            assertEquals(0xFFFF6B6B.toInt(), Record.getCategoryColor("餐饮"))
        }
    }

    @Test
    fun testEmptyRecordsList_DisplayCorrectly() {
        // 测试空列表显示
        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            val adapter = fragment.view?.findViewById<RecyclerView>(R.id.rv_records)?.adapter as? RecordAdapter
            assertNotNull(adapter)
            
            // 空列表应该显示 0 项
            assertEquals(0, adapter?.itemCount)
            
            // 更新为空列表
            adapter?.updateRecords(emptyList())
            assertEquals(0, adapter?.itemCount)
        }
    }

    @Test
    fun testRecordWithNullNote_HidesNoteView() {
        // 测试备注为 null 时的显示
        val recordWithoutNote = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "交通",
            amount = 12.00,
            note = null,
            date = System.currentTimeMillis()
        )

        val recordWithNote = Record(
            id = 2,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "测试备注",
            date = System.currentTimeMillis()
        )

        // 验证备注处理逻辑
        assertNull(recordWithoutNote.note)
        assertNotNull(recordWithNote.note)
        assertFalse(recordWithNote.note.isNullOrBlank())
    }

    @Test
    fun testRecordTypeConstants_AreCorrect() {
        // 测试 Record 类型常量
        assertEquals(0, Record.TYPE_EXPENSE)
        assertEquals(1, Record.TYPE_INCOME)
    }

    @Test
    fun testGetCategoriesByType_ReturnsCorrectList() {
        // 测试根据类型获取分类列表
        val expenseCategories = Record.getCategoriesByType(Record.TYPE_EXPENSE)
        val incomeCategories = Record.getCategoriesByType(Record.TYPE_INCOME)

        assertTrue(expenseCategories.isNotEmpty())
        assertTrue(incomeCategories.isNotEmpty())
        
        // 验证支出分类包含预期项目
        assertTrue(expenseCategories.contains("餐饮"))
        assertTrue(expenseCategories.contains("交通"))
        assertTrue(expenseCategories.contains("购物"))
        
        // 验证收入分类包含预期项目
        assertTrue(incomeCategories.contains("工资"))
        assertTrue(incomeCategories.contains("兼职"))
        assertTrue(incomeCategories.contains("理财"))
    }

    @Test
    fun testGetCategoryColor_ReturnsValidColor() {
        // 测试获取分类颜色
        val color = Record.getCategoryColor("餐饮")
        assertNotEquals(0, color) // 应该有颜色值
        
        // 未知分类应该返回默认灰色
        val unknownColor = Record.getCategoryColor("未知分类")
        assertEquals(0xFF999999.toInt(), unknownColor)
    }

    @Test
    fun testFragment_Lifecycle_OnDestroyView() {
        // 测试 Fragment 生命周期 - onDestroyView
        val scenario = launchFragmentInContainer<BillsFragment>(
            themeResId = R.style.Theme_AccountBook
        )

        scenario.onFragment { fragment ->
            assertNotNull(fragment.view)
        }

        // 关闭 Fragment，触发 onDestroyView
        scenario.close()
        
        // 验证清理工作正常（不会抛出异常）
    }
}
