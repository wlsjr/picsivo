# 图小巧（PicSivo）Android 应用 — 可执行方案 v3.0

> **文档状态**: ✅ 可执行（经技术评估 + 交互原型 v2 完成）
> **日期**: 2026-12-11
> **版本**: v3.0（v2: 2026-12-11 整合技术+设计; v3: 根据参考图调整交互布局）
> **参考项目**: slimdeer v0.3.1（https://github.com/heydeer/slimdeer）
> **技术选型**: JNI 原生桥接（D1=A）

---

## 一、品牌信息

| 字段 | 中文 | 英文 |
|------|------|------|
| 品牌名称 | 图小巧 | PicSivo |
| 上架名称 | 图小巧 - 图片压缩与格式转换 | PicSivo - Image Compressor & Converter |
| 应用名称 | 图小巧 | PicSivo |
| 包名 | `com.wlsjr.picsivo.app` | `com.wlsjr.picsivo.app` |
| 宣传语 | 图片小一点，处理巧一点。 | Smaller images, smarter processing. |

---

## 二、产品定位与核心卖点

| 维度 | 内容 |
|------|------|
| **一句话定位** | 基于 slimdeer 引擎的离线图片压缩 Android 应用 |
| **核心卖点 1** | 压缩率超越 TinyPNG 8-22%（SSIMULACRA2 感知质量同分下） |
| **核心卖点 2** | 完全离线、零上传，隐私安全 |
| **核心卖点 3** | 自动选择最佳参数，用户无需手动调质量滑块 |
| **目标用户** | 需要批量压缩图片的开发者、设计师、网站运营、自媒体人 |
| **竞品差异** | vs TinyPNG：本地处理、免费无限制、压缩率更高；vs 其他 App：引擎更先进 |

---

## 三、技术架构

### 3.1 整体架构图

```
┌──────────────────────────────────────────────────────────┐
│            Android App (Kotlin / Jetpack Compose)          │
│  ┌────────────────────────────────────────────────────┐  │
│  │                UI 层 (Material 3)                   │  │
│  │  HomeScreen │ ProgressScreen │ ResultsScreen │      │  │
│  │  ImageDetailScreen │ HistoryScreen │ SettingsScreen │  │
│  └────────────────────────┬───────────────────────────┘  │
│                           │ ViewModel + StateFlow          │
│  ┌────────────────────────┴───────────────────────────┐  │
│  │              业务逻辑层 (Kotlin)                      │  │
│  │  CompressionManager │ FileStorage │ HistoryDB       │  │
│  └────────────────────────┬───────────────────────────┘  │
│                           │ JNI                            │
│  ┌────────────────────────┴───────────────────────────┐  │
│  │          picsivo-bridge (Rust crate, cdylib)         │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  JNI 导出函数                                  │  │  │
│  │  │  compress_png / compress_jpeg                 │  │  │
│  │  │  compress_to_webp / compress_to_avif          │  │  │
│  │  │  batch_compress / get_version                 │  │  │
│  │  └──────────────────┬───────────────────────────┘  │  │
│  └─────────────────────┼──────────────────────────────┘  │
│                        │ Cargo dependency (path)           │
│  ┌─────────────────────┴──────────────────────────────┐  │
│  │    slimdeer/ (git submodule, 零改动, v0.3.1)        │  │
│  │    slimdeer::compress() / compress_jpeg()           │  │
│  │    slimdeer::compress_webp() / compress_avif()      │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  vendor/ (mozjpeg 4.1.5, libaom 3.15.2,      │  │  │
│  │  │  libwebp 1.6.0, fast-ssim2, clib)            │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
```

### 3.2 目录结构

```
image_zip_app/dev/
├── slimdeer/                  # git submodule（零改动）
│   ├── src/                   # slimdeer 核心库 + CLI
│   ├── vendor/                # C 依赖（mozjpeg, libaom, libwebp）
│   ├── web/                   # WASM 构建（参考用）
│   └── Cargo.toml
├── picsivo-bridge/            # JNI 桥接 Rust crate（新建）
│   ├── Cargo.toml             # 依赖 slimdeer (path = "../slimdeer")
│   └── src/
│       └── lib.rs             # JNI 导出函数
├── android-app/               # Android 应用工程（新建）
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── app/
│   │   ├── build.gradle.kts
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/com/wlsjr/picsivo/app/
│   │       │   ├── MainActivity.kt
│   │       │   ├── PicsivoApplication.kt
│   │       │   ├── ui/
│   │       │   │   ├── theme/         # 颜色、字体、主题
│   │       │   │   ├── home/          # 主页
│   │       │   │   ├── progress/      # 压缩进度
│   │       │   │   ├── results/       # 结果页
│   │       │   │   ├── detail/        # 图片对比详情
│   │       │   │   ├── history/       # 历史记录
│   │       │   │   ├── settings/      # 设置页
│   │       │   │   └── components/    # 通用组件
│   │       │   ├── compress/          # JNI 封装 + CompressionManager
│   │       │   ├── data/              # Room DB + DataStore
│   │       │   └── viewmodel/         # ViewModel 层
│   │       ├── jniLibs/               # cargo-ndk 输出的 .so
│   │       └── res/                   # 图标、字符串、主题 XML
│   └── gradle/
├── scripts/
│   ├── build-android.sh       # 一键编译 Rust → .so → APK
│   └── setup-env.sh           # 环境初始化
└── docs/
    └── PLAN.md                # 本文件
```

### 3.3 技术评估结论（已完成验证）

#### ✅ 交叉编译可行性：**高，低风险**

| 评估项 | 结论 | 风险 |
|--------|------|:----:|
| C 依赖构建 | 全部使用 `cc::Build`，无 cmake/make 依赖 | 低 |
| NDK 兼容性 | cargo-ndk 自动设置 CC/CXX，cc crate 正确识别 | 无 |
| 平台特定代码 | 核心库完全平台无关，仅 CLI 有 OS 差异 | 无 |
| rayon 线程 | 通过 pthreads 在 Android 上正常工作 | 无 |
| libaom ARM64 NEON | NDK r25+ 完整支持，有 generic fallback | 低 |
| Windows 编译 | cargo-ndk 跨平台，但建议用 WSL2 更稳定 | 中 |

#### 推荐 Android 构建 Feature Flags

```toml
# picsivo-bridge/Cargo.toml
[dependencies]
slimdeer = { path = "../slimdeer", default-features = false, features = [
    "parallel",   # rayon 多线程（Android 上通过 pthreads）
    "oxipng",     # PNG 最终优化
    "webp",       # WebP 输出（libwebp）
    "jpeg",       # JPEG 输出（mozjpeg）
    "avif"        # AVIF 输出（libaom）—— 若首版想减体积可暂不启用
] }
```

#### 目标架构

| 架构 | Rust Target | 设备覆盖率 | 优先级 |
|------|-------------|:----------:|:------:|
| arm64-v8a | `aarch64-linux-android` | ~85% | 必须 |
| armeabi-v7a | `armv7-linux-androideabi` | ~14% | 必须 |
| x86_64 | `x86_64-linux-android` | 模拟器 | 开发阶段 |

---

## 四、交互原型设计（基于参考图风格）

### 4.1 设计系统

#### 色彩体系 — 深色优先（Dark First）

> 设计灵感来源于参考图：纯黑背景 + 深灰卡片 + 绿色强调色，极简科技风。

| 用途 | Token 名称 | 色值 | 说明 |
|------|-----------|------|------|
| 背景 | `Background` | `#000000` | 纯黑底色 |
| 卡片 | `CardSurface` | `#1A1A1A` | 主卡片背景 |
| 卡片描边 | `CardBorder` | `#2A2A2A` | 卡片边框（极细分割感） |
| 主文字 | `OnBackground` | `#FFFFFF` | 主标题、按钮文字 |
| 次文字 | `OnSurfaceVariant` | `#8A8A8A` | 辅助说明、禁用态文字 |
| 强调色 | `AccentGreen` | `#2DD4BF` (Teal 400) | 按钮边框、选中态、Tab 高亮 |
| 强调色深 | `AccentGreenDark` | `#0D9488` (Teal 600) | 按钮填充态 |
| 成功 | `Success` | `#10B981` (Emerald 500) | 压缩率、节省空间 |
| 错误 | `Error` | `#EF4444` (Red 500) | 失败状态 |
| 按钮禁用 | `Disabled` | `#333333` | 禁用按钮背景 |
| 按钮禁用文字 | `DisabledText` | `#555555` | 禁用按钮文字 |

> Light Mode 作为备选支持（非首屏），Dark Mode 为首发默认。Android 12+ 可选 Dynamic Color。

#### 字体策略

- 中文：系统默认字体 (`FontFamily.Default`)
- 英文/数字：`FontFamily.Monospace` — 文件大小、压缩率等数字用等宽字体增强科技感
- 图标：Material Symbols Rounded, 24dp
- 最小点击区域：48×48dp
- 所有文本满足 WCAG AA 对比度

#### App Icon 概念

- **背景**：品牌渐变 `#0D9488 → #14B8A6`（45° 对角线）
- **前景**：极简图片框轮廓（白色圆角矩形描边），右下角向内折角（暗示"压缩/缩小"）
- **启动页**：Android 12+ Splash Screen API，纯黑背景 + 中心 Icon + 下方标语 "图片小一点，处理巧一点。"

### 4.2 导航结构

```
单页应用 + 侧滑抽屉导航（DrawerNavigation）
├── [主页] HomeScreen (默认)     → 压缩 + 格式转换
├── [历史] HistoryScreen         → 按日期分组的压缩记录
└── [设置] SettingsScreen        → 输出格式、压缩参数、关于

导航入口:
- 设置: TopAppBar 右侧齿轮图标（直接进入设置）
- 历史: 左上角导航抽屉（Hamburger 图标或滑动打开）
```

> **为什么不用 Bottom Nav**：参考图采用了更简洁的单页设计，主操作区占据大部分屏幕。历史记录和设置作为低频功能，通过抽屉和齿轮入口访问，保持主界面极简。

### 4.3 核心页面设计

#### 页面 1：主页 HomeScreen（压缩模式）

```
┌──────────────────────────────────┐
│                                  │
│  [🖼️]  图小巧             [⚙️]  │  ← 简洁 Header（无 TopAppBar 边框）
│        PicSivo                   │
│                                  │
│           图小巧                  │  ← 居中大标题 (headlineLarge, 白色)
│    图片小一点，处理巧一点。       │  ← 标语 (bodyMedium, 灰色)
│                                  │
│  ┌──────────────────────────┐    │
│  │           ⬆️             │    │  ← 拖拽卡片 (CardSurface, 大圆角 20dp)
│  │                          │    │    CardBorder 1dp 描边
│  │  拖拽图片或文件夹到此处    │    │
│  │  支持 PNG、JPEG 格式，可多选│    │
│  │                          │    │
│  │   [🖼️ 选择图片] [📁 选择文件夹]│  ← 两个绿色边框按钮并排
│  │                          │    │    无填充，仅绿色描边+绿色文字
│  └──────────────────────────┘    │
│                                  │
│  ┌──────────────────────────┐    │  ← 操作卡片 (CardSurface, 圆角 20dp)
│  │  ↓ 压缩    ↔ 格式转换     │    │  ← 双 Tab 切换行
│  ├──────────────────────────┤    │    分割线分隔，选中 Tab 绿色高亮
│  │                          │    │
│  │ [自动最优]  PNG→PNG,      │    │  ← 模式 Chip + 格式说明
│  │             JPEG→JPEG     │    │
│  │                          │    │
│  │ 高级设置 ⌄                │    │  ← 可展开（默认收起）
│  │                          │    │
│  │ ┌──────────────────────┐ │    │
│  │ │     开始压缩         │ │    │  ← CTA 按钮 (禁用态: Disabled 色)
│  │ └──────────────────────┘ │    │    选中图片后变为绿色可用态
│  └──────────────────────────┘    │
│                                  │
└──────────────────────────────────┘
```

**布局要点**：
- **无传统 TopAppBar**：仅 Header 行（图标+名称+副标题 | 齿轮图标），无分割线
- **双卡片布局**：拖拽卡片 + 操作卡片，均为圆角大卡片，与参考图一致
- **按钮风格**：描边式绿色按钮（非填充），底部 CTA 按钮为填充式
- **Tab 切换**：操作卡片内双 Tab（压缩/格式转换），选中项绿色文字高亮

#### 页面 1b：主页 HomeScreen（格式转换模式）

```
┌──────────────────────────────────┐
│  [🖼️]  图小巧             [⚙️]  │
│        PicSivo                   │
│                                  │
│           图小巧                  │
│    图片小一点，处理巧一点。       │
│                                  │
│  ┌──────────────────────────┐    │  ← 拖拽卡片（同上）
│  │  [🖼️ 选择图片] [📁 选择文件夹]│
│  └──────────────────────────┘    │
│                                  │
│  ┌──────────────────────────┐    │  ← 操作卡片
│  │  ↓ 压缩    ↔ 格式转换     │    │  ← "格式转换" Tab 选中（绿色）
│  ├──────────────────────────┤    │
│  │                          │    │
│  │ 请先选择目标格式           │    │  ← 提示文字 (灰色)
│  │                          │    │
│  │ ┌─────┐┌─────┐┌─────┐┌─────┐│
│  │ │ PNG ││ WebP││ JPEG││ AVIF││  ← 4列等大格式选择卡片
│  │ │ .png││.webp││ .jpg││.avif││  ← 选中态: 绿色边框高亮
│  │ └─────┘└─────┘└─────┘└─────┘│
│  │                          │    │
│  │ ┌──────────────────────┐ │    │
│  │ │       转换           │ │    │  ← CTA 按钮 (禁用态)
│  │ └──────────────────────┘ │    │
│  └──────────────────────────┘    │
└──────────────────────────────────┘
```

**格式选择卡片**：
- 4 列等大矩形卡片，每张显示格式名 + 扩展名
- 选中态：绿色描边高亮 + 微亮背景
- 未选中：CardBorder 描边
- 支持多选（批量转换时）

#### 页面 2：压缩进度 CompressionProgressScreen

```
┌──────────────────────────────────┐
│  [←]                      [取消] │  ← 简洁顶部（无标题栏边框）
├──────────────────────────────────┤
│                                  │
│  ┌──────────────────────────┐    │
│  │  [图片预览 + 进度遮罩]    │    │
│  │       42%                │    │  ← 中心百分比 (绿色, 大号)
│  └──────────────────────────┘    │
│                                  │
│  ████████████░░░░░░░ 35%         │  ← 绿色进度条
│  第 3 张，共 12 张                │
│                                  │
│  ┌─ 已节省 ── 预计剩余 ──────┐   │
│  │ 2.4 MB       15 秒        │   │  ← 统计卡片 (CardSurface)
│  │ 压缩率 -68%  质量 92/100  │   │
│  └──────────────────────────┘    │
│                                  │
│  ✅ IMG_001.png 1.2→0.38MB -68% │  ← 已完成列表
│  ✅ IMG_002.jpg 3.4→1.1MB  -67% │
│  ⏳ IMG_003.webp 正在压缩...     │
│  ⏸ IMG_004.avif  等待中         │
└──────────────────────────────────┘
```

**动画**：进度条平滑前进（绿色），百分比数字淡入淡出，列表项完成时 ✅ 弹入

#### 页面 3：结果页 ResultsScreen

```
┌──────────────────────────────────┐
│  [←]                      [↗️]  │
├──────────────────────────────────┤
│                                  │
│  ┌──────────────────────────┐    │
│  │       -68%               │    │  ← 大号绿色压缩率数字 (Monospace)
│  │    平均压缩率             │    │
│  │                          │    │
│  │  原始 24.5MB              │    │  ← 灰色
│  │  → 压缩后 7.8MB           │    │  ← 白色 (箭头为绿色)
│  │  共节省 16.7 MB ✅        │    │
│  │                          │    │
│  │  ████████░░ 92/100 极佳  │    │  ← 绿色质量评分条
│  └──────────────────────────┘    │
│                                  │
│  ┌─ [缩略图] IMG_001.png ────┐  │
│  │  1.2MB → 0.38MB  -68%    │  │  ← 结果列表 (CardSurface 卡片)
│  │  质量: 94  [对比] [保存]   │  │
│  └──────────────────────────┘  │
│  ┌─ [缩略图] IMG_002.jpg ────┐  │
│  │  3.4MB → 1.1MB   -67%    │  │
│  │  质量: 88  [对比] [保存]   │  │
│  └──────────────────────────┘  │
│                                  │
│  ┌──────────────────────────┐    │
│  │   💾 保存全部    ↗️ 分享全部 │    │  ← 底部操作栏 (两个等大按钮)
│  └──────────────────────────┘    │
└──────────────────────────────────┘
```

#### 页面 4：图片对比详情 ImageDetailScreen

```
┌──────────────────────────────────┐
│  [←] IMG_001.png    [↗️][💾][⋮]│
├──────────────────────────────────┤
│  ┌──────────────────────────┐    │
│  │                          │    │
│  │   原图   │  压缩后       │    │  ← 滑块对比（全屏高度）
│  │     [◀ ══ ▶]             │    │    可拖拽分割线
│  │                          │    │
│  └──────────────────────────┘    │
│                                  │
│  [滑块对比] [并排对比] [交替闪现] │  ← SegmentedButton
│                                  │
│  ┌─ 详细数据 ────────────────┐   │
│  │ 原始大小: 1.2 MB          │   │  ← CardSurface 卡片
│  │ 压缩后:   0.38 MB         │   │
│  │ 压缩率:   -68%            │   │    绿色
│  │ 质量评分: 94/100 (极佳)    │   │
│  │ 分辨率:   3840 × 2160     │   │
│  │ 格式:     PNG → WebP      │   │    箭头绿色
│  │ 压缩耗时: 0.8 秒          │   │
│  └──────────────────────────┘   │
└──────────────────────────────────┘
```

**三种对比模式**：
1. **滑块对比**（默认）：垂直分割线左右拖拽，左原图右压缩后
2. **并排对比**：左右两张图并排，同步缩放
3. **交替闪现**：按住屏幕显示原图，松开显示压缩后

#### 页面 5：设置页 SettingsScreen（侧滑抽屉）

```
┌──────────────────────────────────┐
│  [←] 设置                       │
├──────────────────────────────────┤
│                                  │
│  📁 输出设置                     │
│  ├ 输出格式: [PNG][JPEG][WebP]..│  ← Chip 组（选中绿色边框）
│  ├ 保存位置: /Pictures/PicSivo  │
│  └ 文件命名: 原文件名_compressed │
│                                  │
│  ⚡ 压缩设置                     │
│  ├ (●) 自动 (推荐)              │  ← RadioButton
│  ├ ( ) 自定义 → 展开 SSIMULACRA2 滑杆
│  └ 🚀 速度: [快速][平衡][最佳]   │
│                                  │
│  📂 文件管理                     │
│  ├ 🗑️ 自动删除原图    [开关]    │
│  └ 📊 保留压缩历史    [开关]    │
│                                  │
│  ℹ️ 关于                         │
│  ├ 版本: 1.0.0                  │
│  ├ 使用说明 / 隐私政策 / 开源许可 │
│  └ 反馈与建议                    │
│                                  │
│  "图片小一点，处理巧一点。"       │  ← 底部标语 (灰色, 小号)
└──────────────────────────────────┘
```

### 4.4 关键交互规范

| 交互 | 反馈 |
|------|------|
| 点击 CTA 按钮 | 涟漪 + `HapticFeedback.CONFIRM` |
| 拖拽对比分割线 | 平滑跟随 + `HapticFeedback.TEXTURE_TICK` |
| 拖拽滑杆经过刻度 | `HapticFeedback.TEXTURE_TICK` |
| 开关切换 | Material 3 开关动画 + `HapticFeedback.CONFIRM` |
| 压缩完成 | 震动 + TalkBack 播报 |
| 保存成功 | 按钮变 "已保存 ✓" + Success 色 |
| Tab 切换 | 绿色高亮平滑过渡 (200ms) |
| 格式卡片选中 | 绿色描边出现 + 微亮背景 (150ms) |

### 4.5 技术栈

| 层 | 技术 |
|---|---|
| UI | Jetpack Compose + Material 3 (Dark Theme) |
| 架构 | MVVM + ViewModel + StateFlow |
| 图片加载 | Coil 3 |
| 文件访问 | Storage Access Framework + Photo Picker |
| 异步 | Kotlin Coroutines + Flow |
| 本地存储 | Room（压缩历史）+ DataStore（设置） |
| DI | Hilt |
| 导航 | Navigation Compose + DrawerLayout |

---

## 五、JNI 桥接设计

### 5.1 picsivo-bridge Cargo.toml

```toml
[package]
name = "picsivo-bridge"
version = "0.1.0"
edition = "2021"

[lib]
crate-type = ["cdylib"]

[dependencies]
slimdeer = { path = "../slimdeer", default-features = false, features = [
    "parallel", "oxipng", "webp", "jpeg", "avif"
] }
jni = "0.21"

[profile.release]
opt-level = 3
lto = true
codegen-units = 1
strip = "symbols"
```

### 5.2 JNI 导出函数设计

```rust
// picsivo-bridge/src/lib.rs
use jni::sys::jbyteArray;
use jni::JNIEnv;

/// PNG 压缩（自动质量）
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressPng(
    mut env: JNIEnv, _cls: jni::JClass, input: jbyteArray
) -> jbyteArray { /* slimdeer::compress(input, &Settings::default()) */ }

/// JPEG 压缩
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressJpeg(
    mut env: JNIEnv, _cls: jni::JClass, input: jbyteArray
) -> jbyteArray { /* slimdeer::compress_jpeg(input, &Settings::default()) */ }

/// PNG/JPEG → WebP 转换
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToWebp(
    mut env: JNIEnv, _cls: jni::JClass, input: jbyteArray
) -> jbyteArray { /* slimdeer::compress_webp(input, &Settings::default()) */ }

/// PNG/JPEG → AVIF 转换
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToAvif(
    mut env: JNIEnv, _cls: jni::JClass, input: jbyteArray
) -> jbyteArray { /* slimdeer::compress_avif(input, &Settings::default()) */ }

/// 自定义目标质量压缩
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressWithTarget(
    mut env: JNIEnv, _cls: jni::JClass,
    input: jbyteArray, target: jni::jdouble, format: jni::JString
) -> jbyteArray { /* Settings { target: Some(target), .. } */ }

/// 版本号
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_getVersion(
    mut env: JNIEnv, _cls: jni::JClass
) -> jni::jstring { /* "slimdeer 0.3.1 + picsivo-bridge 0.1.0" */ }
```

### 5.3 Kotlin 端封装

```kotlin
// android-app/.../compress/PicsivoEngine.kt
class PicsivoEngine {
    companion object {
        init { System.loadLibrary("picsivo_bridge") }

        @JvmStatic external fun compressPng(input: ByteArray): ByteArray
        @JvmStatic external fun compressJpeg(input: ByteArray): ByteArray
        @JvmStatic external fun compressToWebp(input: ByteArray): ByteArray
        @JvmStatic external fun compressToAvif(input: ByteArray): ByteArray
        @JvmStatic external fun compressWithTarget(input: ByteArray, target: Double, format: String): ByteArray
        @JvmStatic external fun getVersion(): String
    }
}

// android-app/.../compress/CompressionManager.kt
class CompressionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val engine = PicsivoEngine()

    suspend fun compressFile(
        inputUri: Uri,
        outputFormat: OutputFormat,
        targetQuality: Double? = null
    ): CompressionResult = withContext(Dispatchers.Default) {
        val inputBytes = context.contentResolver.openInputStream(inputUri)!!.readBytes()
        val outputBytes = when (outputFormat) {
            OutputFormat.PNG -> engine.compressPng(inputBytes)
            OutputFormat.JPEG -> engine.compressJpeg(inputBytes)
            OutputFormat.WEBP -> engine.compressToWebp(inputBytes)
            OutputFormat.AVIF -> engine.compressToAvif(inputBytes)
            OutputFormat.ORIGINAL -> { /* detect and compress accordingly */ }
        }
        CompressionResult(inputBytes.size, outputBytes.size, outputBytes)
    }
}
```

### 5.4 内存管理策略

| 策略 | 说明 |
|------|------|
| 图片大小限制 | 最大 40MP（与 slimdeer 一致），超出提示用户 |
| 大图预览 | 使用 `preview_pixels = 350_000` 进行搜索，全尺寸验证 |
| JNI 内存传递 | 使用 `byte[]` 传递（JNI 自动管理生命周期） |
| 并发限制 | 单张压缩在 `Dispatchers.Default` 协程中执行 |
| 批量压缩 | 顺序处理（避免内存峰值），每张完成后释放前一张 |

---

## 六、构建流程

### 6.1 环境要求

| 工具 | 版本 | 用途 |
|------|------|------|
| Rust | stable (最新) | 编译 slimdeer + bridge |
| Android NDK | r26+ | C/C++ 交叉编译工具链 |
| Android SDK | API 34 (compileSdk), minSdk 24 | Android 构建 |
| cargo-ndk | 最新 | Rust → Android .so 自动化 |
| JDK | 17+ | Gradle / Android 构建 |
| clang | NDK 自带 | C 依赖编译 |

### 6.2 一键构建脚本

```bash
#!/bin/bash
# scripts/build-android.sh
set -euo pipefail

# 1. 环境检查（默认 D 盘路径，减少 C 盘占用）
export ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-D:/Android/Sdk/ndk/26.1.10909125}"
if [ ! -d "$ANDROID_NDK_HOME" ]; then
    echo "ERROR: Android NDK not found at $ANDROID_NDK_HOME" >&2; exit 1
fi

# 2. 确保 Rust targets 已安装
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

# 3. 安装 cargo-ndk（若未安装）
which cargo-ndk || cargo install cargo-ndk

# 4. 编译所有目标架构
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 build --release -p picsivo-bridge

# 5. 拷贝 .so 到 Android 工程
declare -A ARCH_MAP=(
    ["aarch64-linux-android"]="arm64-v8a"
    ["armv7-linux-androideabi"]="armeabi-v7a"
    ["x86_64-linux-android"]="x86_64"
)
for rust_target in "${!ARCH_MAP[@]}"; do
    android_arch="${ARCH_MAP[$rust_target]}"
    mkdir -p android-app/app/src/main/jniLibs/$android_arch
    cp "target/$rust_target/release/libpicsivo_bridge.so" \
       "android-app/app/src/main/jniLibs/$android_arch/libpicsivo_bridge.so"
done

# 6. 构建 Android APK
cd android-app && ./gradlew assembleRelease
echo "✅ APK: android-app/app/build/outputs/apk/release/app-release.apk"
```

### 6.3 slimdeer 更新流程

```
slimdeer 发布新版本 → git submodule update --remote slimdeer → cargo build --release → ./gradlew assembleRelease → 发布新版 APK
```

**全程零改动 slimdeer 源码。**

---

## 七、APK 体积预估

| 组件 | arm64-v8a | armeabi-v7a |
|------|----------:|------------:|
| slimdeer Rust 代码 | ~1.5 MB | ~1.8 MB |
| mozjpeg | ~0.3 MB | ~0.4 MB |
| libaom | ~1.5 MB | ~2.0 MB |
| libwebp | ~0.4 MB | ~0.5 MB |
| Android 应用代码 + 资源 | ~0.8 MB | 同左 |
| **单架构 APK 合计** | **~4.5 MB** | **~5.2 MB** |

> 使用 ABI split 后，Google Play 按设备架构自动分发对应 APK。
> 去掉 AVIF (libaom) 可再减 ~1.5 MB。

---

## 八、合规与许可

| 组件 | 许可证 | 义务 |
|------|--------|------|
| slimdeer | MIT | 保留版权声明 |
| mozjpeg | IJG + BSD-3 | 保留版权声明 |
| libaom | BSD-2 + 专利授权 | 保留版权声明 |
| libwebp | BSD-3 + 专利授权 | 保留版权声明 |
| fast-ssim2 | MIT | 保留版权声明 |

**必须做的**：
- [ ] 设置页「开源许可」列出所有组件及许可证全文
- [ ] APK 中附带 NOTICE 文件
- [ ] 隐私政策说明"所有图片处理在本地完成，不上传任何数据"

---

## 九、里程碑计划

| 阶段 | 内容 | 交付物 | 预估工期 |
|------|------|--------|:--------:|
| **M0** | 环境验证：cargo-ndk 交叉编译 slimdeer 到 Android .so | 可加载的 .so 文件 | 2-3 天 |
| **M1** | JNI 桥接：picsivo-bridge crate，Kotlin 调用测试 | 可调用的 JNI 函数 | 2-3 天 |
| **M2** | Android 工程骨架：项目搭建、主题、导航、主页 + 进度页 + 结果页 | 可运行的基础 App | 4-5 天 |
| **M3** | 功能完善：图片对比详情、历史记录、设置页、批量压缩 | 功能完整的 App | 3-5 天 |
| **M4** | 打磨发布：动画微交互、错误处理、App Icon、签名打包、许可证页面 | 可发布的 APK | 2-3 天 |
| **总计** | | | **13-19 天** |

---

## 十、风险清单与缓解

| # | 风险 | 概率 | 影响 | 缓解措施 |
|---|------|:----:|:----:|----------|
| R1 | libaom ARM64 NEON 在 NDK 下编译异常 | 低 | 高 | 首版可暂不启用 AVIF，后续版本加入；libaom 有 generic fallback |
| R2 | Windows 下 NDK 交叉编译环境问题 | 中 | 中 | 推荐使用 WSL2 或 Docker 编译 |
| R3 | 大图 (>20MP) 压缩 OOM | 低 | 高 | 限制最大像素数；批量压缩顺序执行；使用预览模式搜索 |
| R4 | JNI 内存泄漏 | 低 | 高 | 使用 jni crate 的安全封装；避免 raw pointer |
| R5 | APK 体积超预期 | 中 | 中 | ABI split；可选去掉 AVIF；strip symbols |
| R6 | slimdeer 版本更新引入 breaking changes | 低 | 中 | 锁定 submodule 到特定 tag；更新前在 dev 分支验证 |

---

## 十一、决策记录

| 编号 | 决策 | 选项 | 选择 | 理由 |
|------|------|------|:----:|------|
| D1 | 技术方案 | A. JNI 原生 / B. WebView+WASM | **A** | 性能最佳，压缩体验好 |
| D2 | 首发架构 | A. 仅 arm64 / B. arm64+v7a / C. 全架构 | **B** | 覆盖 99% 设备 |
| D3 | 首发格式 | A. 全格式 / B. 去掉 AVIF | **待确认** | 去 AVIF 减 1.5MB 且降风险 |
| D4 | 编译环境 | A. Windows / B. WSL2 / C. Docker | **待确认** | 推荐 B 或 C |
| D5 | 发布渠道 | A. Google Play / B. 国内 / C. 都要 / D. 仅 APK | **待确认** | 影响签名和合规 |

---

## 十二、下一步行动

1. **确认剩余决策点**（D3-D5）
2. **启动 M0 环境验证**：安装 NDK，验证 cargo-ndk 交叉编译
3. **创建 picsivo-bridge crate**：实现 JNI 导出函数
4. **搭建 Android 工程**：初始化项目，配置 Compose + Material 3

---

*文档由产品经理角色主导，整合技术评估和交互原型设计完成。*
*参考项目: slimdeer v0.3.1 — MIT License — https://github.com/heydeer/slimdeer*
