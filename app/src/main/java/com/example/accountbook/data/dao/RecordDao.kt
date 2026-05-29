package com.example.accountbook.data.dao
import androidx.room.*
import com.example.accountbook.data.model.Record

/** 分类汇总数据（用于饼图） */
data class CategorySummary(
    val category: String,
    val total: Double
)

/** 月度统计数据 */
data class MonthlyStats(
    val month: String,      // 格式：YYYY-MM
    val income: Double,     // 月收入
    val expense: Double     // 月支出
)

@Dao
interface RecordDao {

    // ===== 查询 =====

    @Query("SELECT * FROM records ORDER BY date DESC")
    suspend fun getAllRecords(): List<Record>

    @Query("SELECT SUM(amount) FROM records WHERE type = ${Record.TYPE_INCOME}")
    suspend fun getTotalIncome(): Double?

    @Query("SELECT SUM(amount) FROM records WHERE type = ${Record.TYPE_EXPENSE}")
    suspend fun getTotalExpense(): Double?

    @Query("SELECT * FROM records WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getRecordsByDateRange(startDate: Long, endDate: Long): List<Record>

    @Query("SELECT * FROM records WHERE category = :category ORDER BY date DESC")
    suspend fun getRecordsByCategory(category: String): List<Record>

    @Query("SELECT * FROM records WHERE type = :type ORDER BY date DESC")
    suspend fun getRecordsByType(type: Int): List<Record>

    @Query("SELECT * FROM records WHERE category = :category AND type = :type ORDER BY date DESC")
    suspend fun getRecordsByCategoryAndType(category: String, type: Int): List<Record>

    @Query("SELECT category, SUM(amount) AS total FROM records WHERE type = :type GROUP BY category ORDER BY total DESC")
    suspend fun getCategorySummary(type: Int): List<CategorySummary>

    // 按月统计收入和支出
    @Query("SELECT strftime('%Y-%m', datetime(date/1000, 'unixepoch')) as month, SUM(CASE WHEN type = ${Record.TYPE_INCOME} THEN amount ELSE 0 END) as income, SUM(CASE WHEN type = ${Record.TYPE_EXPENSE} THEN amount ELSE 0 END) as expense FROM records GROUP BY month ORDER BY month DESC LIMIT 12")
    suspend fun getMonthlyStats(): List<MonthlyStats>

    // 按月份查询记录
    @Query("SELECT * FROM records WHERE strftime('%Y-%m', datetime(date/1000, 'unixepoch')) = :month ORDER BY date DESC")
    suspend fun getRecordsByMonth(month: String): List<Record>

    // 智能搜索 - 按关键词搜索（分类或备注）
    @Query("SELECT * FROM records WHERE category LIKE '%' || :keyword || '%' OR note LIKE '%' || :keyword || '%' ORDER BY date DESC")
    suspend fun searchRecords(keyword: String): List<Record>

    // ===== 增删改 =====

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: Record): Long

    @Update
    suspend fun update(record: Record)

    @Delete
    suspend fun delete(record: Record)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)
}