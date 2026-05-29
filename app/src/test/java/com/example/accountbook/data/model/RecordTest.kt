package com.example.accountbook.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Record 数据模型单元测试
 * 
 * 测试范围：
 * 1. 数据类基本功能（构造、copy、equals）
 * 2. 分类列表获取
 * 3. 分类颜色获取
 * 4. 类型常量验证
 */
class RecordTest {

    @Test
    fun testRecord_Creation_Expense_Success() {
        // 测试创建支出记录
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐外卖",
            date = 1716537600000L
        )

        assertEquals(1, record.id)
        assertEquals(Record.TYPE_EXPENSE, record.type)
        assertEquals("餐饮", record.category)
        assertEquals(35.50, record.amount, 0.001)
        assertEquals("午餐外卖", record.note)
        assertEquals(1716537600000L, record.date)
    }

    @Test
    fun testRecord_Creation_Income_Success() {
        // 测试创建收入记录
        val record = Record(
            id = 2,
            type = Record.TYPE_INCOME,
            category = "工资",
            amount = 8000.00,
            note = null,
            date = 1716537600000L
        )

        assertEquals(2, record.id)
        assertEquals(Record.TYPE_INCOME, record.type)
        assertEquals("工资", record.category)
        assertEquals(8000.00, record.amount, 0.001)
        assertNull(record.note)
        assertEquals(1716537600000L, record.date)
    }

    @Test
    fun testRecord_DefaultValues_Correct() {
        // 测试默认值
        val record = Record(
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            date = 1716537600000L
        )

        assertEquals(0, record.id) // autoGenerate 默认为 0
        assertNull(record.note) // note 默认为 null
    }

    @Test
    fun testRecord_Copy_ModifyAmount_Success() {
        // 测试 copy 方法修改金额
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

    @Test
    fun testRecord_Copy_ModifyNote_Success() {
        // 测试 copy 方法修改备注
        val original = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = null,
            date = 1716537600000L
        )

        val copied = original.copy(note = "晚餐")

        assertEquals(1, copied.id)
        assertEquals("晚餐", copied.note)
    }

    @Test
    fun testRecord_Equals_SameValues_ReturnsTrue() {
        // 测试 equals - 相同值返回 true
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

        assertEquals(record1, record2)
        assertEquals(record1.hashCode(), record2.hashCode())
    }

    @Test
    fun testRecord_Equals_DifferentId_ReturnsFalse() {
        // 测试 equals - 不同 ID 返回 false
        val record1 = Record(id = 1, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 35.50, date = 1716537600000L)
        val record2 = Record(id = 2, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 35.50, date = 1716537600000L)

        assertNotEquals(record1, record2)
    }

    @Test
    fun testRecord_ToString_ContainsKeyInfo() {
        // 测试 toString 包含关键信息
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "午餐",
            date = 1716537600000L
        )

        val str = record.toString()
        assertTrue(str.contains("1"))
        assertTrue(str.contains("餐饮"))
        assertTrue(str.contains("35.5"))
    }

    @Test
    fun testTypeConstants_ExpenseIsZero() {
        // 测试支出类型常量为 0
        assertEquals(0, Record.TYPE_EXPENSE)
    }

    @Test
    fun testTypeConstants_IncomeIsOne() {
        // 测试收入类型常量为 1
        assertEquals(1, Record.TYPE_INCOME)
    }

    @Test
    fun testExpenseCategories_NotEmpty() {
        // 测试支出分类列表非空
        assertTrue(Record.EXPENSE_CATEGORIES.isNotEmpty())
    }

    @Test
    fun testIncomeCategories_NotEmpty() {
        // 测试收入分类列表非空
        assertTrue(Record.INCOME_CATEGORIES.isNotEmpty())
    }

    @Test
    fun testExpenseCategories_ContainsExpectedItems() {
        // 测试支出分类包含预期项目
        val categories = Record.EXPENSE_CATEGORIES.map { it.first }
        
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
    fun testIncomeCategories_ContainsExpectedItems() {
        // 测试收入分类包含预期项目
        val categories = Record.INCOME_CATEGORIES.map { it.first }
        
        assertTrue(categories.contains("工资"))
        assertTrue(categories.contains("兼职"))
        assertTrue(categories.contains("理财"))
        assertTrue(categories.contains("红包"))
        assertTrue(categories.contains("其他"))
    }

    @Test
    fun testExpenseCategories_HasValidColors() {
        // 测试支出分类都有有效的颜色值
        Record.EXPENSE_CATEGORIES.forEach { (category, color) ->
            assertNotNull(category)
            assertNotEquals(0, color)
        }
    }

    @Test
    fun testIncomeCategories_HasValidColors() {
        // 测试收入分类都有有效的颜色值
        Record.INCOME_CATEGORIES.forEach { (category, color) ->
            assertNotNull(category)
            assertNotEquals(0, color)
        }
    }

    @Test
    fun testGetCategoriesByType_Expense_ReturnsCorrectList() {
        // 测试根据类型获取支出分类
        val categories = Record.getCategoriesByType(Record.TYPE_EXPENSE)
        
        assertEquals(8, categories.size)
        assertTrue(categories.contains("餐饮"))
        assertTrue(categories.contains("交通"))
    }

    @Test
    fun testGetCategoriesByType_Income_ReturnsCorrectList() {
        // 测试根据类型获取收入分类
        val categories = Record.getCategoriesByType(Record.TYPE_INCOME)
        
        assertEquals(5, categories.size)
        assertTrue(categories.contains("工资"))
        assertTrue(categories.contains("兼职"))
    }

    @Test
    fun testGetCategoryColor_KnownCategory_ReturnsCorrectColor() {
        // 测试已知分类返回正确颜色
        assertEquals(0xFFFF6B6B.toInt(), Record.getCategoryColor("餐饮"))
        assertEquals(0xFF2ECC71.toInt(), Record.getCategoryColor("工资"))
        assertEquals(0xFF4ECDC4.toInt(), Record.getCategoryColor("交通"))
    }

    @Test
    fun testGetCategoryColor_UnknownCategory_ReturnsDefaultGray() {
        // 测试未知分类返回默认灰色
        val color = Record.getCategoryColor("未知分类")
        assertEquals(0xFF999999.toInt(), color)
    }

    @Test
    fun testGetCategoryColor_NullCategory_ReturnsDefaultGray() {
        // 测试空分类返回默认灰色
        val color = Record.getCategoryColor("")
        assertEquals(0xFF999999.toInt(), color)
    }

    @Test
    fun testExpenseCategories_AllHaveUniqueNames() {
        // 测试支出分类名称唯一性
        val names = Record.EXPENSE_CATEGORIES.map { it.first }
        assertEquals(names.size, names.distinct().size)
    }

    @Test
    fun testIncomeCategories_AllHaveUniqueNames() {
        // 测试收入分类名称唯一性
        val names = Record.INCOME_CATEGORIES.map { it.first }
        assertEquals(names.size, names.distinct().size)
    }

    @Test
    fun testRecord_Amount_PositiveValue() {
        // 测试金额为正值
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            date = System.currentTimeMillis()
        )

        assertTrue(record.amount > 0)
    }

    @Test
    fun testRecord_Amount_ZeroValue() {
        // 测试金额为零
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 0.0,
            date = System.currentTimeMillis()
        )

        assertEquals(0.0, record.amount, 0.001)
    }

    @Test
    fun testRecord_Category_FirstCharacter_Extraction() {
        // 测试分类首字符提取
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮美食",
            amount = 35.50,
            date = System.currentTimeMillis()
        )

        assertEquals('餐', record.category.first())
    }

    @Test
    fun testRecord_Note_BlankString_IsHandled() {
        // 测试空白字符串备注
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            note = "",
            date = System.currentTimeMillis()
        )

        assertEquals("", record.note)
        assertTrue(record.note.isNullOrBlank())
    }

    @Test
    fun testRecord_Date_CurrentTimestamp() {
        // 测试使用当前时间戳
        val now = System.currentTimeMillis()
        val record = Record(
            id = 1,
            type = Record.TYPE_EXPENSE,
            category = "餐饮",
            amount = 35.50,
            date = now
        )

        assertEquals(now, record.date)
    }

    @Test
    fun testRecord_ListOperations_FilterByType() {
        // 测试按类型过滤记录
        val records = listOf(
            Record(id = 1, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 35.50, date = System.currentTimeMillis()),
            Record(id = 2, type = Record.TYPE_INCOME, category = "工资", amount = 8000.00, date = System.currentTimeMillis()),
            Record(id = 3, type = Record.TYPE_EXPENSE, category = "交通", amount = 12.00, date = System.currentTimeMillis())
        )

        val expenses = records.filter { it.type == Record.TYPE_EXPENSE }
        val incomes = records.filter { it.type == Record.TYPE_INCOME }

        assertEquals(2, expenses.size)
        assertEquals(1, incomes.size)
    }

    @Test
    fun testRecord_ListOperations_CalculateTotalAmount() {
        // 测试计算总金额
        val records = listOf(
            Record(id = 1, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 35.50, date = System.currentTimeMillis()),
            Record(id = 2, type = Record.TYPE_EXPENSE, category = "交通", amount = 12.00, date = System.currentTimeMillis()),
            Record(id = 3, type = Record.TYPE_EXPENSE, category = "购物", amount = 100.00, date = System.currentTimeMillis())
        )

        val total = records.sumOf { it.amount }
        assertEquals(147.50, total, 0.001)
    }

    @Test
    fun testRecord_ListOperations_GroupByCategory() {
        // 测试按分类分组
        val records = listOf(
            Record(id = 1, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 35.50, date = System.currentTimeMillis()),
            Record(id = 2, type = Record.TYPE_EXPENSE, category = "餐饮", amount = 50.00, date = System.currentTimeMillis()),
            Record(id = 3, type = Record.TYPE_EXPENSE, category = "交通", amount = 12.00, date = System.currentTimeMillis())
        )

        val grouped = records.groupBy { it.category }
        
        assertEquals(2, grouped.size)
        assertEquals(2, grouped["餐饮"]?.size)
        assertEquals(1, grouped["交通"]?.size)
    }
}
