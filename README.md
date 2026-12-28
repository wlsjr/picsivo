# 图小巧 PicSivo

> 图片小一点，处理巧一点。
> Smaller images, smarter processing.

基于 [slimdeer](https://github.com/heydeer/slimdeer) 引擎的离线图片压缩 Android 应用。压缩率超越 TinyPNG 8-22%，完全本地处理，零上传，隐私安全。

![Platform](https://img.shields.io/badge/platform-Android_7.0+-green)
![License](https://img.shields.io/badge/license-MIT-blue)
![Release](https://img.shields.io/github/v/release/wlsjr/picsivo)

---

## ✨ 核心特性

- **极致压缩** — 基于 SSIMULACRA2 感知质量指标，自动为每张图寻找最优参数
- **完全离线** — 所有图片处理在设备本地完成，不上传任何数据
- **零门槛** — 无需手动调节质量滑块，一键自动最优压缩
- **双图对比** — 压缩前后滑块对比，支持双指缩放查看细节
- **批量处理** — 支持多张图片同时压缩
- **格式支持** — PNG / JPEG 压缩，WebP / AVIF 格式输出

---

## 📱 界面预览

### 主页
- 拖拽或点击选择图片
- 自动最优压缩，一键开始
- 隐私安全提示

### 压缩结果
- 总体积缩减百分比
- 画质评分（SSIMULACRA2）
- 逐条结果，点击查看详情

### 图片对比
- 左右滑块对比原图与压缩图
- 双指缩放 · 双击切换 1x/2x
- 完整元数据（大小、格式、路径、处理时间）

### 历史记录
- 按日期分组
- 支持多选批量删除
- 长按进入多选模式

### 设置
- 通知开关
- 文件命名规则（追加后缀 / 时间戳）
- 输出目录统计（文件数 + 总大小）

---

## 🏗️ 技术架构

```
┌──────────────────────────────────────────┐
│         Android App (Kotlin)              │
│  Jetpack Compose + Material 3 Light Theme   │
├──────────────────────────────────────────┤
│              JNI Bridge                   │
│         picsivo-bridge (Rust)             │
├──────────────────────────────────────────┤
│          slimdeer Engine (Rust)           │
│  PNG: palette search + oxipng            │
│  JPEG: mozjpeg quality search            │
│  WebP: libwebp lossy/lossless            │
│  AVIF: libaom speed-8 search             │
└──────────────────────────────────────────┘
```

### 技术栈

| 层级 | 技术 |
|------|------|
| UI | Kotlin + Jetpack Compose + Material 3 |
| 架构 | MVVM + ViewModel + StateFlow |
| 依赖注入 | Hilt |
| 图片加载 | Coil 2.x |
| 本地存储 | Room（历史记录）+ DataStore（设置） |
| 压缩引擎 | slimdeer v0.3.1（Rust） |
| JNI 桥接 | picsivo-bridge（Rust cdylib） |
| 构建 | Gradle 8.5 + cargo-ndk |

---

## 📦 项目结构

```
picsivo/
├── android-app/                 # Android 应用工程
│   ├── app/src/main/java/com/wlsjr/picsivo/app/
│   │   ├── compress/            # 压缩引擎封装
│   │   │   ├── CompressionManager.kt
│   │   │   ├── CompressionStateHolder.kt
│   │   │   ├── FileStorage.kt
│   │   │   ├── Models.kt
│   │   │   └── PicsivoEngine.kt   # JNI 接口
│   │   ├── data/                # 数据层
│   │   │   └── local/           # Room 数据库
│   │   ├── notification/        # 通知管理
│   │   ├── service/             # 前台服务
│   │   ├── ui/                  # Compose UI
│   │   │   ├── components/      # 通用组件
│   │   │   ├── detail/          # 图片对比详情
│   │   │   ├── history/         # 历史记录
│   │   │   ├── home/            # 主页
│   │   │   ├── licenses/        # 开源许可
│   │   │   ├── navigation/      # 导航
│   │   │   ├── progress/        # 压缩进度
│   │   │   ├── results/         # 压缩结果
│   │   │   ├── settings/        # 设置
│   │   │   └── theme/           # 主题/颜色/字体
│   │   ├── viewmodel/           # ViewModel 层
│   │   ├── MainActivity.kt
│   │   └── PicsivoApplication.kt
│   └── build.gradle.kts
├── picsivo-bridge/              # Rust JNI 桥接
│   ├── Cargo.toml
│   └── src/lib.rs
├── slimdeer/                    # slimdeer 引擎（git submodule）
├── docs/                        # 文档
│   ├── PLAN.md                  # 产品方案（架构+设计）
│   └── prototype.html           # 交互原型（浏览器打开）
└── README.md
```

---

## 🚀 构建指南

### 环境要求

| 工具 | 版本 |
|------|------|
| Rust | stable（最新） |
| Android NDK | r26+ |
| Android SDK | API 34（compileSdk），minSdk 24 |
| JDK | 17+ |
| cargo-ndk | 最新 |

### 克隆与初始化

```bash
# 克隆仓库（包含子模块）
git clone --recurse-submodules https://github.com/wlsjr/picsivo.git
cd picsivo

# 如果已经克隆但未初始化子模块
git submodule update --init --recursive
```

### 安装依赖

```bash
# 安装 Rust Android targets
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

# 安装 cargo-ndk
cargo install cargo-ndk
```

### 编译 Rust 桥接层

```bash
cd picsivo-bridge
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 build --release
```

编译产物：`target/{arch}/release/libpicsivo_bridge.so`

将 .so 文件拷贝到 Android 工程的 `jniLibs/` 目录。

### 构建 APK

```bash
cd android-app

# Debug 版
./gradlew assembleDebug        # macOS/Linux
gradlew.bat assembleDebug      # Windows

# Release 版（需配置签名）
./gradlew assembleRelease
```

APK 输出路径：`android-app/app/build/outputs/apk/debug/app-debug.apk`

---

## 📋 功能清单

| 功能 | 状态 |
|------|:----:|
| PNG 自动压缩 | ✅ |
| JPEG 自动压缩 | ✅ |
| PNG/JPEG → WebP 转换 | ✅ |
| PNG/JPEG → AVIF 转换 | ✅ |
| 双图对比（滑块/并排/闪现） | ✅ |
| 双指缩放 + 双击切换 | ✅ |
| 批量压缩 | ✅ |
| 压缩历史记录 | ✅ |
| 历史多选/批量删除/清空 | ✅ |
| 另存为到公共相册 | ✅ |
| 分享功能 | ✅ |
| 设置（通知/命名/统计） | ✅ |
| 底部导航（主页/历史/设置） | ✅ |
| 压缩完成通知 | ✅ |
| 前台服务防杀 | ✅ |
| 屏幕适配（刘海/挖孔/曲面） | ✅ |

---

## 📄 开源许可

本项目使用以下开源组件：

| 组件 | 许可证 |
|------|--------|
| [slimdeer](https://github.com/heydeer/slimdeer) | MIT |
| [mozjpeg](https://github.com/mozilla/mozjpeg) | IJG + BSD-3 |
| [libaom](https://aomedia.googlesource.com/aom/) | BSD-2 |
| [libwebp](https://github.com/webmproject/libwebp) | BSD-3 |
| [fast-ssim2](https://github.com/cloudinary/ssimulacra2) | MIT |

完整许可证信息见应用内「设置 → 关于 → 开源许可」。

---

## 📬 反馈与建议

如有问题或建议，欢迎通过 [GitHub Issues](https://github.com/wlsjr/picsivo/issues) 提交。

---

## 📝 版本历史

### v1.0.0 (2026-12-14)
- 初始版本
- 基于 slimdeer v0.3.1 引擎
- PNG/JPEG 自动压缩
- WebP/AVIF 格式转换
- 双图对比详情页
- 历史记录管理
- 设置页（通知/命名/统计）
- Material 3 浅色主题

---

🤖 Generated with [Claude Code](https://claude.com/claude-code)
