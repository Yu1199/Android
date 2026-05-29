# 颜色管理器使用说明

## 📍 文件位置
`app/src/main/java/com/example/accountbook/util/ColorManager.kt`

## 🎨 如何添加新颜色

### 方法一：在预设列表中添加（推荐）

打开 `ColorManager.kt` 文件，找到 `presetColors` 列表，按照以下格式添加新颜色：

```kotlin
val presetColors = listOf(
    // ... 现有颜色 ...
    
    // 添加你的新颜色
    ColorOption("颜色名称", Color.parseColor("#颜色代码")),
)
```

#### 示例：添加一个青绿色

```kotlin
ColorOption("青绿色", Color.parseColor("#00CED1")),
```

### 方法二：按色系分组添加（更清晰）

为了便于管理，建议按色系分组添加：

```kotlin
val presetColors = listOf(
    // 红色系
    ColorOption("红色", Color.parseColor("#FF6B6B")),
    ColorOption("深红", Color.parseColor("#E74C3C")),
    
    // 蓝色系
    ColorOption("蓝色", Color.parseColor("#45B7D1")),
    ColorOption("深蓝", Color.parseColor("#3498DB")),
    
    // 在这里添加新的色系
    // 青绿色系
    ColorOption("青绿", Color.parseColor("#00CED1")),
    ColorOption("薄荷青", Color.parseColor("#98FB98")),
)
```

## 🎯 颜色代码格式

### 基本格式
- **6位十六进制**：`#RRGGBB` （不透明）
  - 例如：`#FF6B6B` （红色）
  
- **8位十六进制**：`#AARRGGBB` （带透明度）
  - 例如：`#80FF6B6B` （50%透明的红色）

### 颜色分量说明
```
#RRGGBB
 | | |
 | | └─ Blue  (蓝色分量: 00-FF)
 | └─── Green (绿色分量: 00-FF)
 └───── Red   (红色分量: 00-FF)
```

### 常用颜色参考

| 颜色名称 | 颜色代码 | 效果 |
|---------|---------|------|
| 纯红 | #FF0000 | 🔴 |
| 纯绿 | #00FF00 | 🟢 |
| 纯蓝 | #0000FF | 🔵 |
| 纯白 | #FFFFFF | ⚪ |
| 纯黑 | #000000 | ⚫ |
| 黄色 | #FFFF00 | 🟡 |
| 青色 | #00FFFF | 🔷 |
| 品红 | #FF00FF | 🟣 |

## 💡 获取颜色代码的方法

### 方法1：使用在线颜色选择器
1. 访问 https://htmlcolorcodes.com/
2. 选择你喜欢的颜色
3. 复制 HEX 代码（例如：#FF6B6B）

### 方法2：使用设计工具
- Figma、Sketch、Photoshop 等工具都可以获取颜色代码

### 方法3：从现有颜色中选取
查看项目中已有的颜色，选择相近的进行调整

## 📝 添加颜色的完整步骤

1. **打开文件**：`ColorManager.kt`

2. **找到位置**：在 `presetColors` 列表中找到合适的位置

3. **添加代码**：
   ```kotlin
   ColorOption("我的颜色", Color.parseColor("#123456")),
   ```

4. **保存文件**：Ctrl + S

5. **重新编译**：运行应用查看效果

## ✨ 最佳实践

### 1. 命名规范
- 使用简洁明了的中文名称
- 避免重复名称
- 建议使用"颜色+深浅"的格式，如："深蓝"、"浅蓝"

### 2. 颜色分组
按色系分组，便于查找和管理：
```kotlin
// 红色系
ColorOption("红色", ...),
ColorOption("深红", ...),

// 蓝色系
ColorOption("蓝色", ...),
ColorOption("深蓝", ...),
```

### 3. 颜色数量
- 建议保持在 20-30 种颜色之间
- 太多会让用户选择困难
- 太少可能不够用

### 4. 颜色搭配
确保颜色之间有足够的对比度，避免过于相似的颜色

## 🔧 高级用法

### 动态添加颜色（不推荐）
如果需要运行时动态添加颜色，可以修改 `ColorManager`：

```kotlin
// 将 presetColors 改为可变列表
private val _presetColors = mutableListOf(
    ColorOption("红色", Color.parseColor("#FF6B6B")),
    // ...
)

val presetColors: List<ColorOption> get() = _presetColors

fun addColor(name: String, colorValue: Int) {
    _presetColors.add(ColorOption(name, colorValue))
}
```

### 从配置文件加载
可以将颜色配置放在 JSON 或 XML 文件中，运行时加载。

## ❓ 常见问题

### Q: 添加颜色后没有生效？
A: 确保：
1. 保存了文件
2. 重新编译了项目
3. 颜色代码格式正确（以 # 开头）

### Q: 颜色显示不正确？
A: 检查：
1. 颜色代码是否正确（6位或8位十六进制）
2. 是否有拼写错误
3. Color.parseColor() 是否能解析该颜色

### Q: 如何删除颜色？
A: 直接从 `presetColors` 列表中删除对应的 `ColorOption` 行即可。

## 📚 参考资源

- Android Color 文档：https://developer.android.com/reference/android/graphics/Color
- 颜色选择器：https://htmlcolorcodes.com/
- Material Design 颜色系统：https://material.io/design/color/

---

**提示**：每次添加新颜色后，建议运行应用测试一下，确保颜色显示正常！
