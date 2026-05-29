package com.example.accountbook.util

import android.content.Context
import android.os.Environment
import com.example.accountbook.data.model.Record
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    /**
     * 将记录导出为CSV文件
     */
    fun exportToCsv(context: Context, records: List<Record>): Result<String> {
        return try {
            // 创建CSV内容
            val csvContent = buildCsvContent(records)
            
            // 生成文件名
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "account_book_$timeStamp.csv"
            
            // 优先尝试使用应用私有目录（不需要权限）
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
            
            // 写入文件
            FileWriter(file).use { writer ->
                writer.write(csvContent)
            }
            
            Result.success("${file.name} (应用私有目录)")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * 构建CSV内容
     */
    private fun buildCsvContent(records: List<Record>): String {
        val sb = StringBuilder()
        
        // 添加BOM头，确保Excel正确识别UTF-8编码
        sb.append("\uFEFF")
        
        // 添加表头
        sb.append("日期,类型,分类,金额,备注\n")
        
        // 添加数据行
        for (record in records) {
            val dateStr = DateUtils.formatDate(record.date)
            val typeStr = if (record.type == Record.TYPE_INCOME) "收入" else "支出"
            val category = record.category
            val amount = String.format("%.2f", record.amount)
            // 处理备注中的特殊字符
            val note = if (record.note.isNullOrBlank()) {
                ""
            } else {
                // 替换逗号、换行符和引号，避免CSV格式问题
                record.note
                    .replace("\"", "\"\"")
                    .replace(",", "，")
                    .replace("\n", " ")
                    .replace("\r", " ")
            }
            
            sb.append("$dateStr,$typeStr,$category,$amount,$note\n")
        }
        
        return sb.toString()
    }
}
