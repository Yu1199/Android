# 快速添加颜色示例

## 🚀 30秒快速添加颜色

### 步骤1：打开文件
找到并打开：`app/src/main/java/com/example/accountbook/util/ColorManager.kt`

### 步骤2：找到预设颜色列表
找到这段代码（大约在第32行）：
```kotlin
val presetColors = listOf(
    // 红色系
    ColorOption("红色", Color.parseColor("#FF6B6B")),
    // ... 更多颜色 ...
)
```

### 步骤3：添加你的颜色
在列表末尾（最后一个颜色的逗号后面）添加新行：

```kotlin
// 添加新颜色 - 示例
ColorOption("青绿色", Color.parseColor("#00CED1")),
ColorOption("珊瑚红", Color.parseColor("#FF7F50")),
ColorOption("天空蓝", Color.parseColor("#87CEEB")),
```

### 步骤4：保存并运行
- 按 `Ctrl + S` 保存
- 重新编译运行应用
- 在分类管理中点击"选择颜色"即可看到新颜色

---

## 📋 常用颜色代码速查表

复制以下任意一行，粘贴到 `presetColors` 列表中即可：

### 热门颜色
```kotlin
ColorOption("青绿色", Color.parseColor("#00CED1")),
ColorOption("珊瑚红", Color.parseColor("#FF7F50")),
ColorOption("天空蓝", Color.parseColor("#87CEEB")),
ColorOption="柠檬黄", Color.parseColor("#FFF44F")),
ColorOption("薰衣草", Color.parseColor("#E6E6FA")),
ColorOption("薄荷绿", Color.parseColor("#98FB98")),
ColorOption("玫瑰粉", Color.parseColor("#FF69B4")),
ColorOption("橄榄绿", Color.parseColor("#808000")),
ColorOption("宝石蓝", Color.parseColor("#4169E1")),
ColorOption("琥珀色", Color.parseColor("#FFBF00")),
```

### 深色系
```kotlin
ColorOption("深紫色", Color.parseColor("#4B0082")),
ColorOption("深青色", Color.parseColor("#008B8B")),
ColorOption("深粉色", Color.parseColor("#FF1493")),
ColorOption("深橙色", Color.parseColor("#FF8C00")),
```

### 浅色系
```kotlin
ColorOption("浅粉色", Color.parseColor("#FFB6C1")),
ColorOption("浅蓝色", Color.parseColor("#ADD8E6")),
ColorOption("浅绿色", Color.parseColor("#90EE90")),
ColorOption("浅黄色", Color.parseColor("#FFFFE0")),
```

### 金属色
```kotlin
ColorOption("金色", Color.parseColor("#FFD700")),
ColorOption("银色", Color.parseColor("#C0C0C0")),
ColorOption("铜色", Color.parseColor("#B87333")),
ColorOption("青铜色", Color.parseColor("#CD7F32")),
```

---

## 💡 实用技巧

### 技巧1：批量添加
可以一次性添加多个颜色：
```kotlin
// 春季色彩
ColorOption("樱花粉", Color.parseColor("#FFB7C5")),
ColorOption("嫩芽绿", Color.parseColor("#90EE90")),
ColorOption("天空蓝", Color.parseColor("#87CEEB")),
ColorOption("迎春黄", Color.parseColor("#FFD700")),
```

### 技巧2：注释分组
用注释将颜色分组，方便查找：
```kotlin
// === 春季色彩 ===
ColorOption("樱花粉", Color.parseColor("#FFB7C5")),
ColorOption("嫩芽绿", Color.parseColor("#90EE90")),

// === 夏季色彩 ===
ColorOption("海洋蓝", Color.parseColor("#006994")),
ColorOption("阳光黄", Color.parseColor("#FFA500")),

// === 秋季色彩 ===
ColorOption("枫叶红", Color.parseColor("#D2691E")),
ColorOption("麦田金", Color.parseColor("#DA A520")),

// === 冬季色彩 ===
ColorOption("冰雪白", Color.parseColor("#FFFAFA")),
ColorOption("深海蓝", Color.parseColor("#000080")),
```

### 技巧3：测试颜色
添加颜色后，立即在应用中测试：
1. 打开应用
2. 进入统计页面
3. 点击"管理分类"
4. 点击"+"添加分类
5. 点击"选择颜色"
6. 查看新添加的颜色

---

## ⚠️ 注意事项

1. **每行末尾必须有逗号**（最后一行除外）
2. **颜色代码必须以 # 开头**
3. **颜色名称不能重复**
4. **使用英文引号和括号**

### ❌ 错误示例
```kotlin
ColorOption("红色" Color.parseColor("FF6B6B"))  // 缺少逗号和#
ColorOption('红色', Color.parseColor('#FF6B6B')) // 使用了单引号
```

### ✅ 正确示例
```kotlin
ColorOption("红色", Color.parseColor("#FF6B6B")),
```

---

## 🎨 在线工具推荐

获取颜色代码的最佳工具：

1. **HTML Color Codes** - https://htmlcolorcodes.com/
   - 可视化选择颜色
   - 直接复制HEX代码

2. **Coolors** - https://coolors.co/
   - 专业的配色工具
   - 生成配色方案

3. **Material Design Colors** - https://material.io/design/color/
   - Google官方配色
   - 符合设计规范

---

现在就试试添加你喜欢的颜色吧！🎉
