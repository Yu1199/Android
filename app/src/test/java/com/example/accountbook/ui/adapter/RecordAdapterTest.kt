package com.example.accountbook.ui.adapter

import com.example.accountbook.data.model.Record
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * RecordAdapter 本地单元测试
 * 
 * 测试范围：
 * 1. Record数据类的功能
 * 2. 分类颜色获取
 * 3. 分类列表获取
 * 4. 数据类型常量
 * 
 * 注意：UI相关的测试（ViewHolder、点击事件等）应该在 androidTest 中进行
 */
class RecordAdapterTest {

    @Before
    fun setUp() {
        // 本地单元测试不需要初始化适配器
        // UI测试应该在 androidTest 中进行
    }

    @Test
    fun testRecordCategoryColor_ExpenseCategories_CorrectColors() {
        // 测试支出分类颜色
        assertEquals(0xFFFF6B6B.toInt(), Record.getCategoryColor("餐饮"))
        assertEquals(0xFF4ECDC4.toInt(), Record.getCategoryColor("交通"))
        assertEquals(0xFF45B7D1.toInt(), Record.getCategoryColor("购物"))
        assertEquals(0xFF96CEB4.toInt(), Record.getCategoryColor("娱乐"))
        assertEquals(0xFFFFEAA7.toInt(), Record.getCategoryColor("住房"))
        assertEquals(0xFFDDA0DD.toInt(), Record.getCategoryColor("医疗"))
        assertEquals(0xFF98D8C8.toInt(), Record.getCategoryColor("教育"))
        assertEquals(0xFFBBBBBB.toInt(), Record.getCategoryColor("其他"))
    }

    @Test
    fun testRecordCategoryColor_IncomeCategories_CorrectColors() {
        // 测试收入分类颜色
        assertEquals(0xFF2ECC71.toInt(), Record.getCategoryColor("工资"))
        assertEquals(0xFF3498DB.toInt(), Record.getCategoryColor("兼职"))
        assertEquals(0xFFF39C12.toInt(), Record.getCategoryColor("理财"))
        assertEquals(0xFFE74C3C.toInt(), Record.getCategoryColor("红包"))
        assertEquals(0xFF95A5A6.toInt(), Record.getCategoryColor("其他"))
    }

    @Test
    fun testRecordCategoryColor_UnknownCategory_ReturnsDefaultGray() {
        // 测试未知分类返回默认灰色
        val color = Record.getCategoryColor("未知分类")
        assertEquals(0xFF999999.toInt(), color)
    }

    @Test
    fun testRecordTypeConstants_AreCorrect() {
        // 测试 Record 类型常量值
        assertEquals(0, Record.TYPE_EXPENSE)
        assertEquals(1, Record.TYPE_INCOME)
    }

    @Test
    fun testGetCategoriesByType_Expense_ReturnsCorrectList() {
        // 测试获取支出分类列表
        val categories = Record.getCategoriesByType(Record.TYPE_EXPENSE)
        
        assertTrue(categories.contains("餐饮"))
        assertTrue(categories.contains("交通"))
        assertTrue(categories.contains("购物"))
        assertTrue(categories.contains("娱乐"))
        assertTrue(categories.contains("住房"))
        assertTrue(categories.contains("医疗"))
        assertTrue(categories.contains("教育"))
        assertTrue(categories.contains("其他"))
    }

    @Test
    fun testGetCategoriesByType_Income_ReturnsCorrectList() {
        // 测试获取收入分类列表
        val categories = Record.getCategoriesByType(Record.TYPE_INCOME)
        
        assertTrue(categories.contains("工资"))
        assertTrue(categories.contains("兼职"))
        assertTrue(categories.contains("理财"))
        assertTrue(categories.contains("红包"))
        assertTrue(categories.contains("其他"))
    }

    @Test
    fun testRecordDataClass_EqualsAndHashCode_Works() {
        // 测试 Record 数据类的 equals 和 hashCode
        val record1 = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        val record2 = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        val record3 = Record(
            id = 2,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        assertEquals(record1, record2)
        assertNotEquals(record1, record3)
        assertEquals(record1.hashCode(), record2.hashCode())
    }

    @Test
    fun testRecordDataClass_Copy_Works() {
        // 测试 Record 数据类的 copy 方法
        val original = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        val copied = original.copy(amount = 50.00)

        assertEquals(1, copied.id)
        assertEquals(Record.TYPE_EXPENSE, copied.type)
        assertEquals("餐饮", copied.category)
        assertEquals(50.00, copied.amount, 0.001)
        assertEquals("午餐", copied.note)
        assertEquals(1716537600000L, copied.date)
    }
}
