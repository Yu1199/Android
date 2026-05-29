package com.example.accountbook.data.repository

import com.example.accountbook.data.dao.CategorySummary
import com.example.accountbook.data.dao.MonthlyStats
import com.example.accountbook.data.dao.RecordDao
import com.example.accountbook.data.model.Record

class RecordRepository(private val dao: RecordDao) {

    suspend fun getAllRecords(): List<Record> = dao.getAllRecords()
    suspend fun getTotalIncome(): Double? = dao.getTotalIncome()
    suspend fun getTotalExpense(): Double? = dao.getTotalExpense()
    suspend fun getCategorySummary(type: Int): List<CategorySummary> = dao.getCategorySummary(type)
    suspend fun getRecordsByCategory(category: String): List<Record> = dao.getRecordsByCategory(category)
    suspend fun getRecordsByType(type: Int): List<Record> = dao.getRecordsByType(type)
    suspend fun getRecordsByCategoryAndType(category: String, type: Int): List<Record> = dao.getRecordsByCategoryAndType(category, type)
    suspend fun getMonthlyStats(): List<MonthlyStats> = dao.getMonthlyStats()
    suspend fun getRecordsByMonth(month: String): List<Record> = dao.getRecordsByMonth(month)
    suspend fun searchRecords(keyword: String): List<Record> = dao.searchRecords(keyword)

    suspend fun insert(record: Record): Long = dao.insert(record)
    suspend fun update(record: Record) = dao.update(record)
    suspend fun delete(record: Record) = dao.delete(record)
    suspend fun deleteById(id: Long) = dao.deleteById(id)
}