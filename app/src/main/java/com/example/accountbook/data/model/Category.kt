package com.example.accountbook.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,              // 分类名称

    @ColumnInfo(name = "type")
    val type: Int,                 // 0=支出, 1=收入

    @ColumnInfo(name = "color")
    val color: Int,                // 颜色值

    @ColumnInfo(name = "icon")
    val icon: String? = null,      // 图标（可选）

    @ColumnInfo(name = "isDefault")
    val isDefault: Boolean = false // 是否为默认分类
) {
    companion object {
        const val TYPE_EXPENSE = 0
        const val TYPE_INCOME = 1
    }
}
