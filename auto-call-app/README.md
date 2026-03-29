# 🤖 AutoCall - 自动外呼助手

一键导入 Excel 号码清单，自动依次拨打，记录通话结果。

## 📱 功能特性

| 功能 | 说明 |
|------|------|
| 📊 Excel 导入 | 支持 .xlsx 格式，第一行仅为手机号 |
| ⏱️ 间隔拨打 | 可设置 30秒-10分钟 拨打间隔 |
| 📱 自动拨打 | 自动点击拨打按钮，无需手动确认 |
| 💾 通话记录 | 记录每通电话的结果（已接通/未接通/空号等） |
| 📶 双卡选择 | 支持选择 SIM 卡 1 或卡 2 |

## 🚀 快速开始

### 方式一：GitHub Codespaces（推荐，无需本地配置）

1. **创建 GitHub 仓库**
   - 访问 https://github.com/new
   - 仓库名称：`auto-call-app`
   - 选择 "Public" 或 "Private"
   - 点击 "Create repository"

2. **上传代码**
   ```bash
   # 在本地解压下载的项目压缩包
   cd auto-call-app/android
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/你的用户名/auto-call-app.git
   git push -u origin main
   ```

3. **启动 Codespaces**
   - 在 GitHub 仓库页面点击 **"Code"** 按钮
   - 选择 **"Codespaces"** tab
   - 点击 **"Create codespace on main"**
   - 等待环境创建完成（约 2-3 分钟）

4. **编译 APK**
   在 Codespace 终端中运行：
   ```bash
   ./gradlew assembleDebug
   ```

5. **下载 APK**
   - 编译完成后，APK 位于：`app/build/outputs/apk/debug/app-debug.apk`
   - 点击文件右侧 Download 按钮下载

### 方式二：本地开发（需要 Java + Android Studio）

1. 安装 [JDK 17](https://adoptium.net/)
2. 安装 [Android Studio](https://developer.android.com/studio)
3. 打开项目目录 `auto-call-app/android`
4. 点击 Run 按钮编译运行

## 📁 项目结构

```
auto-call-app/
├── SPEC.md                    # 需求规格说明书
└── android/
    ├── app/
    │   └── src/main/
    │       ├── java/com/autocall/app/
    │       │   ├── MainActivity.kt
    │       │   ├── data/               # 数据层
    │       │   ├── domain/             # 领域模型
    │       │   ├── ui/                 # 界面
    │       │   └── util/               # 工具类
    │       └── res/                    # 资源文件
    ├── build.gradle
    └── gradlew.bat
```

## ⚠️ 注意事项

1. **权限**：应用需要电话、存储权限才能正常运行
2. **双卡**：双卡手机默认使用卡 1，可在设置中切换
3. **Android 版本**：最低支持 Android 7.0 (API 24)

## 📄 许可证

MIT License