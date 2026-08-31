# MotionLab

MotionLab 是一个用于采集和查看 Android 设备加速度数据的实验项目。应用读取设备的三轴加速度传感器，在采集过程中实时显示 `X/Y/Z` 数值，并使用 Room 将每次采集保存为一个本地会话。

## 功能

- 开始和停止一次加速度数据采集
- 实时显示三个坐标轴的传感器读数
- 记录采样数量、开始时间、结束时间和持续时长
- 在历史记录页面查看本机保存的采集会话
- 使用 Room SQLite 数据库持久化会话和采样点

## 项目结构

```text
MotionLab/
├── app/
│   └── src/
│       ├── main/java/com/example/motionlab/  # Activity、传感器和 Room 数据层
│       ├── main/res/layout/                  # 主页面和历史记录页面
│       └── test/                             # JVM 单元测试
├── gradle/libs.versions.toml                 # 依赖和插件版本
├── gradlew / gradlew.bat                     # Gradle Wrapper
└── settings.gradle.kts
```

## 环境要求

- Android Studio（建议使用当前稳定版）
- Android SDK Platform 37
- JDK 17 或更高版本
- Android 设备或带有加速度传感器的模拟器，最低 Android API 26

项目已经包含 Gradle Wrapper，不需要单独安装 Gradle。首次构建时，Gradle 可能需要下载依赖和 Android SDK 组件。

## 导入和运行

1. 在 Android Studio 中打开项目根目录 `MotionLab`。
2. 等待 Gradle Sync 完成。
3. 连接 Android 设备或启动模拟器。
4. 运行 `app` 配置。

也可以在项目根目录使用命令行构建：

```powershell
.\\gradlew.bat test
.\\gradlew.bat assembleDebug
```

macOS/Linux 使用：

```bash
./gradlew test
./gradlew assembleDebug
```

Debug APK 生成在 `app/build/outputs/apk/debug/app-debug.apk`。`build/` 目录属于构建产物，已被 Git 忽略。

## 使用说明

打开应用后点击“开始采集”，应用会创建新的采集会话并显示实时加速度数据。点击“停止采集”后，采样点和会话摘要会异步写入本地数据库。点击“历史记录”可以查看已保存的会话。

应用只使用设备本地存储，不会自动上传传感器数据。离开采集页面或应用进入后台时，传感器监听会停止；如需完整记录，请在前台完成一次采集并点击“停止采集”。

## 数据模型

- `motion_sessions`：会话 ID、开始/结束时间、采样数量
- `motion_samples`：所属会话、三轴加速度和采样时间戳

数据库文件名为 `motion_lab.db`，由 Room 在应用私有目录中管理。

## 测试

当前项目包含一个 JVM 单元测试和一个 Android instrumentation 测试。运行 `test` 可执行 JVM 测试；instrumentation 测试需要连接设备或启动模拟器：

```powershell
.\\gradlew.bat connectedAndroidTest
```

## 当前状态和后续工作

这是一个实验室项目，核心采集、持久化和历史记录流程已经搭好。后续可以继续完善：

- 增加采样曲线和 CSV/JSON 导出
- 将界面文案统一抽取到 `strings.xml` 并补充多语言资源
- 为数据库和采集生命周期补充更完整的自动化测试
- 在应用后台采集时使用前台服务

## 说明

本仓库用于学习和实验，不提供医疗或运动安全结论。传感器数据会受设备型号、方向和采样频率影响，使用时应结合具体实验条件解释结果。
