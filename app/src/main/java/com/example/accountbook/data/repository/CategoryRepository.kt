package com.example.accountbook.data.repository

import com.example.accountbook.data.dao.CategoryDao
import com.example.accountbook.data.model.Category

class CategoryRepository(private val dao: CategoryDao) {

    suspend fun getAllCategories(): List<Category> = dao.getAllCategories()
    suspend fun getCategoriesByType(type: Int): List<Category> = dao.getCategoriesByType(type)
    suspend fun getCategoryById(id: Long): Category? = dao.getCategoryById(id)

    suspend fun insert(category: Category): Long = dao.insert(category)
    suspend fun update(category: Category) = dao.update(category)
    suspend fun delete(category: Category) = dao.delete(category)
    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun insertDefaultCategories(categories: List<Category>) = dao.insertDefaultCategories(categories)
}
