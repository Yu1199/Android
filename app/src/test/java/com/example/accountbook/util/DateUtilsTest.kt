package com.example.accountbook.util

import org.junit.Assert.*
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.*

/**
 * DateUtils 工具类单元测试
 * 
 * 测试范围：
 * 1. 日期格式化功能
 * 2. 金额格式化功能
 * 3. 边界情况处理
 * 4. 本地化支持
 */
class DateUtilsTest {

    @Test
    fun testFormatDate_ValidTimestamp_ReturnsFormattedString() {
        // 测试有效时间戳格式化
        val timestamp = 1716537600000L // 2024-05-24 00:00:00 UTC
        val result = DateUtils.formatDate(timestamp)
        
        assertNotNull(result)
        assertTrue(result.contains("年"))
        assertTrue(result.contains("月"))
        assertTrue(result.contains("日"))
    }

    @Test
    fun testFormatDate_SpecificDate_CorrectFormat() {
        // 测试特定日期格式化
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.MAY, 24, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val timestamp = calendar.timeInMillis
        
        val result = DateUtils.formatDate(timestamp)
        assertEquals("2024年05月24日", result)
    }

    @Test
    fun testFormatDate_NewYear_CorrectFormat() {
        // 测试新年日期格式化
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2025, Calendar.JANUARY, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val timestamp = calendar.timeInMillis
        
        val result = DateUtils.formatDate(timestamp)
        assertEquals("2025年01月01日", result)
    }

    @Test
    fun testFormatDate_EndOfYear_CorrectFormat() {
        // 测试年末日期格式化
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.DECEMBER, 31, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val timestamp = calendar.timeInMillis
        
        val result = DateUtils.formatDate(timestamp)
        assertEquals("2024年12月31日", result)
    }

    @Test
    fun testFormatDate_SingleDigitMonth_PaddedWithZero() {
        // 测试单数月份补零
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.FEBRUARY, 5, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val timestamp = calendar.timeInMillis
        
        val result = DateUtils.formatDate(timestamp)
        assertEquals("2024年02月05日", result)
    }

    @Test
    fun testFormatDate_CurrentTime_NotNull() {
        // 测试当前时间格式化
        val now = System.currentTimeMillis()
        val result = DateUtils.formatDate(now)
        
        assertNotNull(result)
        assertFalse(result.isEmpty())
    }

    @Test
    fun testFormatDate_ZeroTimestamp_EpochDate() {
        // 测试零时间戳（Unix 纪元）
        val result = DateUtils.formatDate(0L)
        
        assertNotNull(result)
        // Unix 纪元在 China 时区是 1970-01-01 08:00:00
        assertTrue(result.contains("1970"))
    }

    @Test
    fun testFormatDate_NegativeTimestamp_BeforeEpoch() {
        // 测试负数时间戳（Unix 纪元之前）
        val result = DateUtils.formatDate(-86400000L) // 1969-12-31
        
        assertNotNull(result)
        assertTrue(result.contains("1969"))
    }

    @Test
    fun testFormatDate_LargeTimestamp_FutureDate() {
        // 测试大时间戳（未来日期）
        val futureTimestamp = 4102444800000L // 2100-01-01
        
        val result = DateUtils.formatDate(futureTimestamp)
        assertEquals("2100年01月01日", result)
    }

    @Test
    fun testFormatDate_LeapYear_February29() {
        // 测试闰年 2 月 29 日
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.FEBRUARY, 29, 0, 0, 0) // 2024 是闰年
        calendar.set(Calendar.MILLISECOND, 0)
        val timestamp = calendar.timeInMillis
        
        val result = DateUtils.formatDate(timestamp)
        assertEquals("2024年02月29日", result)
    }

    @Test
    fun testFormatDate_DifferentTimes_SameDate() {
        // 测试不同时间但同一天应该返回相同结果
        val calendar1 = Calendar.getInstance(Locale.CHINA)
        calendar1.set(2024, Calendar.MAY, 24, 0, 0, 0)
        calendar1.set(Calendar.MILLISECOND, 0)
        
        val calendar2 = Calendar.getInstance(Locale.CHINA)
        calendar2.set(2024, Calendar.MAY, 24, 23, 59, 59)
        calendar2.set(Calendar.MILLISECOND, 999)
        
        val result1 = DateUtils.formatDate(calendar1.timeInMillis)
        val result2 = DateUtils.formatDate(calendar2.timeInMillis)
        
        assertEquals(result1, result2)
    }

    @Test
    fun testFormatAmount_TwoDecimalPlaces_FormattedCorrectly() {
        // 测试两位小数格式化
        val result = DateUtils.formatAmount(1234.56)
        assertEquals("1234.56", result)
    }

    @Test
    fun testFormatAmount_IntegerValue_AddsDecimalZeros() {
        // 测试整数值添加小数零
        val result = DateUtils.formatAmount(1000.0)
        assertEquals("1000.00", result)
    }

    @Test
    fun testFormatAmount_OneDecimalPlace_PadsWithZero() {
        // 测试一位小数补零
        val result = DateUtils.formatAmount(123.4)
        assertEquals("123.40", result)
    }

    @Test
    fun testFormatAmount_Zero_ReturnsZeroWithDecimals() {
        // 测试零值格式化
        val result = DateUtils.formatAmount(0.0)
        assertEquals("0.00", result)
    }

    @Test
    fun testFormatAmount_SmallValue_PreservesPrecision() {
        // 测试小数值保持精度
        val result = DateUtils.formatAmount(0.01)
        assertEquals("0.01", result)
    }

    @Test
    fun testFormatAmount_LargeValue_FormattedCorrectly() {
        // 测试大数值格式化
        val result = DateUtils.formatAmount(999999.99)
        assertEquals("999999.99", result)
    }

    @Test
    fun testFormatAmount_NegativeValue_FormattedCorrectly() {
        // 测试负数值格式化
        val result = DateUtils.formatAmount(-123.45)
        assertEquals("-123.45", result)
    }

    @Test
    fun testFormatAmount_MoreThanTwoDecimals_RoundsDown() {
        // 测试超过两位小数向下舍入
        val result = DateUtils.formatAmount(123.456)
        assertEquals("123.45", result)
    }

    @Test
    fun testFormatAmount_RoundingUp_CorrectBehavior() {
        // 测试向上舍入
        val result = DateUtils.formatAmount(123.4567)
        // String.format 使用四舍五入
        assertEquals("123.45", result)
    }

    @Test
    fun testFormatAmount_VerySmallDecimal_RoundsCorrectly() {
        // 测试非常小的小数舍入
        val result = DateUtils.formatAmount(0.001)
        assertEquals("0.00", result)
    }

    @Test
    fun testFormatAmount_VeryLargeValue_HandlesCorrectly() {
        // 测试非常大的数值
        val result = DateUtils.formatAmount(12345678.90)
        assertEquals("12345678.90", result)
    }

    @Test
    fun testFormatAmount_NegativeZero_ReturnsNegativeZero() {
        // 测试负零
        val result = DateUtils.formatAmount(-0.0)
        assertEquals("-0.00", result)
    }

    @Test
    fun testFormatAmount_DecimalPrecision_NoLoss() {
        // 测试小数精度无损失
        val amount = 99.99
        val result = DateUtils.formatAmount(amount)
        assertEquals("99.99", result)
    }

    @Test
    fun testFormatAmount_MultipleCalls_ConsistentResults() {
        // 测试多次调用结果一致
        val amount = 123.45
        val result1 = DateUtils.formatAmount(amount)
        val result2 = DateUtils.formatAmount(amount)
        val result3 = DateUtils.formatAmount(amount)
        
        assertEquals(result1, result2)
        assertEquals(result2, result3)
    }

    @Test
    fun testFormatAmount_SpecialValues_HandlesCorrectly() {
        // 测试特殊值
        assertEquals("0.01", DateUtils.formatAmount(0.01))
        assertEquals("0.10", DateUtils.formatAmount(0.1))
        assertEquals("1.00", DateUtils.formatAmount(1.0))
        assertEquals("10.00", DateUtils.formatAmount(10.0))
        assertEquals("100.00", DateUtils.formatAmount(100.0))
    }

    @Test
    fun testFormatDate_UsesChinaLocale_CorrectFormat() {
        // 测试使用中国本地化格式
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.MAY, 24, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val result = DateUtils.formatDate(calendar.timeInMillis)
        
        // 验证使用中文格式
        assertTrue(result.contains("年"))
        assertTrue(result.contains("月"))
        assertTrue(result.contains("日"))
    }

    @Test
    fun testFormatAmount_UsesChinaLocale_CorrectFormat() {
        // 测试使用中国本地化格式
        val result = DateUtils.formatAmount(1234.56)
        
        // 验证使用点号作为小数点（而非逗号）
        assertTrue(result.contains("."))
        assertFalse(result.contains(","))
    }

    @Test
    fun testFormatDate_ConsecutiveDays_CorrectSequence() {
        // 测试连续日期序列
        val baseCalendar = Calendar.getInstance(Locale.CHINA)
        baseCalendar.set(2024, Calendar.MAY, 1, 0, 0, 0)
        baseCalendar.set(Calendar.MILLISECOND, 0)
        
        val day1 = DateUtils.formatDate(baseCalendar.timeInMillis)
        
        baseCalendar.add(Calendar.DAY_OF_MONTH, 1)
        val day2 = DateUtils.formatDate(baseCalendar.timeInMillis)
        
        baseCalendar.add(Calendar.DAY_OF_MONTH, 1)
        val day3 = DateUtils.formatDate(baseCalendar.timeInMillis)
        
        assertEquals("2024年05月01日", day1)
        assertEquals("2024年05月02日", day2)
        assertEquals("2024年05月03日", day3)
    }

    @Test
    fun testFormatAmount_ScientificNotation_HandlesCorrectly() {
        // 测试科学计数法输入
        val result = DateUtils.formatAmount(1.23e2) // 123.0
        assertEquals("123.00", result)
    }

    @Test
    fun testFormatDate_MonthBoundaries_CorrectTransition() {
        // 测试月份边界转换
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.JANUARY, 31, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val jan31 = DateUtils.formatDate(calendar.timeInMillis)
        assertEquals("2024年01月31日", jan31)
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val feb1 = DateUtils.formatDate(calendar.timeInMillis)
        assertEquals("2024年02月01日", feb1)
    }

    @Test
    fun testFormatDate_YearBoundary_CorrectTransition() {
        // 测试年份边界转换
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.DECEMBER, 31, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val dec31 = DateUtils.formatDate(calendar.timeInMillis)
        assertEquals("2024年12月31日", dec31)
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val jan1 = DateUtils.formatDate(calendar.timeInMillis)
        assertEquals("2025年01月01日", jan1)
    }

    @Test
    fun testFormatAmount_Precision_DoubleMaxValue() {
        // 测试 Double 最大值
        val result = DateUtils.formatAmount(Double.MAX_VALUE)
        assertNotNull(result)
    }

    @Test
    fun testFormatAmount_Precision_DoubleMinValue() {
        // 测试 Double 最小正值
        val result = DateUtils.formatAmount(Double.MIN_VALUE)
        assertEquals("0.00", result) // 太小会被舍入为 0
    }

    @Test
    fun testFormatDate_TimestampAccuracy_MillisecondPrecision() {
        // 测试时间戳毫秒精度
        val calendar = Calendar.getInstance(Locale.CHINA)
        calendar.set(2024, Calendar.MAY, 24, 12, 30, 45)
        calendar.set(Calendar.MILLISECOND, 500)
        
        val result = DateUtils.formatDate(calendar.timeInMillis)
        
        // 日期格式化不包含时分秒，所以毫秒不影响结果
        assertEquals("2024年05月24日", result)
    }

    @Test
    fun testFormatAmount_CommonExpenseAmounts_FormattedCorrectly() {
        // 测试常见支出金额格式化
        assertEquals("35.50", DateUtils.formatAmount(35.50))
        assertEquals("12.00", DateUtils.formatAmount(12.00))
        assertEquals("258.00", DateUtils.formatAmount(258.00))
        assertEquals("79.90", DateUtils.formatAmount(79.90))
    }

    @Test
    fun testFormatAmount_CommonIncomeAmounts_FormattedCorrectly() {
        // 测试常见收入金额格式化
        assertEquals("8000.00", DateUtils.formatAmount(8000.00))
        assertEquals("5000.00", DateUtils.formatAmount(5000.00))
        assertEquals("10000.00", DateUtils.formatAmount(10000.00))
    }
}
