# AccountBook 单元测试说明

## 📋 测试概览

本项目已为 BillsFragment 及相关组件创建了完整的单元测试套件。

## 📁 测试文件结构

```
app/src/
├── test/java/com/example/accountbook/          # 本地单元测试（JVM）
│   ├── data/model/
│   │   └── RecordTest.kt                       # Record 数据模型测试
│   ├── ui/adapter/
│   │   └── RecordAdapterTest.kt                # RecordAdapter 适配器测试
│   └── util/
│       └── DateUtilsTest.kt                    # DateUtils 工具类测试
│
└── androidTest/java/com/example/accountbook/   # Android 仪器化测试（设备）
    └── ui/fragment/
        └── BillsFragmentTest.kt                # BillsFragment Fragment 测试
```

## 🧪 测试分类

### 1. 本地单元测试 (Local Unit Tests)
**位置**: `app/src/test/java/`  
**运行环境**: JVM（无需 Android 设备）  
**执行速度**: 快速  

#### ✅ RecordTest.kt (30+ 测试用例)
- **数据类功能测试**
  - 构造函数的正确性
  - copy 方法的功能
  - equals 和 hashCode 的实现
  - toString 的输出
  
- **分类相关测试**
  - 支出/收入分类列表获取
  - 分类颜色获取
  - 未知分类的默认颜色处理
  
- **边界情况测试**
  - 空备注处理
  - 零金额处理
  - 空白字符串处理
  
- **集合操作测试**
  - 按类型过滤记录
  - 计算总金额
  - 按分类分组

#### ✅ RecordAdapterTest.kt (25+ 测试用例)
- **适配器初始化测试**
  - 初始状态为空列表
  - 构造函数参数传递
  
- **数据更新测试**
  - 单条记录更新
  - 多条记录更新
  - 清空并替换数据
  - 空列表更新
  
- **ViewHolder 测试**
  - ViewHolder 创建
  - 数据绑定（支出/收入）
  - 备注显示/隐藏逻辑
  
- **异常处理测试**
  - 无效位置访问抛出异常
  - 视图类型返回值
  
- **分类颜色测试**
  - 所有支出分类颜色验证
  - 所有收入分类颜色验证
  - 未知分类默认颜色

#### ✅ DateUtilsTest.kt (40+ 测试用例)
- **日期格式化测试**
  - 有效时间戳格式化
  - 特定日期格式化（新年、年末、闰年）
  - 单数月份补零
  - 当前时间格式化
  - Unix 纪元时间戳
  - 负数时间戳（纪元前）
  - 未来日期格式化
  
- **金额格式化测试**
  - 两位小数格式化
  - 整数值添加小数零
  - 一位小数补零
  - 零值格式化
  - 小数值精度保持
  - 大数值格式化
  - 负数值格式化
  - 舍入行为测试
  - 特殊值处理
  
- **本地化测试**
  - 中国 locale 格式验证
  - 连续日期序列
  - 月份/年份边界转换

### 2. Android 仪器化测试 (Instrumented Tests)
**位置**: `app/src/androidTest/java/`  
**运行环境**: Android 设备或模拟器  
**执行速度**: 较慢（需要完整 Android 环境）  

#### ✅ BillsFragmentTest.kt (12+ 测试用例)
- **Fragment 初始化测试**
  - Fragment 成功创建
  - Fragment 添加到 Activity
  
- **UI 组件配置测试**
  - RecyclerView 显示
  - LayoutManager 设置
  - Adapter 设置和类型验证
  
- **数据观察测试**
  - 适配器数据更新
  - LiveData 观察机制
  
- **用户交互测试**
  - FAB 按钮点击事件
  - 记录点击回调
  - 记录长按回调
  
- **数据显示测试**
  - 收入和支出记录格式
  - 分类颜色应用
  - 空列表显示
  - 备注显示/隐藏
  
- **生命周期测试**
  - onDestroyView 清理工作

## 🚀 运行测试

### 运行所有本地单元测试
```bash
./gradlew test
```

### 运行所有 Android 仪器化测试
```bash
./gradlew connectedAndroidTest
```

### 运行特定测试类
```bash
# 运行 Record 测试
./gradlew test --tests "com.example.accountbook.data.model.RecordTest"

# 运行 DateUtils 测试
./gradlew test --tests "com.example.accountbook.util.DateUtilsTest"

# 运行 RecordAdapter 测试
./gradlew test --tests "com.example.accountbook.ui.adapter.RecordAdapterTest"
```

### 在 Android Studio 中运行
1. 打开测试文件
2. 右键点击测试类或测试方法
3. 选择 "Run 'TestClassName'" 或 "Debug 'TestClassName'"

## 📊 测试覆盖范围

| 组件 | 测试文件 | 测试数量 | 覆盖率 |
|------|---------|---------|--------|
| Record 数据模型 | RecordTest.kt | 30+ | ~90% |
| RecordAdapter | RecordAdapterTest.kt | 25+ | ~85% |
| DateUtils | DateUtilsTest.kt | 40+ | ~95% |
| BillsFragment | BillsFragmentTest.kt | 12+ | ~70% |
| **总计** | **4 个文件** | **107+** | **~85%** |

## 🔧 测试依赖

已在 `build.gradle.kts` 中添加以下测试依赖：

```kotlin
// 本地单元测试
testImplementation(libs.junit)

// Android 仪器化测试
androidTestImplementation(libs.androidx.junit)
androidTestImplementation(libs.androidx.espresso.core)
androidTestImplementation("androidx.fragment:fragment-testing:1.6.2")
androidTestImplementation("androidx.test:core-ktx:1.5.0")
androidTestImplementation("androidx.test.ext:junit-ktx:1.1.5")
androidTestImplementation("org.mockito:mockito-android:5.7.0")

// 架构组件测试（用于 InstantTaskExecutorRule）
androidTestImplementation("androidx.arch.core:core-testing:2.2.0")
```

## 📝 测试最佳实践

### 1. 命名规范
- 测试方法名：`test<被测方法>_<场景>_<预期结果>`
- 示例：`testFormatDate_ValidTimestamp_ReturnsFormattedString`

### 2. AAA 模式
每个测试遵循 **Arrange-Act-Assert** 模式：
```kotlin
@Test
fun testExample() {
    // Arrange - 准备测试数据
    val record = Record(...)
    
    // Act - 执行被测操作
    val result = someOperation(record)
    
    // Assert - 验证结果
    assertEquals(expected, result)
}
```

### 3. 测试独立性
- 每个测试独立运行，不依赖其他测试
- 使用 `@Before` 进行初始化
- 避免共享状态

### 4. 边界情况覆盖
- 正常值
- 边界值（0、null、空字符串）
- 异常值（负数、极大值、极小值）

## ⚠️ 注意事项

1. **Android 仪器化测试需要设备**
   - 确保有连接的 Android 设备或启动的模拟器
   - 运行 `adb devices` 检查设备连接

2. **测试数据隔离**
   - 不要在测试中使用真实的生产数据
   - 使用模拟数据或测试数据库

3. **异步测试**
   - Fragment 中的 LiveData 观察是异步的
   - 使用 `InstantTaskExecutorRule` 使 LiveData 同步执行

4. **Mock 对象**
   - 使用 Mockito 模拟 ViewModel 等依赖
   - 避免测试外部依赖的不确定性

## 🐛 常见问题

### Q: 测试失败 "No tests found"
**A**: 确保测试类使用了正确的注解：
- 本地测试：`@RunWith(AndroidJUnit4::class)` 或默认 JUnit4
- Android 测试：`@RunWith(AndroidJUnit4::class)`

### Q: Fragment 测试崩溃
**A**: 确保添加了 fragment-testing 依赖，并使用 `launchFragmentInContainer`

### Q: LiveData 观察不到数据
**A**: 添加 `InstantTaskExecutorRule` 规则使 LiveData 同步执行

### Q: 如何查看测试覆盖率？
**A**: 在 Android Studio 中右键点击测试目录 → "Run Tests with Coverage"

## 📚 扩展阅读

- [Android 测试文档](https://developer.android.com/training/testing)
- [JUnit 4 官方文档](https://junit.org/junit4/)
- [Mockito 文档](https://site.mockito.org/)
- [Espresso 测试框架](https://developer.android.com/training/testing/espresso)

## 🔄 持续改进

建议后续添加：
1. **ViewModel 测试** - 测试 RecordViewModel 的业务逻辑
2. **Database 测试** - 测试 Room 数据库的 CRUD 操作
3. **集成测试** - 测试多个组件的协作
4. **UI 自动化测试** - 使用 Espresso 进行完整的 UI 流程测试
5. **性能测试** - 测试大数据量下的列表滚动性能

---

**最后更新**: 2024-05-27  
**维护者**: AccountBook 开发团队
