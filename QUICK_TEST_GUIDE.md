# 快速测试运行指南

## 🚀 快速开始

### 1️⃣ 同步 Gradle
```bash
./gradlew build
```

### 2️⃣ 运行所有测试
```bash
# 本地单元测试（快速）
./gradlew test

# Android 仪器化测试（需要设备/模拟器）
./gradlew connectedAndroidTest
```

### 3️⃣ 查看测试结果
测试报告位于：
- 本地测试：`app/build/reports/tests/testDebugUnitTest/index.html`
- Android 测试：`app/build/reports/androidTests/connected/index.html`

## 📱 在 Android Studio 中运行

### 运行单个测试类
1. 打开测试文件（如 `RecordTest.kt`）
2. 点击类名旁边的绿色运行按钮 ▶️
3. 选择 "Run 'RecordTest'"

### 运行单个测试方法
1. 找到具体的测试方法
2. 点击方法名旁边的绿色运行按钮 ▶️
3. 选择 "Run 'testMethodName'"

### 运行整个测试目录
1. 在 Project 视图中右键点击 `test` 或 `androidTest` 文件夹
2. 选择 "Run Tests in '...'"

### 查看测试覆盖率
1. 右键点击测试类或目录
2. 选择 "Run '...' with Coverage"
3. 查看 Coverage 面板中的结果

## 🔍 常用测试命令

```bash
# 运行特定测试类
./gradlew test --tests "com.example.accountbook.data.model.RecordTest"

# 运行特定测试方法
./gradlew test --tests "com.example.accountbook.data.model.RecordTest.testRecord_Creation_Expense_Success"

# 清理并重新测试
./gradlew clean test

# 显示详细测试输出
./gradlew test --info

# 只运行失败的测试
./gradlew test --rerun-tasks
```

## ✅ 测试清单

运行测试前检查：
- [ ] Gradle 已同步
- [ ] 项目可以成功编译
- [ ] Android 设备/模拟器已连接（用于仪器化测试）
- [ ] 运行 `adb devices` 确认设备在线

## 🐛 故障排除

### 问题：找不到测试
```
No tests found for given includes
```
**解决**：确保测试类使用了正确的注解和命名规范

### 问题：Android 测试失败
```
Emulator not found or device not connected
```
**解决**：启动 Android 模拟器或连接真实设备

### 问题：依赖解析失败
```
Could not resolve androidx.fragment:fragment-testing
```
**解决**：运行 `./gradlew clean build --refresh-dependencies`

### 问题：测试超时
```
Test timed out after 30000ms
```
**解决**：增加测试超时时间或使用异步测试方法

## 📊 预期测试结果

```
BUILD SUCCESSFUL in XXs
XX actionable tasks: XX executed

Test results:
- Local Unit Tests: 95+ passed
- Android Instrumented Tests: 12+ passed
- Total: 107+ tests passed
```

## 💡 提示

1. **开发时**：优先运行本地单元测试（速度快）
2. **提交前**：运行所有测试确保没有破坏现有功能
3. **重构后**：重点运行相关组件的测试
4. **新增功能**：同时添加对应的测试用例

---

有问题？查看 [TEST_README.md](./TEST_README.md) 获取详细说明
