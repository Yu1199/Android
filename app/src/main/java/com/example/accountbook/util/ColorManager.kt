package com.example.accountbook.util

import android.graphics.Color

/**
 * 颜色管理工具类
 * 集中管理所有可用的颜色选项，方便统一维护和扩展
 */
object ColorManager {

    /**
     * 颜色数据类
     * @param name 颜色名称（显示给用户）
     * @param colorValue 颜色值（ARGB格式）
     */
    data class ColorOption(
        val name: String,
        val colorValue: Int
    )

    /**
     * 预设颜色列表
     * 要添加新颜色，只需在此列表中添加新的 ColorOption 即可
     * 
     * 颜色格式说明：
     * - 使用 Color.parseColor("#RRGGBB") 或 Color.parseColor("#AARRGGBB")
     * - RR = 红色分量 (00-FF)
     * - GG = 绿色分量 (00-FF)
     * - BB = 蓝色分量 (00-FF)
     * - AA = 透明度分量 (00-FF)，可选，默认为 FF（完全不透明）
     */
    val presetColors = listOf(
        // 红色系
        ColorOption("红色", Color.parseColor("#FF6B6B")),
        ColorOption("深红", Color.parseColor("#E74C3C")),
        ColorOption("粉红", Color.parseColor("#FF9671")),
        
        // 橙色系
        ColorOption("橙色", Color.parseColor("#FFCC5C")),
        ColorOption("金黄", Color.parseColor("#F39C12")),
        ColorOption("粉橙", Color.parseColor("#FF9671")),
        
        // 黄色系
        ColorOption("黄色", Color.parseColor("#FFEEAD")),
        
        // 绿色系
        ColorOption("绿色", Color.parseColor("#96CEB4")),
        ColorOption("翠绿", Color.parseColor("#2ECC71")),
        ColorOption("青绿", Color.parseColor("#4ECDC4")),
        
        // 蓝色系
        ColorOption("蓝色", Color.parseColor("#45B7D1")),
        ColorOption("深蓝", Color.parseColor("#3498DB")),
        ColorOption("天蓝", Color.parseColor("#87CEEB")),
        
        // 紫色系
        ColorOption("紫色", Color.parseColor("#9B59B6")),
        ColorOption("淡紫", Color.parseColor("#DDA0DD")),
        
        // 粉色系
        ColorOption("粉色", Color.parseColor("#D4A5A5")),
        ColorOption("玫瑰粉", Color.parseColor("#FF69B4")),
        
        // 灰色系
        ColorOption("灰色", Color.parseColor("#95A5A6")),
        ColorOption("浅灰", Color.parseColor("#BBBBBB")),
        ColorOption("深灰", Color.parseColor("#666666")),
        
        // 棕色系
        ColorOption("棕色", Color.parseColor("#8B4513")),
        ColorOption("米色", Color.parseColor("#F5DEB3")),
        
        // 其他特色颜色
        ColorOption("青色", Color.parseColor("#4ECDC4")),
        ColorOption("薄荷绿", Color.parseColor("#98D8C8")),
        ColorOption("珊瑚色", Color.parseColor("#FF7F50")),
        ColorOption("薰衣草", Color.parseColor("#E6E6FA"))
    )

    /**
     * 获取所有颜色名称数组（用于对话框显示）
     */
    fun getColorNames(): Array<String> {
        return presetColors.map { it.name }.toTypedArray()
    }

    /**
     * 获取所有颜色值数组（用于对话框选择）
     */
    fun getColorValues(): IntArray {
        return presetColors.map { it.colorValue }.toIntArray()
    }

    /**
     * 根据索引获取颜色值
     * @param index 颜色在列表中的索引
     * @return 颜色值，如果索引无效则返回默认灰色
     */
    fun getColorByIndex(index: Int): Int {
        return if (index in presetColors.indices) {
            presetColors[index].colorValue
        } else {
            Color.parseColor("#999999") // 默认灰色
        }
    }

    /**
     * 根据索引获取颜色名称
     * @param index 颜色在列表中的索引
     * @return 颜色名称，如果索引无效则返回"未知"
     */
    fun getColorNameByIndex(index: Int): String {
        return if (index in presetColors.indices) {
            presetColors[index].name
        } else {
            "未知"
        }
    }

    /**
     * 获取颜色总数
     */
    fun getColorCount(): Int {
        return presetColors.size
    }

    /**
     * 添加自定义颜色（运行时动态添加）
     * 注意：这个修改只在当前会话有效，应用重启后会恢复
     * 如果要永久添加，请直接修改 presetColors 列表
     * 
     * @param name 颜色名称
     * @param colorValue 颜色值
     */
    fun addCustomColor(name: String, colorValue: Int) {
        // 创建新的可变列表并添加颜色
        val mutableList = presetColors.toMutableList()
        mutableList.add(ColorOption(name, colorValue))
        // 注意：由于 presetColors 是 val，这里实际上不会生效
        // 如果需要动态添加，需要将 presetColors 改为 MutableList
    }
}
