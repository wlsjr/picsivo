# 图小巧 PicSivo - 模块化开发执行计划

> **文档用途**: 开发者（小张-苦力码农）按顺序执行的详细开发指南  
> **版本**: v4.0（v1: 2026-12-11 初版; v2: 2026-12-11 开发者审查+原型对齐; v3: 2026-12-12 实机测试+3项修复; v4: 2026-12-13 真机反馈5项修复+全量回归）  
> **日期**: 2026-12-13  
> **参考文档**: PLAN.md v3.0（产品方案）  
> **原型对照**: docs/prototype.html（交互原型，一屏布局）

### ⚠️ 磁盘空间要求

> **所有工具和 SDK 安装到 D 盘，减少 C 盘（系统盘）占用。**
> 
> 预估磁盘占用：
> - Android Studio + SDK + NDK：~15-20 GB → `D:\Android\`
> - Rust 工具链（rustup + cargo）：~2-3 GB → 默认 `C:\Users\%USER%\.cargo`（可设 `CARGO_HOME=D:\.cargo` 和 `RUSTUP_HOME=D:\.rustup` 迁移）
> - 项目构建缓存（Gradle + .gradle）：~5-10 GB → 建议设 `GRADLE_USER_HOME=D:\.gradle`
> - 项目源码：~100 MB → 当前目录
> 
> **总计约 25-35 GB，全部放在 D 盘。**

---

## 执行规则（必须遵守）

1. **严格按顺序执行**: 开发者必须按 M0 → M1 → M2 → ... → M8 顺序执行，不得跳跃
2. **完成即更新**: 完成一个模块后，立即更新进度表状态为 ✅，填写完成日期
3. **验收标准**: 每个模块有明确的 Acceptance Criteria，必须全部满足才能标记完成
4. **受阻处理**: 如遇阻塞，标记为 ❌ 并记录原因，联系产品经理
5. **模块内不跳跃**: 不要在模块内部跳跃执行，按任务清单顺序完成
6. **进度透明**: 每个模块完成后，在文档顶部进度表中更新状态

---

## 进度跟踪表

| 模块 | 状态 | 开始日期 | 完成日期 | 备注 |
|------|------|----------|----------|------|
| M0 | ✅ 已完成 | 2026-12-11 | 2026-12-11 | 环境搭建与验证全部通过（VS Build Tools 手动安装） |
| M1 | ✅ 已完成 | 2026-12-11 | 2026-12-11 | JNI 桥接层开发（5 个 JNI 函数，libpicsivo_bridge.so 5.8M） |
| M2 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | Android 工程骨架（assembleDebug 成功，APK 17MB） |
| M3 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 主页 UI（一屏布局，Header/Branding/Upload/Privacy/Operation 组件齐全） |
| M4 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 压缩引擎集成（JNI 封装 + CompressionManager + FileStorage + Hilt DI） |
| M5 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 压缩进度页（实时进度 + 统计卡片 + 文件列表 + 自动跳转） |
| M6 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 结果页与图片对比（SummaryCard + 滑块/并排/闪现对比 + DetailDataCard） |
| M7 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 历史记录与设置（Room + DataStore + 设置抽屉 + 通知 + 前台服务） |
| M8 | ✅ 已完成 | 2026-12-12 | 2026-12-12 | 打磨与发布（App Icon + ProGuard + Release APK 14MB + 许可证页） |

**状态说明**: ⬜ 未开始 | 🔄 进行中 | ✅ 已完成 | ❌ 受阻

---

## 实机测试与修复记录

### 测试环境
- 模拟器：Android 14 Pixel 6 (x86_64, 412dp)
- 真机：小米 15
- APK：app-debug.apk 28MB

### 第一轮测试（2026-12-12）

**结果：⚠️ 部分通过**

| 类别 | 通过率 | 说明 |
|------|:------:|------|
| UI/交互 | 100% | 全部通过 |
| 屏幕适配 | 100% | 412dp 通过 |
| 功能层 | 60% | ProgressViewModel 数据未传递 |

**修复**：新增 `CompressionStateHolder`（@Singleton）共享状态

### 第二轮测试（2026-12-12）

**结果：✅ 通过**

| 功能 | 实测数据 | 状态 |
|------|----------|:----:|
| PNG 压缩 | 165KB→47KB (-70%) | ✅ |
| PNG→WebP | 137KB→30KB (-77%) | ✅ |
| 进度页 | 显示正确任务数 | ✅ |
| 结果页 | 压缩率/评分正确 | ✅ |
| 文件保存 | _compressed 文件生成 | ✅ |

### 第三轮修复（2026-12-12，真机小米15反馈）

**3 项问题全部修复通过：**

| # | 问题 | 根因 | 修复文件 | 状态 |
|---|------|------|----------|:----:|
| 1 | 图片对比页不显示图片 | SliderComparison 无实际图片参数 | SliderComparison.kt, ImageDetailScreen.kt, DetailViewModel.kt, ResultsViewModel.kt, Models.kt | ✅ |
| 2 | 小米15设置底部开关看不到 | navigationBarsPadding 位置不当 + 缺 verticalScroll | SettingsDrawer.kt | ✅ |
| 3 | 格式转换显示"正在压缩" | 无 TaskType 区分压缩/转换 | CompressionStateHolder.kt, ProgressScreen.kt, ProgressViewModel.kt, HomeViewModel.kt | ✅ |

### 第四轮修复（2026-12-13，真机反馈 5 项 + ResultItem）

| # | 问题 | 修复 | 状态 |
|---|------|------|:----:|
| 1 | 对比页仍无图片 | BitmapFactory + Image(bitmap=) 替代 AsyncImage | ✅ |
| 2 | 对比页缺保存/分享 | ImageDetailScreen 顶部栏添加 Share 按钮 | ✅ |
| 3 | 设置页多余输出格式 | SettingsDrawer 移除输出格式单选组 | ✅ |
| 4 | 关于页暴露引擎名 | "slimdeer 0.3.1" → "来源于开源引擎 MIT/BSD/Apache" | ✅ |
| 5 | 设置页需一屏显示 | 精简间距，verticalScroll 安全网 | ✅ |
| 6 | 结果项点击无响应 | ResultItem Button → Surface(onClick=)，Column → LazyColumn | ✅ |

### 全量回归测试（2026-12-13）

**测试范围**：模拟器 Android 14 Pixel 6 (412dp) + 真机小米 15

| 测试项 | 结果 |
|--------|:----:|
| 主页：选择图片 → 压缩 → 进度页 → 结果页 | ✅ |
| 压缩实测：4.0MB→457KB (-88.8%), 画质 92/100 | ✅ |
| 格式转换：PNG→WebP (-77%) | ✅ |
| 进度页标题：压缩"正在压缩" / 转换"正在转换" | ✅ |
| 结果列表点击进入详情页 | ✅ |
| 详情页：图片对比（Bitmap 渲染）+ 元数据（实际数据） | ✅ |
| 详情页：保存/分享按钮 | ✅ |
| 设置抽屉：一屏显示、底部可见、无输出格式、"开源引擎" | ✅ |
| 多图批量压缩 | ✅ |

### 最终状态

**M0-M8 全部完成 + 4 轮测试通过 + 9 项修复验证通过。**

**测试覆盖**：模拟器 Pixel 6 (412dp) + 真机小米 15

**剩余待办：**
- Release APK 签名（需创建 keystore）
- 多机型适配测试（360dp/480dp/600dp）

---

## 一、项目概述

### 1.1 项目简介

图小巧（PicSivo）是一款基于 slimdeer 引擎的离线图片压缩 Android 应用，核心卖点：
- **完全离线运行，所有图片处理在设备本地完成，不上传任何数据**
- 压缩率超越 TinyPNG 8-22%（SSIMULACRA2 感知质量同分下）
- 自动选择最佳参数，用户无需手动调质量滑块

### 1.2 技术栈回顾

| 层级 | 技术选型 |
|------|----------|
| **底层引擎** | slimdeer v0.3.1（Rust，支持 PNG/JPEG/WebP/AVIF） |
| **JNI 桥接** | picsivo-bridge（Rust crate，cdylib） |
| **Android UI** | Kotlin + Jetpack Compose + Material 3 (Light Theme) |
| **架构模式** | MVVM + ViewModel + StateFlow |
| **图片加载** | Coil 3 |
| **文件访问** | Storage Access Framework + Photo Picker |
| **异步处理** | Kotlin Coroutines + Flow |
| **本地存储** | Room（压缩历史）+ DataStore（设置） |
| **依赖注入** | Hilt |
| **导航** | Navigation Compose + DrawerLayout |

### 1.3 架构图

```
┌──────────────────────────────────────────────────────────┐
│            Android App (Kotlin / Jetpack Compose)          │
│  ┌────────────────────────────────────────────────────┐  │
│  │                UI 层 (Material 3 Light)              │  │
│  │  HomeScreen │ ProgressScreen │ ResultsScreen │      │  │
│  │  ImageDetailScreen │ SettingsDrawer                  │  │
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
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
```

### 1.4 最终目标目录结构

```
image_zip_app/dev/
├── slimdeer/                  # git submodule（零改动）
│   ├── src/                   # slimdeer 核心库 + CLI
│   ├── vendor/                # C 依赖（mozjpeg, libaom, libwebp）
│   └── Cargo.toml
├── picsivo-bridge/            # JNI 桥接 Rust crate（新建）
│   ├── Cargo.toml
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
│   │       │   │   ├── theme/         # 颜色、字体、主题、尺寸
│   │       │   │   ├── home/          # 主页（含上传卡片、操作卡片）
│   │       │   │   ├── progress/      # 压缩进度
│   │       │   │   ├── results/       # 结果页
│   │       │   │   ├── detail/        # 图片对比详情
│   │       │   │   ├── settings/      # 设置抽屉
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
    ├── PLAN.md                # 产品方案
    └── DEV_PLAN.md            # 本文件（开发执行计划）
```

---

## 一、屏幕适配与设备兼容性要求

> 本章节定义 App 在各类 Android 设备上的适配规范，所有模块的 UI 开发必须遵守。

### 1. 屏幕类型

| 屏幕类型 | 说明 | 适配要点 |
|----------|------|----------|
| **直屏 (Flat screen)** | 标准矩形显示屏 | 基线参考，所有布局以此为基准 |
| **刘海屏 (Notch)** | iPhone 风格顶部刘海 | 状态栏高度不固定（24dp-56dp），内容不能延伸到刘海区域 |
| **挖孔屏 (Punch-hole)** | 小圆孔摄像头（居中或角落） | 现代 Android 最常见，注意角落挖孔不要遮挡内容 |
| **水滴屏 (Waterdrop)** | 水滴形缺口 | 中低端旧机型，类似刘海但更小 |
| **异形屏/曲面屏 (Curved edge)** | 三星风格曲面边缘 | 内容必须避开边缘区域（左右各留 8-16dp 安全边距） |
| **折叠屏 (Foldable)** | 新兴品类 | 展开时按大屏/平板处理，需支持 600dp+ 宽度 |

### 2. Safe Area 实现

- 使用 `WindowInsets` API 进行安全区域处理（Compose 原生支持）
- 必须处理以下 inset：
  - **状态栏 inset**：随设备变化（24dp-56dp）
  - **导航栏 inset**：随设备变化（0dp-48dp，手势导航时可能为 0）
  - **Display cutout inset**：刘海/挖孔区域
  - **Edge-to-edge 显示**：必须配合 proper insets padding 使用
- 代码实现方式：
  ```kotlin
  // 在 Scaffold 中统一处理
  Scaffold { innerPadding ->
      Box(
          modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
              .statusBarsPadding()
              .navigationBarsPadding()
              .displayCutoutPadding()
      ) {
          // 页面内容
      }
  }
  ```
- 关键 Modifier：
  - `Modifier.statusBarsPadding()` — 避开状态栏
  - `Modifier.navigationBarsPadding()` — 避开导航栏
  - `Modifier.displayCutoutPadding()` — 避开刘海/挖孔

### 3. 屏幕尺寸支持

| 类别 | 最小宽度 | 典型设备 |
|------|----------|----------|
| 小屏手机 | 360dp | Samsung S21, 旧款 Android 手机 |
| 标准手机 | 390-420dp | iPhone 13/14 (等效), Pixel 7 |
| 大屏手机 | 420-480dp | Samsung Ultra 系列, 小米 Max 系列 |
| 小折叠屏 | ~600dp | Samsung Z Flip（展开状态） |
| 平板 | 600dp+ | Samsung Tab, 小米 Pad |

**响应式布局方案**：使用 Material 3 的 `WindowSizeClass`

| 宽度类别 | 范围 | 布局策略 |
|----------|------|----------|
| Compact | < 600dp | 单列布局，标准手机端 UI |
| Medium | 600-840dp | 可选双列（如结果页/设置页左右分栏） |
| Large | > 840dp | 平板优化布局，充分利用横向空间 |

```kotlin
// WindowSizeClass 使用示例
val windowSizeClass = calculateWindowSizeClass(activity)
when (windowSizeClass.widthSizeClass) {
    WindowWidthSizeClass.Compact -> { /* 单列手机布局 */ }
    WindowWidthSizeClass.Medium -> { /* 双列布局 */ }
    WindowWidthSizeClass.Expanded -> { /* 平板布局 */ }
}
```

### 4. 设备品牌兼容性（中国市场）

必须测试并确保以下品牌设备的兼容性：

| 品牌 | 系统 | 已知问题 |
|------|------|----------|
| 小米 (Xiaomi) | MIUI / HyperOS | 后台进程激进查杀，通知权限模型特殊 |
| vivo | OriginOS / Funtouch OS | 通知渠道限制，自启动权限管理 |
| OPPO | ColorOS | 类似 vivo，电池优化会阻断通知 |
| 华为 (Huawei) | HarmonyOS | 无 Google Play Services，HMS 生态，推送需 HMS Push Kit |
| 荣耀 (Honor) | MagicOS | 分拆后类似华为 |
| 三星 (Samsung) | One UI | 兼容性较好，需处理曲面边缘显示 |
| 一加 (OnePlus) | OxygenOS / ColorOS | 类似 OPPO |

**关键兼容任务**：

- **通知权限**：
  - Android 13+ 需要 `POST_NOTIFICATIONS` 运行时权限
  - 国产 ROM 还需引导用户在系统设置中开启通知（各品牌设置路径不同）
  - 需要提供品牌适配的通知引导弹窗

- **后台保活**：
  - 压缩任务必须使用前台服务（Foreground Service），避免被 MIUI/ColorOS 电池优化杀掉
  - 前台服务通知需设置 `IMPORTANCE_LOW` 避免打扰用户

- **文件访问**：
  - 统一使用 Storage Access Framework（SAF），确保全品牌兼容
  - 避免使用已弃用的 `getExternalStorageDirectory()`

- **启动页**：
  - 各品牌可能有自定义启动页行为
  - 使用 Android 12+ Splash Screen API，并提供向下兼容方案

### 5. 相关模块更新

#### M2（Android 工程骨架）更新
- 新增任务：
  - [ ] 配置 edge-to-edge 显示，启用 `WindowInsets` 处理
  - [ ] 在 `AndroidManifest.xml` 的 Application 中添加 `android:windowSoftInputMode="adjustResize"`
  - [ ] 在 `<activity>` 中添加 `<meta-data android:name="android.app.lib_name" ...>` 和 displayCutout 模式
  - [ ] 在基础 `Scaffold` 中实现安全区域 padding（`statusBarsPadding`, `navigationBarsPadding`, `displayCutoutPadding`）
  - [ ] 添加 `WindowSizeClass` 依赖和工具类
  - [ ] 在 `AndroidManifest.xml` 中配置 `<supports-screens>` 支持所有屏幕尺寸：
    ```xml
    <supports-screens
        android:smallScreens="true"
        android:normalScreens="true"
        android:largeScreens="true"
        android:xlargeScreens="true"
        android:anyDensity="true" />
    ```
- 验收标准新增：
  - [ ] App 在刘海屏/挖孔屏设备上正确显示，内容不被刘海/挖孔遮挡
  - [ ] 导航栏不遮挡 UI 内容（特别是手势导航场景）
  - [ ] 360dp-600dp+ 宽度范围内布局正常

#### M3（主页 UI）更新
- 新增任务：
  - [ ] 所有布局使用 `Modifier.statusBarsPadding()` 和 `Modifier.navigationBarsPadding()`
  - [ ] 上传卡片缩略图改为水平滚动（`LazyRow`），不使用垂直扩展
  - [ ] 主页适配一屏显示 — 避免页面级滚动（内容紧凑布局）
  - [ ] 在 360dp（最小）和 480dp（大屏手机）宽度下测试验证
- 验收标准新增：
  - [ ] 主页在 360dp 宽度下所有内容可见，无截断
  - [ ] 主页在 480dp 宽度下布局合理，不松散
  - [ ] 缩略图水平滚动流畅，不撑高卡片

#### M7（设置与通知）更新
- 新增任务：
  - [ ] 通知实现必须处理国产 ROM 兼容性：
    - 小米：引导用户前往 MIUI 通知设置（设置 → 应用设置 → 图小巧 → 通知管理）
    - vivo/OPPO：引导用户前往 OriginOS/ColorOS 通知设置
    - 华为：考虑 HMS Push Kit 集成（备注：后续版本规划）
  - [ ] 压缩任务使用前台服务（Foreground Service），防止 MIUI/ColorOS 杀后台
  - [ ] 新增任务："各品牌机型兼容性测试清单"，包含检查项：
    - [ ] 小米 MIUI 14+ 通知正常
    - [ ] vivo OriginOS 3.0+ 通知正常
    - [ ] OPPO ColorOS 13+ 通知正常
    - [ ] 华为 HarmonyOS 3.0+ 基本功能正常
    - [ ] 三星 One UI 5.0+ 全功能正常
    - [ ] 前台服务在各品牌不被杀

---

## 模块 M0: 环境搭建与验证

### 描述
搭建完整的开发环境，验证 slimdeer 可以通过 cargo-ndk 交叉编译为 Android .so 动态库。

### 依赖
无（首个模块）

### 预估工期
2-3 天

### 任务清单

#### 环境安装
- [ ] 安装 Rust（rustup，stable 通道）— 安装时设置路径到 D 盘：
  ```powershell
  # 安装前设置环境变量，让 Rust 装到 D 盘
  $env:RUSTUP_HOME = "D:\.rustup"
  $env:CARGO_HOME = "D:\.cargo"
  # 然后运行 rustup-init.exe
  ```
- [ ] 安装 Android Studio（最新版）— 安装到 `D:\Android\Android Studio\`
- [ ] 通过 SDK Manager 安装 Android NDK r26+（推荐 r26.1.10909125）— 安装到 `D:\Android\Sdk\ndk\`
- [ ] 安装 JDK 17+（Android Studio 自带，路径 `D:\Android\Android Studio\jbr\`）
- [ ] 设置 Gradle 缓存到 D 盘：
  ```powershell
  # 系统环境变量
  $env:GRADLE_USER_HOME = "D:\.gradle"
  ```
- [ ] 设置环境变量（所有工具安装到 D 盘，减少 C 盘占用）：
  ```bash
  # Windows 系统环境变量（在系统设置中添加）
  ANDROID_HOME=D:\Android\Sdk
  ANDROID_NDK_HOME=D:\Android\Sdk\ndk\26.1.10909125
  
  # 或在项目 android-app/local.properties 中配置：
  # sdk.dir=D:\\Android\\Sdk
  # ndk.dir=D:\\Android\\Sdk\\ndk\\26.1.10909125
  ```
- [ ] 安装 Android 目标架构：
  ```bash
  rustup target add aarch64-linux-android
  rustup target add armv7-linux-androideabi
  rustup target add x86_64-linux-android
  ```
- [ ] 安装 cargo-ndk：
  ```bash
  cargo install cargo-ndk
  ```

#### 验证编译
- [ ] 进入 slimdeer 目录，执行：
  ```bash
  cd slimdeer
  cargo ndk -t arm64-v8a build --release
  ```
- [ ] 验证输出文件存在：
  ```bash
  ls -lh target/aarch64-linux-android/release/libslimdeer.so
  ```
- [ ] 测试所有三个目标架构：
  ```bash
  cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 build --release
  ```
- [ ] 验证三个 .so 文件都已生成

#### 创建 picsivo-bridge 骨架
- [ ] 在 `image_zip_app/dev/` 目录创建 `picsivo-bridge/` 目录
- [ ] 创建 `picsivo-bridge/Cargo.toml`：
  ```toml
  [package]
  name = "picsivo-bridge"
  version = "0.1.0"
  edition = "2021"

  # 独立 workspace，避免被 slimdeer 的 workspace 吞噬
  [workspace]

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
- [ ] 创建 `picsivo-bridge/src/lib.rs`（空文件占位）：
  ```rust
  // JNI bridge for PicSivo Android app
  ```
- [ ] 验证 picsivo-bridge 可编译：
  ```bash
  cd picsivo-bridge
  cargo ndk -t arm64-v8a build --release
  ```
- [ ] 验证输出 .so 文件名为 `libpicsivo_bridge.so`

### 交付物
- 完整开发环境（Rust + NDK + JDK）
- 三个架构的 .so 文件（slimdeer + picsivo-bridge）
- 环境验证通过

### 验收标准（必须全部满足）
- [ ] `rustc --version` 输出 stable 版本
- [ ] `cargo ndk --version` 正常输出版本号
- [ ] `cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 build --release -p picsivo-bridge` 成功编译
- [ ] 三个 .so 文件均已生成且文件大小 > 0
- [ ] .so 文件可通过 `file` 命令确认为 Android ELF 共享库

---

## 模块 M1: JNI 桥接层开发

### 描述
实现 picsivo-bridge crate 的 JNI 导出函数，使 Kotlin 端可以调用 slimdeer 的压缩功能。

### 依赖
M0（环境搭建完成）

### 预估工期
2-3 天

### 任务清单

#### JNI 函数实现
- [ ] 在 `picsivo-bridge/src/lib.rs` 中实现基础压缩函数：
  ```rust
  use jni::sys::{jbyteArray, jstring, jdouble};
  use jni::{JNIEnv, JClass, JByteArray, JString};
  use slimdeer::{compress, compress_jpeg, compress_webp, compress_avif, Settings};

  /// PNG 压缩（自动质量）
  /// slimdeer::compress 返回 Compressed { png: Vec<u8>, report, outcome }
  #[no_mangle]
  pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressPng(
      mut env: JNIEnv,
      _cls: JClass,
      input: JByteArray,
  ) -> jbyteArray {
      let input_bytes = env.convert_byte_array(&input).expect("Failed to get input bytes");
      let settings = Settings::default();
      match compress(&input_bytes, &settings) {
          Ok(output) => env.byte_array_from_slice(&output.png).expect("Failed to create output array"),
          Err(e) => {
              env.throw_new("java/lang/RuntimeException", &format!("PNG compression failed: {}", e))
                  .expect("Failed to throw exception");
              std::ptr::null_mut()
          }
      }
  }

  /// JPEG 压缩
  /// slimdeer::compress_jpeg 返回 CompressedJpeg { jpeg: Vec<u8>, report }
  #[no_mangle]
  pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressJpeg(
      mut env: JNIEnv,
      _cls: JClass,
      input: JByteArray,
  ) -> jbyteArray {
      let input_bytes = env.convert_byte_array(&input).expect("Failed to get input bytes");
      let settings = Settings::default();
      match compress_jpeg(&input_bytes, &settings) {
          Ok(output) => env.byte_array_from_slice(&output.jpeg).expect("Failed to create output array"),
          Err(e) => {
              env.throw_new("java/lang/RuntimeException", &format!("JPEG compression failed: {}", e))
                  .expect("Failed to throw exception");
              std::ptr::null_mut()
          }
      }
  }

  /// WebP 转换
  /// slimdeer::compress_webp 返回 CompressedWebp { webp: Vec<u8>, report }
  #[no_mangle]
  pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToWebp(
      mut env: JNIEnv,
      _cls: JClass,
      input: JByteArray,
  ) -> jbyteArray {
      let input_bytes = env.convert_byte_array(&input).expect("Failed to get input bytes");
      let settings = Settings::default();
      match compress_webp(&input_bytes, &settings) {
          Ok(output) => env.byte_array_from_slice(&output.webp).expect("Failed to create output array"),
          Err(e) => {
              env.throw_new("java/lang/RuntimeException", &format!("WebP compression failed: {}", e))
                  .expect("Failed to throw exception");
              std::ptr::null_mut()
          }
      }
  }

  /// AVIF 转换
  /// slimdeer::compress_avif 返回 CompressedAvif { avif: Vec<u8>, report }
  #[no_mangle]
  pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToAvif(
      mut env: JNIEnv,
      _cls: JClass,
      input: JByteArray,
  ) -> jbyteArray {
      let input_bytes = env.convert_byte_array(&input).expect("Failed to get input bytes");
      let settings = Settings::default();
      match compress_avif(&input_bytes, &settings) {
          Ok(output) => env.byte_array_from_slice(&output.avif).expect("Failed to create output array"),
          Err(e) => {
              env.throw_new("java/lang/RuntimeException", &format!("AVIF compression failed: {}", e))
                  .expect("Failed to throw exception");
              std::ptr::null_mut()
          }
      }
  }

  /// 获取版本号
  #[no_mangle]
  pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_getVersion(
      mut env: JNIEnv,
      _cls: JClass,
  ) -> jstring {
      let version = "slimdeer 0.3.1 + picsivo-bridge 0.1.0";
      env.new_string(version)
          .expect("Failed to create version string")
          .into_raw()
  }
  ```

- [ ] 编译验证：
  ```bash
  cd picsivo-bridge
  cargo ndk -t arm64-v8a build --release
  ```

#### Kotlin 端封装（占位，完整实现在 M4）
- [ ] 在 `android-app/.../compress/PicsivoEngine.kt` 创建 JNI 封装类：
  ```kotlin
  package com.wlsjr.picsivo.app.compress

  class PicsivoEngine {
      companion object {
          init {
              System.loadLibrary("picsivo_bridge")
          }

          @JvmStatic
          external fun compressPng(input: ByteArray): ByteArray

          @JvmStatic
          external fun compressJpeg(input: ByteArray): ByteArray

          @JvmStatic
          external fun compressToWebp(input: ByteArray): ByteArray

          @JvmStatic
          external fun compressToAvif(input: ByteArray): ByteArray

          @JvmStatic
          external fun getVersion(): String
      }
  }
  ```

#### 单元测试
- [ ] 在 `picsivo-bridge/tests/` 目录创建 JNI 调用测试（需要 Android 环境或使用 Rust 测试模拟）
- [ ] 测试 compressPng 函数（使用测试 PNG 图片）
- [ ] 测试 compressJpeg 函数（使用测试 JPEG 图片）
- [ ] 测试 compressToWebp 函数
- [ ] 测试 compressToAvif 函数
- [ ] 测试 getVersion 函数

### 交付物
- picsivo-bridge crate 完整实现（5 个 JNI 导出函数）
- libpicsivo_bridge.so 动态库
- Kotlin 端 PicsivoEngine 封装类

### 验收标准（必须全部满足）
- [ ] `cargo ndk build --release -p picsivo-bridge` 编译成功
- [ ] 所有 JNI 函数命名符合规范（`Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_xxx`）
- [ ] 错误处理正确（Rust Result → JNI 异常）
- [ ] getVersion 返回正确的版本字符串
- [ ] 所有压缩函数可被 Java 层调用（需在 M4 中验证）

---

## 模块 M2: Android 工程骨架

### 描述
创建 Android 项目工程，配置 Gradle、依赖、主题、导航结构。

### 依赖
M0（环境搭建完成）

### 预估工期
4-5 天

### 任务清单

#### 项目初始化
- [ ] 使用 Android Studio 创建新项目：
  - Application name: `PicSivo`
  - Package name: `com.wlsjr.picsivo.app`
  - Minimum SDK: API 24 (Android 7.0)
  - Build configuration language: Kotlin DSL
- [ ] 在 `image_zip_app/dev/` 创建 `android-app/` 目录，将项目移入
- [ ] 配置 `settings.gradle.kts`：
  ```kotlin
  pluginManagement {
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
      }
  }
  dependencyResolutionManagement {
      repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
      repositories {
          google()
          mavenCentral()
      }
  }
  rootProject.name = "PicSivo"
  include(":app")
  ```

#### Gradle 依赖配置
- [ ] 在项目级 `build.gradle.kts` 配置插件：
  ```kotlin
  plugins {
      id("com.android.application") version "8.2.0" apply false
      id("org.jetbrains.kotlin.android") version "1.9.20" apply false
      id("com.google.dagger.hilt.android") version "2.48" apply false
      id("com.google.devtools.ksp") version "1.9.20-1.0.14" apply false
  }
  ```
- [ ] 在 `app/build.gradle.kts` 配置依赖：
  ```kotlin
  plugins {
      id("com.android.application")
      id("org.jetbrains.kotlin.android")
      id("com.google.dagger.hilt.android")
      id("com.google.devtools.ksp")
  }

  android {
      namespace = "com.wlsjr.picsivo.app"
      compileSdk = 34

      defaultConfig {
          applicationId = "com.wlsjr.picsivo.app"
          minSdk = 24
          targetSdk = 34
          versionCode = 1
          versionName = "1.0.0"
      }

      buildFeatures {
          compose = true
      }

      composeOptions {
          kotlinCompilerExtensionVersion = "1.5.4"
      }

      compileOptions {
          sourceCompatibility = JavaVersion.VERSION_17
          targetCompatibility = JavaVersion.VERSION_17
      }

      kotlinOptions {
          jvmTarget = "17"
      }
  }

  dependencies {
      // Compose BOM
      val composeBom = platform("androidx.compose:compose-bom:2023.10.01")
      implementation(composeBom)
      
      // Compose UI
      implementation("androidx.compose.ui:ui")
      implementation("androidx.compose.ui:ui-graphics")
      implementation("androidx.compose.ui:ui-tooling-preview")
      implementation("androidx.compose.material3:material3")
      implementation("androidx.compose.material:material-icons-extended")
      
      // Activity & Lifecycle
      implementation("androidx.activity:activity-compose:1.8.0")
      implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
      implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
      
      // Navigation
      implementation("androidx.navigation:navigation-compose:2.7.5")
      implementation("androidx.compose.material3:material3-window-size-class")
      
      // Hilt DI
      implementation("com.google.dagger:hilt-android:2.48")
      ksp("com.google.dagger:hilt-compiler:2.48")
      implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
      
      // Room Database
      implementation("androidx.room:room-runtime:2.6.0")
      implementation("androidx.room:room-ktx:2.6.0")
      ksp("androidx.room:room-compiler:2.6.0")
      
      // DataStore
      implementation("androidx.datastore:datastore-preferences:1.0.0")
      
      // Coil (Image loading) — 使用 2.x 稳定版（PLAN.md 写 Coil 3，实际 2.5.0 更成熟）
      implementation("io.coil-kt:coil-compose:2.5.0")
      
      // Coroutines
      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
      
      // Core
      implementation("androidx.core:core-ktx:1.12.0")
  }
  ```

#### 主题配置（Light Theme）
- [ ] 创建 `ui/theme/Color.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.theme

  import androidx.compose.ui.graphics.Color

  // 色彩 Token（与 prototype.html 完全一致）
  val AppBackground = Color(0xFFF8F9FB)          // 页面底色
  val CardSurface = Color(0xFFFFFFFF)            // 卡片背景（白色）
  val Primary = Color(0xFF0EA5E9)                // 主色（Sky Blue 500）
  val PrimaryLight = Color(0xFFE0F2FE)           // 主色浅（Sky 100）
  val PrimaryDark = Color(0xFF0284C7)            // 主色深（Sky 600）
  val Success = Color(0xFF10B981)                // 成功（Emerald 500）
  val SuccessLight = Color(0xFFD1FAE5)           // 成功浅（Emerald 100）
  val TextPrimary = Color(0xFF1E293B)            // 主文字（Slate 800）
  val TextSecondary = Color(0xFF64748B)          // 次文字（Slate 500）
  val TextTertiary = Color(0xFF94A3B8)           // 辅助文字（Slate 400）
  val Border = Color(0xFFE2E8F0)                 // 边框（Slate 200）
  val BorderLight = Color(0xFFF1F5F9)            // 浅边框（Slate 100）
  val Error = Color(0xFFEF4444)                  // 错误
  val Disabled = Color(0xFFE2E8F0)               // 按钮禁用背景
  val DisabledText = Color(0xFF94A3B8)           // 禁用文字
  ```

- [ ] 创建 `ui/theme/Type.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.theme

  import androidx.compose.material3.Typography
  import androidx.compose.ui.text.TextStyle
  import androidx.compose.ui.text.font.FontFamily
  import androidx.compose.ui.text.font.FontWeight
  import androidx.compose.ui.unit.sp

  val AppTypography = Typography(
      headlineLarge = TextStyle(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 44.sp,
          lineHeight = 48.sp,
          letterSpacing = (-0.5).sp
      ),
      headlineMedium = TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 22.sp,
          lineHeight = 28.sp,
          letterSpacing = (-0.5).sp
      ),
      titleMedium = TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          letterSpacing = 0.sp
      ),
      bodyMedium = TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.Normal,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          letterSpacing = 0.25.sp
      ),
      bodySmall = TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 16.sp,
          letterSpacing = 0.2.sp
      ),
      labelLarge = TextStyle(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          lineHeight = 24.sp,
          letterSpacing = 0.1.sp
      ),
      labelMedium = TextStyle(
          fontFamily = FontFamily.Default,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          lineHeight = 18.sp,
          letterSpacing = 0.1.sp
      )
  )
  ```

- [ ] 创建 `ui/theme/Theme.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.theme

  import android.app.Activity
  import androidx.compose.material3.MaterialTheme
  import androidx.compose.material3.lightColorScheme
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.SideEffect
  import androidx.compose.ui.graphics.toArgb
  import androidx.compose.ui.platform.LocalView
  import androidx.core.view.WindowCompat

  private val LightColorScheme = lightColorScheme(
      background = AppBackground,
      surface = CardSurface,
      onBackground = TextPrimary,
      onSurface = TextPrimary,
      onSurfaceVariant = TextSecondary,
      primary = Primary,
      onPrimary = CardSurface,
      secondary = PrimaryDark,
      error = Error,
      surfaceVariant = BorderLight,
      outline = Border,
      outlineVariant = BorderLight
  )

  @Composable
  fun PicSivoTheme(content: @Composable () -> Unit) {
      val view = LocalView.current
      if (!view.isInEditMode) {
          SideEffect {
              val window = (view.context as Activity).window
              window.statusBarColor = AppBackground.toArgb()
              WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
          }
      }

      MaterialTheme(
          colorScheme = LightColorScheme,
          typography = AppTypography,
          content = content
      )
  }
  ```

- [ ] 创建 `ui/theme/Shadows.kt`（卡片阴影规范）：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.theme

  import androidx.compose.ui.unit.dp
  import androidx.compose.ui.graphics.Color

  // 卡片阴影规范（与 prototype.html 一致）
  object CardShadow {
      val elevation = 1.dp
      val ambientColor = Color.Black.copy(alpha = 0.06f)
      val spotColor = Color.Black.copy(alpha = 0.04f)
  }
  ```

- [ ] 创建 `ui/theme/Dimensions.kt`（全局尺寸规范）：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.theme

  import androidx.compose.ui.unit.dp

  object AppDimens {
      // 圆角
      val radiusSm = 8.dp
      val radiusMd = 12.dp
      val radiusLg = 16.dp
      val radiusXl = 20.dp

      // 间距
      val screenPaddingH = 14.dp
      val cardPadding = 16.dp

      // 尺寸
      val statusBarHeight = 36.dp
      val headerHeight = 36.dp
      val privacyBannerHeight = 24.dp
      val thumbnailSize = 56.dp
      val uploadIconSize = 40.dp
      val buttonHeight = 40.dp
  }
  ```

#### 目录结构创建
- [ ] 创建以下目录结构：
  ```
  java/com/wlsjr/picsivo/app/
  ├── MainActivity.kt
  ├── PicsivoApplication.kt
  ├── ui/
  │   ├── theme/
  │   ├── home/
  │   ├── progress/
  │   ├── results/
  │   ├── detail/
  │   ├── history/
  │   ├── settings/
  │   └── components/
  ├── compress/
  ├── data/
  └── viewmodel/
  ```

#### 导航结构
- [ ] 创建 `ui/navigation/PicSivoNavHost.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app.ui.navigation

  import androidx.compose.runtime.Composable
  import androidx.navigation.NavHostController
  import androidx.navigation.compose.NavHost
  import androidx.navigation.compose.composable

  sealed class Screen(val route: String) {
      object Home : Screen("home")
      object Progress : Screen("progress")
      object Results : Screen("results")
      object ImageDetail : Screen("image_detail/{imageId}") {
          fun createRoute(imageId: String) = "image_detail/$imageId"
      }
  }

  @Composable
  fun PicSivoNavHost(navController: NavHostController) {
      NavHost(
          navController = navController,
          startDestination = Screen.Home.route
      ) {
          composable(Screen.Home.route) {
              // HomeScreen() - 待 M3 实现
          }
          composable(Screen.Progress.route) {
              // ProgressScreen() - 待 M5 实现
          }
          composable(Screen.Results.route) {
              // ResultsScreen() - 待 M6 实现
          }
          // ImageDetail - 从结果页点击某张图片时导航
          composable(Screen.ImageDetail.route) {
              // ImageDetailScreen() - 待 M6 实现
          }
      }
  }
  ```

  > **注意**: 设置面板是右侧抽屉（ModalDrawer/MaterialDrawer），不是独立导航页面。
  > 历史记录功能在原型中未出现，暂不在本期实现（或作为后续版本规划）。

- [ ] 创建 `MainActivity.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app

  import android.os.Bundle
  import androidx.activity.ComponentActivity
  import androidx.activity.compose.setContent
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.material3.MaterialTheme
  import androidx.compose.material3.Surface
  import androidx.compose.ui.Modifier
  import androidx.navigation.compose.rememberNavController
  import com.wlsjr.picsivo.app.ui.navigation.PicSivoNavHost
  import com.wlsjr.picsivo.app.ui.theme.PicSivoTheme
  import dagger.hilt.android.AndroidEntryPoint

  @AndroidEntryPoint
  class MainActivity : ComponentActivity() {
      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          setContent {
              PicSivoTheme {
                  Surface(
                      modifier = Modifier.fillMaxSize(),
                      color = MaterialTheme.colorScheme.background
                  ) {
                      val navController = rememberNavController()
                      PicSivoNavHost(navController = navController)
                  }
              }
          }
      }
  }
  ```

- [ ] 创建 `PicsivoApplication.kt`：
  ```kotlin
  package com.wlsjr.picsivo.app

  import android.app.Application
  import dagger.hilt.android.HiltAndroidApp

  @HiltAndroidApp
  class PicsivoApplication : Application()
  ```

- [ ] 在 `AndroidManifest.xml` 注册 Application：
  ```xml
  <application
      android:name=".PicsivoApplication"
      ...>
  ```

### 交付物
- 完整的 Android 项目工程
- Gradle 配置（Hilt、Compose、Room、Coil、Navigation）
- Light Theme 实现
- 导航结构骨架

### 验收标准（必须全部满足）
- [ ] 项目可编译通过（`./gradlew assembleDebug`）
- [ ] App 可启动，显示浅灰背景（#F8F9FB）
- [ ] Material 3 Light Theme 正确应用
- [ ] 导航结构可工作（虽然页面为空）
- [ ] Hilt 依赖注入配置正确
- [ ] App 在刘海屏/挖孔屏设备上正确显示，内容不被刘海/挖孔遮挡
- [ ] 导航栏不遮挡 UI 内容（特别是手势导航场景）
- [ ] 360dp-600dp+ 宽度范围内布局正常，Edge-to-edge 显示正确配合 insets padding
- [ ] `WindowSizeClass` 工具类可用，能获取当前窗口尺寸类别
- [ ] 状态栏文字为深色（isAppearanceLightStatusBars = true）

### 模块 M2: 屏幕适配基础任务（新增）

以下任务补充到 M2 的任务清单中：

#### Edge-to-Edge 显示配置
- [ ] 在 `MainActivity.kt` 中启用 edge-to-edge 显示：
  ```kotlin
  override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)
      // 启用 edge-to-edge
      WindowCompat.setDecorFitsSystemWindows(window, false)
      setContent { ... }
  }
  ```
- [ ] 在 `AndroidManifest.xml` 中添加 display cutout 模式：
  ```xml
  <activity ...>
      <meta-data
          android:name="android.app.LAYOUT_IN_DISPLAY_CUTOUT_MODE"
          android:value="shortEdges" />
  </activity>
  ```
- [ ] 配置 `<supports-screens>` 支持所有屏幕尺寸：
  ```xml
  <supports-screens
      android:smallScreens="true"
      android:normalScreens="true"
      android:largeScreens="true"
      android:xlargeScreens="true"
      android:anyDensity="true" />
  ```

#### Safe Area 基础 Scaffold
- [ ] 创建 `ui/components/SafeAreaScaffold.kt`：
  ```kotlin
  @Composable
  fun SafeAreaScaffold(
      topBar: @Composable () -> Unit = {},
      content: @Composable (PaddingValues) -> Unit
  ) {
      Scaffold(
          topBar = topBar,
          modifier = Modifier
              .statusBarsPadding()
              .displayCutoutPadding()
      ) { innerPadding ->
          Box(
              modifier = Modifier
                  .fillMaxSize()
                  .navigationBarsPadding()
          ) {
              content(innerPadding)
          }
      }
  }
  ```

#### WindowSizeClass 工具类
- [ ] 创建 `ui/util/WindowSizeUtil.kt`：
  ```kotlin
  @Composable
  fun rememberWindowSizeClass(): WindowSizeClass {
      val activity = LocalContext.current as Activity
      return calculateWindowSizeClass(activity)
  }

  enum class AppWindowSizeClass(val label: String) {
      Compact("手机"),
      Medium("小折叠屏/平板"),
      Expanded("大平板")
  }

  @Composable
  fun rememberAppWindowSizeClass(): AppWindowSizeClass {
      val windowSizeClass = rememberWindowSizeClass()
      return when (windowSizeClass.widthSizeClass) {
          WindowWidthSizeClass.Compact -> AppWindowSizeClass.Compact
          WindowWidthSizeClass.Medium -> AppWindowSizeClass.Medium
          WindowWidthSizeClass.Expanded -> AppWindowSizeClass.Expanded
          else -> AppWindowSizeClass.Compact
      }
  }
  ```

---

## 模块 M3: 主页 UI 开发

### 描述
实现主页（HomeScreen）的完整 UI。主页包含以下区域（从上到下），所有内容必须在**一屏内显示，无页面级滚动**：

1. **App Header 行**（~36dp）: 左侧图标+名称/副标题，右侧齿轮设置按钮
2. **Branding 区域**（~34dp）: 居中大标题 "图小巧" + 副标题
3. **上传卡片**（固定高度）: 空状态显示上传区域；选中状态显示缩略图水平滚动
4. **隐私横幅**（~24dp）: 单行灰色文字
5. **操作卡片**（剩余空间）: 双 Tab（压缩 / 格式转换）

### 依赖
M2（Android 工程骨架完成）

### 预估工期
2-3 天

### 任务清单

#### 主页整体布局（一屏，无滚动）
- [ ] 创建 `ui/home/HomeScreen.kt`：
  ```kotlin
  @Composable
  fun HomeScreen(
      onSettingsClick: () -> Unit,
      onCompressClick: () -> Unit,
      onConvertClick: () -> Unit,
      onImagePickerClick: () -> Unit,
      onFolderPickerClick: () -> Unit,
      selectedImages: List<Uri>,
      onClearImages: () -> Unit,
      selectedFormat: String?,
      onFormatSelected: (String) -> Unit,
      activeTab: Int = 0,
      onTabSelected: (Int) -> Unit
  ) {
      Column(
          modifier = Modifier
              .fillMaxSize()
              .background(AppBackground)
              .statusBarsPadding()
              .displayCutoutPadding()
      ) {
          // 1. App Header 行 (~36dp)
          HeaderRow(onSettingsClick = onSettingsClick)

          // 2. Branding 区域 (~34dp)
          BrandingSection()

          // 3-5. 主内容区（flex:1，占据剩余空间，无滚动）
          Column(
              modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth()
                  .padding(horizontal = AppDimens.screenPaddingH)
                  .padding(bottom = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
              // 3. 上传卡片（固定高度，不扩展）
              UploadCard(
                  selectedImages = selectedImages,
                  onImagePickerClick = onImagePickerClick,
                  onFolderPickerClick = onFolderPickerClick,
                  onClearImages = onClearImages
              )

              // 4. 隐私横幅 (~24dp)
              PrivacyBanner()

              // 5. 操作卡片（占据剩余空间）
              OperationCard(
                  selectedTab = activeTab,
                  onTabSelected = onTabSelected,
                  selectedFormat = selectedFormat,
                  onFormatSelected = onFormatSelected,
                  onCompressClick = onCompressClick,
                  onConvertClick = onConvertClick,
                  isCtaEnabled = selectedImages.isNotEmpty()
              )
          }

          // 底部安全区
          Spacer(modifier = Modifier.navigationBarsPadding())
      }
  }
  ```

#### Header 行（图标+名称+设置按钮）
- [ ] 创建 `ui/home/components/HeaderRow.kt`：
  ```kotlin
  @Composable
  fun HeaderRow(onSettingsClick: () -> Unit) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
      ) {
          // 左侧：图标 + 名称/副标题
          Row(verticalAlignment = Alignment.CenterVertically) {
              // 应用图标（28dp 圆角矩形，浅蓝底色，蓝色图片图标）
              Box(
                  modifier = Modifier
                      .size(28.dp)
                      .clip(RoundedCornerShape(6.dp))
                      .background(PrimaryLight),
                  contentAlignment = Alignment.Center
              ) {
                  Icon(
                      imageVector = Icons.Default.Image,
                      contentDescription = null,
                      tint = Primary,
                      modifier = Modifier.size(16.dp)
                  )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                  Text(
                      "图小巧",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = TextPrimary,
                      lineHeight = 16.sp
                  )
                  Text(
                      "PicSivo",
                      fontSize = 10.sp,
                      color = TextTertiary,
                      letterSpacing = 0.3.sp
                  )
              }
          }
          // 右侧：设置按钮（齿轮图标，圆形白色卡片）
          Box(
              modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(CardSurface)
                  .shadow(1.dp, CircleShape)
                  .clickable { onSettingsClick() },
              contentAlignment = Alignment.Center
          ) {
              Icon(
                  imageVector = Icons.Default.Settings,
                  contentDescription = "设置",
                  tint = TextSecondary,
                  modifier = Modifier.size(16.dp)
              )
          }
      }
  }
  ```

#### Branding 区域（居中大标题）
- [ ] 创建 `ui/home/components/BrandingSection.kt`：
  ```kotlin
  @Composable
  fun BrandingSection() {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp, bottom = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
          // 大标题 "图小巧"，"小巧" 部分使用主色
          Text(
              text = "图",
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary
          )
          // 注意：原型中标题为 "图小巧"，其中 "小巧" 使用主色
          // 上面为了简化只写了 "图"，实际应为组合 Text：
          // Text { "图" + AnnotatedString("小巧", color = Primary) }
          // 具体实现用 buildAnnotatedString
          Spacer(modifier = Modifier.height(2.dp))
          Text(
              "图片小一点，处理巧一点。",
              fontSize = 12.sp,
              color = TextSecondary
          )
      }
  }

  // 更精确的实现（推荐）：
  @Composable
  fun BrandingTitle() {
      Text(
          text = buildAnnotatedString {
              append("图")
              withStyle(SpanStyle(color = Primary)) {
                  append("小巧")
              }
          },
          fontSize = 22.sp,
          fontWeight = FontWeight.ExtraBold,
          color = TextPrimary,
          letterSpacing = (-0.5).sp
      )
  }
  ```

#### 隐私横幅（单行灰色文字）
- [ ] 创建 `ui/home/components/PrivacyBanner.kt`：
  ```kotlin
  @Composable
  fun PrivacyBanner() {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .height(AppDimens.privacyBannerHeight),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
      ) {
          Text("🛡️", fontSize = 12.sp)
          Spacer(modifier = Modifier.width(4.dp))
          Text(
              "所有图片在本地处理，不上传任何数据",
              fontSize = 11.sp,
              color = TextTertiary
          )
      }
  }
  ```

#### 上传卡片（空状态 + 选中状态）
- [ ] 创建 `ui/home/components/UploadCard.kt`：
  ```kotlin
  @Composable
  fun UploadCard(
      selectedImages: List<Uri>,
      onImagePickerClick: () -> Unit,
      onFolderPickerClick: () -> Unit,
      onClearImages: () -> Unit
  ) {
      Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(AppDimens.radiusLg),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
          if (selectedImages.isEmpty()) {
              // 空状态：上传区域
              EmptyUploadZone(
                  onImagePickerClick = onImagePickerClick,
                  onFolderPickerClick = onFolderPickerClick
              )
          } else {
              // 选中状态：缩略图水平滚动
              SelectedFilesDisplay(
                  images = selectedImages,
                  onClear = onClearImages
              )
          }
      }
  }

  @Composable
  private fun EmptyUploadZone(
      onImagePickerClick: () -> Unit,
      onFolderPickerClick: () -> Unit
  ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 14.dp)
              .border(
                  width = 2.dp,
                  color = Border,
                  shape = RoundedCornerShape(AppDimens.radiusMd)
              )
              .padding(16.dp, 12.dp, 16.dp, 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
          // 上传图标（40dp 圆形，浅蓝底色）
          Box(
              modifier = Modifier
                  .size(AppDimens.uploadIconSize)
                  .clip(CircleShape)
                  .background(PrimaryLight),
              contentAlignment = Alignment.Center
          ) {
              Icon(
                  imageVector = Icons.Default.CloudUpload,
                  contentDescription = null,
                  tint = Primary,
                  modifier = Modifier.size(22.dp)
              )
          }
          Spacer(modifier = Modifier.height(8.dp))

          Text(
              "拖拽图片或文件夹到此处",
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = TextPrimary
          )
          Text(
              "支持 PNG、JPEG 格式，可多选",
              fontSize = 12.sp,
              color = TextTertiary
          )
          Spacer(modifier = Modifier.height(12.dp))

          // 两个按钮并排
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
              // 选择图片按钮（填充主色）
              Button(
                  onClick = onImagePickerClick,
                  modifier = Modifier.weight(1f),
                  colors = ButtonDefaults.buttonColors(
                      containerColor = Primary,
                      contentColor = Color.White
                  ),
                  shape = RoundedCornerShape(AppDimens.radiusMd),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                  minSize = Dp(40.dp)
              ) {
                  Text("🖼️ 选择图片", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
              }
              // 选择文件夹按钮（描边主色）
              OutlinedButton(
                  onClick = onFolderPickerClick,
                  modifier = Modifier.weight(1f),
                  border = BorderStroke(1.5.dp, Primary),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                  shape = RoundedCornerShape(AppDimens.radiusMd),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
              ) {
                  Text("📁 选择文件夹", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
              }
          }
      }
  }

  @Composable
  private fun SelectedFilesDisplay(
      images: List<Uri>,
      onClear: () -> Unit
  ) {
      Column(modifier = Modifier.padding(16.dp)) {
          // 头部：已选择 X 张 + 清除按钮
          Row(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
          ) {
              Text(
                  "已选择 ${images.size} 张图片",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextPrimary
              )
              TextButton(
                  onClick = onClear,
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
              ) {
                  Text("清除", fontSize = 12.sp, color = Error)
              }
          }

          // 缩略图水平滚动行（56x56）
          LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              contentPadding = PaddingValues(vertical = 4.dp)
          ) {
              itemsIndexed(images) { _, uri ->
                  Box(
                      modifier = Modifier
                          .size(AppDimens.thumbnailSize)
                          .clip(RoundedCornerShape(AppDimens.radiusSm))
                  ) {
                      AsyncImage(
                          model = uri,
                          contentDescription = null,
                          modifier = Modifier.fillMaxSize(),
                          contentScale = ContentScale.Crop
                      )
                  }
              }
          }
      }
  }
  ```

#### 操作卡片（双 Tab）
- [ ] 创建 `ui/home/components/OperationCard.kt`：
  ```kotlin
  @Composable
  fun OperationCard(
      selectedTab: Int,
      onTabSelected: (Int) -> Unit,
      selectedFormat: String?,
      onFormatSelected: (String) -> Unit,
      onCompressClick: () -> Unit,
      onConvertClick: () -> Unit,
      isCtaEnabled: Boolean
  ) {
      Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(AppDimens.radiusLg),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
          Column {
              // Tab 行（带下划线指示器）
              TabRow(
                  selectedTabIndex = selectedTab,
                  containerColor = CardSurface,
                  contentColor = Primary,
                  divider = {}
              ) {
                  TabButton(
                      text = "↓ 压缩",
                      selected = selectedTab == 0,
                      onClick = { onTabSelected(0) }
                  )
                  TabButton(
                      text = "↔ 格式转换",
                      selected = selectedTab == 1,
                      onClick = { onTabSelected(1) }
                  )
              }

              // Tab 内容
              when (selectedTab) {
                  0 -> CompressTabContent(
                      onCtaClick = onCompressClick,
                      isCtaEnabled = isCtaEnabled
                  )
                  1 -> ConvertTabContent(
                      selectedFormat = selectedFormat,
                      onFormatSelected = onFormatSelected,
                      onCtaClick = onConvertClick,
                      isCtaEnabled = isCtaEnabled && selectedFormat != null
                  )
              }
          }
      }
  }

  @Composable
  private fun TabButton(text: String, selected: Boolean, onClick: () -> Unit) {
      Tab(
          selected = selected,
          onClick = onClick,
          text = {
              Text(
                  text = text,
                  fontSize = 14.sp,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                  color = if (selected) Primary else TextTertiary
              )
          }
      )
  }
  ```

#### 压缩 Tab 内容（自动最优，无手动选项）
- [ ] 创建 `ui/home/components/CompressTabContent.kt`：
  ```kotlin
  @Composable
  fun CompressTabContent(
      onCtaClick: () -> Unit,
      isCtaEnabled: Boolean
  ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
      ) {
          // "自动最优" chip + 简要说明
          Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(bottom = 6.dp)
          ) {
              // Chip 样式：浅蓝底色，主色文字和边框
              Box(
                  modifier = Modifier
                      .border(1.5.dp, Primary, RoundedCornerShape(16.dp))
                      .background(PrimaryLight, RoundedCornerShape(16.dp))
                      .padding(horizontal = 12.dp, vertical = 5.dp)
              ) {
                  Text(
                      "自动最优",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Primary
                  )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                  "PNG→PNG, JPEG→JPEG",
                  fontSize = 11.sp,
                  color = TextTertiary
              )
          }

          // 简要说明文字
          Text(
              "自动为每张图选择最佳参数，在保证视觉质量的前提下获得最小文件体积。",
              fontSize = 12.sp,
              color = TextTertiary,
              lineHeight = 16.sp,
              modifier = Modifier.padding(bottom = 8.dp)
          )

          // 全宽 "开始压缩" 按钮（未选择图片时禁用）
          Button(
              onClick = onCtaClick,
              enabled = isCtaEnabled,
              modifier = Modifier.fillMaxWidth(),
              colors = ButtonDefaults.buttonColors(
                  containerColor = Primary,
                  disabledContainerColor = Border,
                  disabledContentColor = TextTertiary
              ),
              shape = RoundedCornerShape(AppDimens.radiusMd)
          ) {
              Text("开始压缩", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
          }
      }
  }
  ```

#### 格式转换 Tab 内容（2x2 网格格式选择）
- [ ] 创建 `ui/home/components/ConvertTabContent.kt`：
  ```kotlin
  @Composable
  fun ConvertTabContent(
      selectedFormat: String?,
      onFormatSelected: (String) -> Unit,
      onCtaClick: () -> Unit,
      isCtaEnabled: Boolean
  ) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
      ) {
          // 提示文字
          Text(
              "请先选择目标格式",
              fontSize = 12.sp,
              color = TextTertiary,
              textAlign = TextAlign.Center,
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 8.dp)
          )

          // 2x2 格式卡片网格
          Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                  FormatCard("PNG", ".png", selectedFormat == "png") {
                      onFormatSelected("png")
                  }
                  FormatCard("WebP", ".webp", selectedFormat == "webp") {
                      onFormatSelected("webp")
                  }
              }
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                  FormatCard("JPEG", ".jpg", selectedFormat == "jpeg") {
                      onFormatSelected("jpeg")
                  }
                  FormatCard("AVIF", ".avif", selectedFormat == "avif") {
                      onFormatSelected("avif")
                  }
              }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // 全宽 "转换" 按钮（未选择格式或图片时禁用）
          Button(
              onClick = onCtaClick,
              enabled = isCtaEnabled,
              modifier = Modifier.fillMaxWidth(),
              colors = ButtonDefaults.buttonColors(
                  containerColor = Primary,
                  disabledContainerColor = Border,
                  disabledContentColor = TextTertiary
              ),
              shape = RoundedCornerShape(AppDimens.radiusMd)
          ) {
              Text("转换", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
          }
      }
  }

  @Composable
  private fun FormatCard(
      name: String,
      extension: String,
      selected: Boolean,
      onClick: () -> Unit
  ) {
      Card(
          modifier = Modifier
              .weight(1f)
              .clickable { onClick() },
          shape = RoundedCornerShape(AppDimens.radiusMd),
          colors = CardDefaults.cardColors(
              containerColor = if (selected) PrimaryLight else CardSurface
          ),
          border = BorderStroke(
              width = if (selected) 1.5.dp else 1.5.dp,
              color = if (selected) Primary else Border
          )
      ) {
          Column(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally
          ) {
              Text(
                  name,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) Primary else TextPrimary
              )
              Text(
                  extension,
                  fontSize = 11.sp,
                  fontFamily = FontFamily.Monospace,
                  color = TextTertiary
              )
          }
      }
  }
  ```

#### 图片选择功能（ViewModel + Photo Picker）
- [ ] 在 `HomeViewModel.kt` 中管理图片选择状态：
  ```kotlin
  @HiltViewModel
  class HomeViewModel @Inject constructor() : ViewModel() {
      private val _selectedImages = MutableStateFlow<List<Uri>>(emptyList())
      val selectedImages: StateFlow<List<Uri>> = _selectedImages.asStateFlow()

      private val _selectedFormat = MutableStateFlow<String?>(null)
      val selectedFormat: StateFlow<String?> = _selectedFormat.asStateFlow()

      private val _activeTab = MutableStateFlow(0)
      val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

      fun onImagesSelected(uris: List<Uri>) {
          _selectedImages.value = uris
      }

      fun clearImages() {
          _selectedImages.value = emptyList()
      }

      fun selectFormat(format: String) {
          _selectedFormat.value = format
      }

      fun selectTab(tab: Int) {
          _activeTab.value = tab
      }

      fun canStartCompression(): Boolean = _selectedImages.value.isNotEmpty()
      fun canStartConversion(): Boolean =
          _selectedImages.value.isNotEmpty() && _selectedFormat.value != null
  }
  ```

- [ ] 在 `HomeScreen.kt` 中使用 Photo Picker：
  ```kotlin
  val pickImages = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickMultipleVisualMedia()
  ) { uris ->
      viewModel.onImagesSelected(uris)
  }

  // 在选择图片按钮中调用
  onClick = { pickImages.launch("image/*") }
  ```

### 交付物
- 完整的 HomeScreen UI（一屏显示，无滚动）
- Header 行（图标 + 名称 + 设置按钮）
- Branding 区域（居中大标题 + 副标题）
- 上传卡片（空状态 + 选中缩略图水平滚动）
- 隐私横幅（单行灰色文字）
- 操作卡片（双 Tab：压缩/格式转换）
- 压缩 Tab：自动最优 chip + 说明 + 按钮
- 格式转换 Tab：2x2 格式网格 + 按钮
- 图片选择功能（Photo Picker）
- CTA 按钮启用/禁用逻辑

### 验收标准（必须全部满足）
- [ ] 主页在一屏内显示完成，无页面级滚动（所有内容使用 flexbox 固定高度分配）
- [ ] App Header 行显示：左侧 28dp 图标 + "图小巧"/"PicSivo"，右侧 32dp 齿轮按钮
- [ ] Branding 区域显示居中 "图小巧"（22sp，"小巧" 使用主色 #0EA5E9）+ 副标题 "图片小一点，处理巧一点。"
- [ ] 隐私横幅为单行灰色文字：🛡️ 所有图片在本地处理，不上传任何数据
- [ ] 上传卡片空状态：40dp 圆形图标 + "拖拽图片或文件夹到此处" + "支持 PNG、JPEG 格式，可多选" + 两个并排按钮（[🖼️ 选择图片] 填充主色, [📁 选择文件夹] 描边主色）
- [ ] 选中状态：56x56 缩略图水平滚动（LazyRow）+ "已选择 X 张图片" + "清除" 按钮，卡片高度固定不扩展
- [ ] 操作卡片 Tab 行："↓ 压缩" | "↔ 格式转换"，激活 Tab 有主色下划线
- [ ] 压缩 Tab："自动最优" chip + "PNG→PNG, JPEG→JPEG" 提示 + 简要说明 + "开始压缩" 按钮（未选图片时禁用）
- [ ] 格式转换 Tab："请先选择目标格式" + 2x2 格式网格（PNG/WebP/JPEG/AVIF）+ "转换" 按钮（未选格式或图片时禁用）
- [ ] Photo Picker 可正常选择图片
- [ ] Light Theme 正确应用（白色卡片、浅灰背景、主色 #0EA5E9）
- [ ] 主页在 360dp 宽度下所有内容可见，无截断
- [ ] 主页在 480dp 宽度下布局合理，不松散
- [ ] 所有区域使用 `statusBarsPadding()` 和 `navigationBarsPadding()`，无内容被系统栏遮挡

### 原型对照检查清单（M3 UI 元素 → prototype.html 组件）
| 计划组件 | 原型 CSS 类 | 原型尺寸 |
|----------|-------------|----------|
| Header 行 | `.app-header` | padding: 4px 16px 2px |
| Header 图标 | `.app-header-icon` | 28x28px, border-radius: 6px |
| Header 名称 | `.app-header-title .name` | 13px, bold |
| Header 副标题 | `.app-header-title .sub` | 10px, tertiary |
| 设置按钮 | `.settings-btn` | 32x32px, circle |
| Branding 标题 | `.branding-title` | 22px, extra-bold |
| Branding 副标题 | `.branding-subtitle` | 12px |
| 上传卡片 | `.card.upload-card` | border-radius: 16px |
| 上传区域 | `.upload-zone` | 2px dashed border, 12px radius |
| 上传图标 | `.upload-icon` | 40x40px, circle |
| 选择图片按钮 | `.btn.btn-primary` | flex:1 |
| 选择文件夹按钮 | `.btn.btn-outline` | flex:1, border: 1.5px |
| 缩略图行 | `.thumbnail-row` | 56x56px items |
| 隐私横幅 | `.privacy-banner` | 11px, tertiary |
| 操作卡片 | `.card.operation-card` | padding: 0 |
| Tab 行 | `.tab-row` | border-bottom |
| Tab 按钮 | `.tab-btn` | 14px, active: primary underline |
| 自动最优 chip | `.chip` | primary-light bg, primary border |
| 格式卡片 | `.format-card` | 2x2 grid, 1.5px border |
| CTA 按钮 | `.btn.btn-primary.btn-full` | width: 100% |

---

## 模块 M4: 压缩引擎集成

### 描述
实现完整的压缩流程，从图片选择到压缩处理再到文件保存。

### 依赖
M1（JNI 桥接层完成）、M3（主页 UI 完成）

### 预估工期
3 天

### 任务清单

#### CompressionManager 实现
- [ ] 创建 `compress/CompressionManager.kt`：
  ```kotlin
  @Inject
  class CompressionManager @Inject constructor(
      @ApplicationContext private val context: Context
  ) {
      private val engine = PicsivoEngine()
      
      suspend fun compressFile(
          inputUri: Uri,
          outputFormat: OutputFormat,
          onProgress: (Float) -> Unit = {}
      ): CompressionResult = withContext(Dispatchers.Default) {
          val inputBytes = context.contentResolver.openInputStream(inputUri)
              ?.readBytes()
              ?: throw IOException("Cannot open input file")
          
          onProgress(0.1f)
          
          val outputBytes = when (outputFormat) {
              OutputFormat.PNG -> engine.compressPng(inputBytes)
              OutputFormat.JPEG -> engine.compressJpeg(inputBytes)
              OutputFormat.WEBP -> engine.compressToWebp(inputBytes)
              OutputFormat.AVIF -> engine.compressToAvif(inputBytes)
              OutputFormat.ORIGINAL -> {
                  // 根据原图格式自动选择
                  val format = detectImageFormat(inputBytes)
                  when (format) {
                      "png" -> engine.compressPng(inputBytes)
                      "jpeg" -> engine.compressJpeg(inputBytes)
                      else -> throw IllegalArgumentException("Unsupported format")
                  }
              }
          }
          
          onProgress(0.9f)
          
          val result = CompressionResult(
              inputSize = inputBytes.size,
              outputSize = outputBytes.size,
              outputBytes = outputBytes,
              outputFormat = outputFormat
          )
          
          onProgress(1.0f)
          result
      }
      
      private fun detectImageFormat(bytes: ByteArray): String {
          // PNG: 89 50 4E 47
          if (bytes.size >= 4 && bytes[0] == 0x89.toByte() && 
              bytes[1] == 0x50.toByte() && bytes[2] == 0x4E.toByte() && 
              bytes[3] == 0x47.toByte()) {
              return "png"
          }
          // JPEG: FF D8 FF
          if (bytes.size >= 3 && bytes[0] == 0xFF.toByte() && 
              bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()) {
              return "jpeg"
          }
          return "unknown"
      }
  }
  ```

#### 数据类定义
- [ ] 创建 `compress/Models.kt`：
  ```kotlin
  enum class OutputFormat {
      PNG, JPEG, WEBP, AVIF, ORIGINAL
  }

  data class CompressionResult(
      val inputSize: Int,
      val outputSize: Int,
      val outputBytes: ByteArray,
      val outputFormat: OutputFormat
  ) {
      val compressionRatio: Float
          get() = (outputSize - inputSize).toFloat() / inputSize
      
      val isSmaller: Boolean
          get() = outputSize < inputSize
  }

  data class CompressionTask(
      val id: String,
      val inputUri: Uri,
      val inputFileName: String,
      val outputFormat: OutputFormat,
      val status: CompressionStatus = CompressionStatus.PENDING,
      val progress: Float = 0f,
      val result: CompressionResult? = null,
      val outputUri: Uri? = null
  )

  enum class CompressionStatus {
      PENDING, COMPRESSING, COMPLETED, FAILED
  }
  ```

#### 文件存储
- [ ] 创建 `compress/FileStorage.kt`：
  ```kotlin
  @Inject
  class FileStorage @Inject constructor(
      @ApplicationContext private val context: Context
  ) {
      fun saveCompressedFile(
          result: CompressionResult,
          originalFileName: String
      ): Uri {
          val outputDir = getOutputDirectory()
          val extension = when (result.outputFormat) {
              OutputFormat.PNG -> "png"
              OutputFormat.JPEG -> "jpg"
              OutputFormat.WEBP -> "webp"
              OutputFormat.AVIF -> "avif"
              OutputFormat.ORIGINAL -> "png"
          }
          val fileName = "${originalFileName}_compressed.$extension"
          val outputFile = File(outputDir, fileName)
          
          outputFile.outputStream().use { it.write(result.outputBytes) }
          
          return FileProvider.getUriForFile(
              context,
              "${context.packageName}.fileprovider",
              outputFile
          )
      }
      
      private fun getOutputDirectory(): File {
          val picturesDir = Environment.getExternalStoragePublicDirectory(
              Environment.DIRECTORY_PICTURES
          )
          val appDir = File(picturesDir, "PicSivo")
          if (!appDir.exists()) {
              appDir.mkdirs()
          }
          return appDir
      }
  }
  ```

- [ ] 在 `AndroidManifest.xml` 配置 FileProvider：
  ```xml
  <provider
      android:name="androidx.core.content.FileProvider"
      android:authorities="${applicationId}.fileprovider"
      android:exported="false"
      android:grantUriPermissions="true">
      <meta-data
          android:name="android.support.FILE_PROVIDER_PATHS"
          android:resource="@xml/file_paths" />
  </provider>
  ```

- [ ] 创建 `res/xml/file_paths.xml`：
  ```xml
  <?xml version="1.0" encoding="utf-8"?>
  <paths>
      <external-path name="pictures" path="Pictures/PicSivo/" />
  </paths>
  ```

#### 单图压缩流程
- [ ] 在 `HomeViewModel.kt` 中实现压缩启动逻辑：
  ```kotlin
  @HiltViewModel
  class HomeViewModel @Inject constructor(
      private val compressionManager: CompressionManager,
      private val fileStorage: FileStorage
  ) : ViewModel() {
      private val _compressionState = MutableStateFlow<CompressionState>(CompressionState.Idle)
      val compressionState: StateFlow<CompressionState> = _compressionState.asStateFlow()
      
      fun startCompression() {
          viewModelScope.launch {
              _compressionState.value = CompressionState.Compressing
              
              val uris = _selectedImages.value
              val results = mutableListOf<CompressionResult>()
              
              for (uri in uris) {
                  try {
                      val result = compressionManager.compressFile(
                          inputUri = uri,
                          outputFormat = OutputFormat.ORIGINAL,
                          onProgress = { progress ->
                              // TODO: 更新进度
                          }
                      )
                      val outputUri = fileStorage.saveCompressedFile(result, "image")
                      results.add(result)
                  } catch (e: Exception) {
                      // TODO: 错误处理
                  }
              }
              
              _compressionState.value = CompressionState.Completed(results)
          }
      }
  }

  sealed class CompressionState {
      object Idle : CompressionState()
      object Compressing : CompressionState()
      data class Completed(val results: List<CompressionResult>) : CompressionState()
      data class Error(val message: String) : CompressionState()
  }
  ```

### 交付物
- CompressionManager 完整实现
- FileStorage 文件保存功能
- 单图压缩流程（选择 → 压缩 → 保存）
- 进度回调机制

### 验收标准（必须全部满足）
- [ ] 选择图片后可成功压缩
- [ ] 压缩后的文件保存到 `/Pictures/PicSivo/` 目录
- [ ] 压缩结果包含正确的输入/输出大小
- [ ] 压缩率计算正确
- [ ] 错误处理正确（如文件不存在、格式不支持）

---

## 模块 M5: 压缩进度页

### 描述
实现压缩进度页面，显示实时进度、统计信息、已完成列表。

### 依赖
M4（压缩引擎集成完成）

### 预估工期
2-3 天

### 任务清单

#### 进度页面布局
- [ ] 创建 `ui/progress/ProgressScreen.kt`：
  ```kotlin
  @Composable
  fun ProgressScreen(
      progress: Float,
      savedMB: String,
      timeRemaining: String,
      compressionRatio: String,
      qualityScore: Int,
      tasks: List<CompressionTask>
  ) {
      // 进度页在卡片内显示，无顶部栏（与原型一致）
      Card(
          modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
          shape = RoundedCornerShape(AppDimens.radiusLg),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
          Column(
              modifier = Modifier
                  .fillMaxSize()
                  .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
              // 1. 进度预览区（渐变背景 + 大百分比）
              ProgressPreview(progress = progress)

              // 2. 进度条
              CompressionProgressBar(progress = progress)

              // 3. 统计信息（2x2 网格）
              StatsCard(
                  savedMB = savedMB,
                  timeRemaining = timeRemaining,
                  compressionRatio = compressionRatio,
                  qualityScore = qualityScore
              )

              // 4. 文件列表（可滚动）
              TaskList(tasks = tasks)
          }
      }
  }
  ```

#### 进度预览组件
- [ ] 创建 `ui/progress/components/ProgressPreview.kt`：
  ```kotlin
  @Composable
  fun ProgressPreview(progress: Float) {
      Box(
          modifier = Modifier
              .fillMaxWidth()
              .height(120.dp)
              .clip(RoundedCornerShape(AppDimens.radiusMd))
              .background(
                  brush = Brush.linearGradient(
                      colors = listOf(PrimaryLight, Color(0xFFF0F9FF))
                  )
              ),
          contentAlignment = Alignment.Center
      ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                  text = "${(progress * 100).toInt()}%",
                  fontSize = 40.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontFamily = FontFamily.Monospace,
                  color = Primary,
                  lineHeight = 44.sp
              )
              Text(
                  "正在压缩中...",
                  fontSize = 12.sp,
                  color = TextSecondary
              )
          }
      }
  }
  ```

#### 进度条组件
- [ ] 创建 `ui/progress/components/ProgressBar.kt`：
  ```kotlin
  @Composable
  fun CompressionProgressBar(progress: Float) {
      LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
          color = Success,
          trackColor = BorderLight
      )
  }
  ```

#### 统计卡片（2x2 网格）
- [ ] 创建 `ui/progress/components/StatsCard.kt`：
  ```kotlin
  @Composable
  fun StatsCard(
      savedMB: String,
      timeRemaining: String,
      compressionRatio: String,
      qualityScore: Int
  ) {
      Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
              StatItem("已节省", savedMB, isGreen = true, Modifier.weight(1f))
              StatItem("剩余时间", timeRemaining, Modifier.weight(1f))
          }
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
              StatItem("压缩率", compressionRatio, Modifier.weight(1f))
              StatItem("质量分数", qualityScore.toString(), Modifier.weight(1f))
          }
      }
  }

  @Composable
  private fun StatItem(
      label: String,
      value: String,
      modifier: Modifier = Modifier,
      isGreen: Boolean = false
  ) {
      Box(
          modifier = modifier
              .background(BorderLight, RoundedCornerShape(AppDimens.radiusSm))
              .padding(8.dp),
          contentAlignment = Alignment.Center
      ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                  value,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  color = if (isGreen) Success else TextPrimary
              )
              Text(
                  label,
                  fontSize = 10.sp,
                  color = TextTertiary
              )
          }
      }
  }
  ```

#### 任务列表
- [ ] 创建 `ui/progress/components/TaskList.kt`：
  ```kotlin
  @Composable
  fun TaskList(tasks: List<CompressionTask>) {
      LazyColumn {
          items(tasks) { task ->
              TaskItem(task = task)
          }
      }
  }

  @Composable
  fun TaskItem(task: CompressionTask) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
      ) {
          // 完成状态图标（18dp 绿色圆形 + 勾选，与原型一致）
          when (task.status) {
              CompressionStatus.COMPLETED -> Box(
                  modifier = Modifier
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(SuccessLight),
                  contentAlignment = Alignment.Center
              ) {
                  Icon(
                      Icons.Default.Check,
                      contentDescription = null,
                      tint = Success,
                      modifier = Modifier.size(10.dp)
                  )
              }
              CompressionStatus.COMPRESSING -> Box(
                  modifier = Modifier
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(PrimaryLight),
                  contentAlignment = Alignment.Center
              ) {
                  Icon(
                      Icons.Default.HourglassTop,
                      contentDescription = null,
                      tint = Primary,
                      modifier = Modifier.size(10.dp)
                  )
              }
              CompressionStatus.PENDING -> Box(
                  modifier = Modifier
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(BorderLight),
                  contentAlignment = Alignment.Center
              ) {
                  Icon(
                      Icons.Default.Schedule,
                      contentDescription = null,
                      tint = TextTertiary,
                      modifier = Modifier.size(10.dp)
                  )
              }
              CompressionStatus.FAILED -> Icon(
                  Icons.Default.Error,
                  contentDescription = null,
                  tint = Error,
                  modifier = Modifier.size(18.dp)
              )
          }

          Spacer(modifier = Modifier.width(8.dp))

          // 文件名
          Text(
              task.inputFileName,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = TextPrimary,
              modifier = Modifier.weight(1f)
          )

          // 压缩率（完成后显示）
          if (task.status == CompressionStatus.COMPLETED && task.result != null) {
              Text(
                  "${(task.result.compressionRatio * 100).toInt()}%",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  fontFamily = FontFamily.Monospace,
                  color = Success
              )
          }
      }
  }
  ```

#### 状态管理
- [ ] 在 `ProgressViewModel.kt` 中管理压缩任务状态：
  ```kotlin
  @HiltViewModel
  class ProgressViewModel @Inject constructor(
      private val compressionManager: CompressionManager,
      private val fileStorage: FileStorage
  ) : ViewModel() {
      private val _tasks = MutableStateFlow<List<CompressionTask>>(emptyList())
      val tasks: StateFlow<List<CompressionTask>> = _tasks.asStateFlow()
      
      private var isCancelled = false
      
      fun startBatchCompression(uris: List<Uri>, format: OutputFormat) {
          viewModelScope.launch {
              val tasks = uris.mapIndexed { index, uri ->
                  CompressionTask(
                      id = index.toString(),
                      inputUri = uri,
                      inputFileName = getFileName(uri),
                      outputFormat = format
                  )
              }
              _tasks.value = tasks
              
              for (i in tasks.indices) {
                  if (isCancelled) break
                  
                  val task = tasks[i]
                  _tasks.value = _tasks.value.toMutableList().apply {
                      set(i, task.copy(status = CompressionStatus.COMPRESSING))
                  }
                  
                  try {
                      val result = compressionManager.compressFile(
                          inputUri = task.inputUri,
                          outputFormat = format,
                          onProgress = { progress ->
                              updateTaskProgress(i, progress)
                          }
                      )
                      val outputUri = fileStorage.saveCompressedFile(result, task.inputFileName)
                      
                      _tasks.value = _tasks.value.toMutableList().apply {
                          set(i, task.copy(
                              status = CompressionStatus.COMPLETED,
                              result = result,
                              outputUri = outputUri
                          ))
                      }
                  } catch (e: Exception) {
                      _tasks.value = _tasks.value.toMutableList().apply {
                          set(i, task.copy(status = CompressionStatus.FAILED))
                      }
                  }
              }
          }
      }
      
      fun cancelCompression() {
          isCancelled = true
      }
      
      private fun updateTaskProgress(index: Int, progress: Float) {
          _tasks.value = _tasks.value.toMutableList().apply {
              set(index, get(index).copy(progress = progress))
          }
      }
  }
  ```

### 交付物
- 完整的 ProgressScreen UI
- 实时进度显示
- 统计信息卡片
- 已完成任务列表
- 取消功能

### 验收标准（必须全部满足）
- [ ] 批量压缩时进度条实时更新
- [ ] 统计信息（已节省、压缩率、剩余时间、质量分数）正确显示
- [ ] 已完成任务列表正确显示状态
- [ ] 取消功能可正常中断压缩
- [ ] 状态转换正确（PENDING → COMPRESSING → COMPLETED）

### 原型对照检查清单（M5 进度页 → prototype.html 组件）
| 计划组件 | 原型 CSS 类 | 原型规格 |
|----------|-------------|----------|
| 进度预览区 | `.progress-preview` | 120px, gradient bg, 40px percentage |
| 进度条 | `.progress-bar-wrap` / `.progress-bar` | 6px, success color |
| 统计卡片 (2x2) | `.progress-stats` / `.stat-item` | 4 items: saved, time, ratio, quality |
| 文件列表（可滚动） | `.progress-file-list` | flex:1, overflow-y: auto |
| 文件条目 | `.progress-file-item` | check icon + name + ratio |

---

## 模块 M6: 结果页与图片对比

### 描述
实现结果页面和图片对比详情页面，支持三种对比模式。

### 依赖
M5（压缩进度页完成）

### 预估工期
3-4 天

### 任务清单

#### 结果页面
- [ ] 创建 `ui/results/ResultsScreen.kt`：
  ```kotlin
  @Composable
  fun ResultsScreen(
      results: List<CompressionResult>,
      outputUris: List<Uri>,
      onImageClick: (Int) -> Unit,
      onSaveAllClick: () -> Unit,
      onShareAllClick: () -> Unit,
      onBackToHomeClick: () -> Unit
  ) {
      // 结果页包含：总结卡片 + 结果列表卡片 + 返回按钮
      // 整个页面可滚动（与原型一致）
      Column(
          modifier = Modifier
              .fillMaxSize()
              .background(AppBackground)
              .verticalScroll(rememberScrollState())
              .padding(14.dp)
      ) {
          // 1. 总结卡片
          SummaryCard(results = results, onSaveAllClick, onShareAllClick)

          Spacer(modifier = Modifier.height(6.dp))

          // 2. 结果列表卡片（可滚动）
          Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(AppDimens.radiusLg),
              colors = CardDefaults.cardColors(containerColor = CardSurface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
              Column(modifier = Modifier.padding(16.dp)) {
                  results.forEachIndexed { index, result ->
                      ResultItem(
                          result = result,
                          outputUri = outputUris[index],
                          onClick = { onImageClick(index) }
                      )
                  }
              }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // 3. 返回首页按钮
          TextButton(
              onClick = onBackToHomeClick,
              modifier = Modifier.fillMaxWidth()
          ) {
              Text("← 返回首页", color = TextSecondary)
          }
      }
  }
  ```

#### 总结卡片
- [ ] 创建 `ui/results/components/SummaryCard.kt`：
  ```kotlin
  @Composable
  fun SummaryCard(
      results: List<CompressionResult>,
      onSaveAllClick: () -> Unit,
      onShareAllClick: () -> Unit
  ) {
      val totalInput = results.sumOf { it.inputSize }
      val totalOutput = results.sumOf { it.outputSize }
      val savingsPercent = ((1f - totalOutput.toFloat() / totalInput.toFloat()) * 100).toInt()
      val qualityScore = 92 // TODO: 从实际压缩结果计算

      Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(AppDimens.radiusLg),
          colors = CardDefaults.cardColors(containerColor = CardSurface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
          Column(
              modifier = Modifier.padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
          ) {
              // 大号压缩率 (44sp, success color, monospace)
              Text(
                  "-${savingsPercent}%",
                  fontSize = 44.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontFamily = FontFamily.Monospace,
                  color = Success,
                  lineHeight = 48.sp
              )
              Text("总体积缩减", fontSize = 13.sp, color = TextSecondary)

              Spacer(modifier = Modifier.height(10.dp))

              // 前后大小对比区
              Row(
                  modifier = Modifier
                      .fillMaxWidth()
                      .background(BorderLight, RoundedCornerShape(AppDimens.radiusMd))
                      .padding(10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
              ) {
                  // 压缩前
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                          formatFileSize(totalInput),
                          fontSize = 18.sp,
                          fontWeight = FontWeight.Bold,
                          fontFamily = FontFamily.Monospace,
                          color = TextPrimary
                      )
                      Text("压缩前", fontSize = 10.sp, color = TextTertiary)
                  }

                  // 箭头
                  Spacer(modifier = Modifier.width(12.dp))
                  Box(
                      modifier = Modifier
                          .size(28.dp)
                          .clip(CircleShape)
                          .background(SuccessLight),
                      contentAlignment = Alignment.Center
                  ) {
                      Icon(
                          Icons.Default.ArrowForward,
                          contentDescription = null,
                          tint = Success,
                          modifier = Modifier.size(14.dp)
                      )
                  }
                  Spacer(modifier = Modifier.width(12.dp))

                  // 压缩后
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                          formatFileSize(totalOutput),
                          fontSize = 18.sp,
                          fontWeight = FontWeight.Bold,
                          fontFamily = FontFamily.Monospace,
                          color = Success
                      )
                      Text("压缩后", fontSize = 10.sp, color = TextTertiary)
                  }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // 画质评分条
              QualityBar(score = qualityScore)

              Spacer(modifier = Modifier.height(12.dp))

              // 操作按钮行
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                  Button(
                      onClick = onSaveAllClick,
                      modifier = Modifier.weight(1f),
                      colors = ButtonDefaults.buttonColors(containerColor = Primary),
                      shape = RoundedCornerShape(AppDimens.radiusMd)
                  ) {
                      Text("💾 全部保存")
                  }
                  OutlinedButton(
                      onClick = onShareAllClick,
                      modifier = Modifier.weight(1f),
                      border = BorderStroke(1.5.dp, Primary),
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                      shape = RoundedCornerShape(AppDimens.radiusMd)
                  ) {
                      Text("📤 分享")
                  }
              }
          }
      }
  }

  @Composable
  fun QualityBar(score: Int) {
      Column(modifier = Modifier.fillMaxWidth()) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
          ) {
              Text("画质评分", fontSize = 12.sp, color = TextSecondary)
              Text(
                  "$score / 100",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  color = Primary
              )
          }
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
              progress = { score / 100f },
              modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
              color = Primary,
              trackColor = BorderLight
          )
      }
  }
  ```

#### 结果列表项
- [ ] 创建 `ui/results/components/ResultItem.kt`：
  ```kotlin
  @Composable
  fun ResultItem(
      fileName: String,
      inputSize: Int,
      outputSize: Int,
      outputUri: Uri,
      compressionRatio: Float,
      onClick: () -> Unit
  ) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .clickable { onClick() }
              .padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
      ) {
          // 36x36 缩略图
          AsyncImage(
              model = outputUri,
              contentDescription = null,
              modifier = Modifier
                  .size(36.dp)
                  .clip(RoundedCornerShape(AppDimens.radiusSm)),
              contentScale = ContentScale.Crop
          )

          Spacer(modifier = Modifier.width(10.dp))

          // 文件名 + 大小详情
          Column(modifier = Modifier.weight(1f)) {
              Text(
                  fileName,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
              )
              Text(
                  "${formatFileSize(inputSize)} → ${formatFileSize(outputSize)}",
                  fontSize = 10.sp,
                  fontFamily = FontFamily.Monospace,
                  color = TextTertiary
              )
          }

          // 压缩率
          Text(
              "${(compressionRatio * 100).toInt()}%",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              color = Success
          )
      }
  }
  ```

#### 图片对比详情页
- [ ] 创建 `ui/detail/ImageDetailScreen.kt`：
  ```kotlin
  @Composable
  fun ImageDetailScreen(
      originalUri: Uri,
      compressedUri: Uri,
      result: CompressionResult,
      onBackClick: () -> Unit
  ) {
      var comparisonMode by remember { mutableStateOf(ComparisonMode.SLIDER) }
      
      Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
          // 顶部栏
          TopAppBar(
              title = { Text("图片对比") },
              navigationIcon = {
                  IconButton(onClick = onBackClick) {
                      Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                  }
              }
          )
          
          // 对比区域
          Box(modifier = Modifier.weight(1f)) {
              when (comparisonMode) {
                  ComparisonMode.SLIDER -> SliderComparison(originalUri, compressedUri)
                  ComparisonMode.SIDE_BY_SIDE -> SideBySideComparison(originalUri, compressedUri)
                  ComparisonMode.FLASH -> FlashComparison(originalUri, compressedUri)
              }
          }
          
          // 对比模式切换
          ComparisonModeSelector(
              selectedMode = comparisonMode,
              onModeSelected = { comparisonMode = it }
          )
          
          // 详细数据
          DetailDataCard(result = result)
      }
  }
  ```

#### 滑块对比模式
- [ ] 创建 `ui/detail/components/SliderComparison.kt`：
  ```kotlin
  @Composable
  fun SliderComparison(originalUri: Uri, compressedUri: Uri) {
      var sliderPosition by remember { mutableStateOf(0.5f) }
      
      Box(modifier = Modifier.fillMaxSize()) {
          // 原图（全屏）
          AsyncImage(
              model = originalUri,
              contentDescription = "原图",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Fit
          )
          
          // 压缩图（裁剪）
          Box(
              modifier = Modifier
                  .fillMaxWidth()
                  .fillMaxHeight()
                  .clip(RectangleShape)
                  .graphicsLayer {
                      scaleX = sliderPosition
                      transformOrigin = TransformOrigin(0f, 0f)
                  }
          ) {
              AsyncImage(
                  model = compressedUri,
                  contentDescription = "压缩后",
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Fit
              )
          }
          
          // 分割线
          Box(
              modifier = Modifier
                  .fillMaxHeight()
                  .width(4.dp)
                  .offset(x = (sliderPosition * 100).dp)
                  .background(Primary)
          )
          
          // 拖拽手柄
          Icon(
              imageVector = Icons.Default.DragHandle,
              contentDescription = "拖拽对比",
              tint = Primary,
              modifier = Modifier
                  .offset(x = (sliderPosition * 100).dp - 24.dp)
                  .align(Alignment.Center)
                  .pointerInput(Unit) {
                      detectHorizontalDragGestures { change, dragAmount ->
                          change.consume()
                          sliderPosition = (sliderPosition + dragAmount / size.width)
                              .coerceIn(0f, 1f)
                      }
                  }
          )
      }
  }
  ```

#### 并排对比模式
- [ ] 创建 `ui/detail/components/SideBySideComparison.kt`：
  ```kotlin
  @Composable
  fun SideBySideComparison(originalUri: Uri, compressedUri: Uri) {
      Row(modifier = Modifier.fillMaxSize()) {
          Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
          ) {
              AsyncImage(
                  model = originalUri,
                  contentDescription = "原图",
                  modifier = Modifier
                      .fillMaxWidth()
                      .weight(1f),
                  contentScale = ContentScale.Fit
              )
              Text("原图", color = TextSecondary)
          }
          Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally
          ) {
              AsyncImage(
                  model = compressedUri,
                  contentDescription = "压缩后",
                  modifier = Modifier
                      .fillMaxWidth()
                      .weight(1f),
                  contentScale = ContentScale.Fit
              )
              Text("压缩后", color = TextSecondary)
          }
      }
  }
  ```

#### 交替闪现模式
- [ ] 创建 `ui/detail/components/FlashComparison.kt`：
  ```kotlin
  @Composable
  fun FlashComparison(originalUri: Uri, compressedUri: Uri) {
      var showOriginal by remember { mutableStateOf(true) }
      
      Box(
          modifier = Modifier
              .fillMaxSize()
              .pointerInput(Unit) {
                  detectTapGestures(
                      onPress = {
                          showOriginal = true
                          tryAwaitRelease()
                          showOriginal = false
                      }
                  )
              }
      ) {
          AsyncImage(
              model = if (showOriginal) originalUri else compressedUri,
              contentDescription = if (showOriginal) "原图" else "压缩后",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Fit
          )
          
          Text(
              text = if (showOriginal) "按住查看原图" else "松开查看压缩后",
              color = TextPrimary,
              modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .padding(16.dp)
                  .background(Color.Black.copy(alpha = 0.5f))
                  .padding(8.dp)
          )
      }
  }
  ```

#### 对比模式选择器
- [ ] 创建 `ui/detail/components/ComparisonModeSelector.kt`：
  ```kotlin
  @Composable
  fun ComparisonModeSelector(
      selectedMode: ComparisonMode,
      onModeSelected: (ComparisonMode) -> Unit
  ) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceEvenly
      ) {
          ComparisonModeButton("滑块对比", ComparisonMode.SLIDER, selectedMode, onModeSelected)
          ComparisonModeButton("并排对比", ComparisonMode.SIDE_BY_SIDE, selectedMode, onModeSelected)
          ComparisonModeButton("交替闪现", ComparisonMode.FLASH, selectedMode, onModeSelected)
      }
  }
  ```

### 交付物
- 完整的 ResultsScreen UI
- 总结卡片（压缩率、大小对比）
- 结果列表
- ImageDetailScreen 三种对比模式
- 详细数据卡片

### 验收标准（必须全部满足）
- [ ] 结果页显示总体积缩减百分比和大小对比
- [ ] 可点击进入图片对比详情页
- [ ] 三种对比模式（滑块、并排、闪现）均可正常切换
- [ ] 滑块对比可拖拽分割线
- [ ] 详细数据正确显示（大小、压缩率、质量评分）
- [ ] 结果页包含 "💾 全部保存" 和 "📤 分享" 按钮
- [ ] 结果页包含 "← 返回首页" 按钮

### 原型对照检查清单（M6 结果页 → prototype.html 组件）
| 计划组件 | 原型 CSS 类 | 原型规格 |
|----------|-------------|----------|
| 大号压缩率 | `.result-big-number` | 44px, success color |
| 前后对比区 | `.result-comparison` | before/after sizes + arrow |
| 画质评分条 | `.quality-bar-wrap` / `.quality-bar` | header + 6px bar |
| 保存/分享按钮 | `.result-actions` | 2 buttons, flex:1 each |
| 结果列表 | `.result-list` / `.result-item` | thumb + name + detail + ratio |
| 对比滑块 | `.compare-slider-wrap` | 180px height, draggable handle |
| 对比模式切换 | `.mode-switch` / `.mode-btn` | 3 buttons: 滑块/并排/交替 |
| 详细数据 | `.detail-data` / `.detail-row` | 6 rows of label-value pairs |

---

## 模块 M7: 设置与通知

### 描述
实现设置抽屉（SettingsDrawer，从右侧滑出）和压缩完成通知功能。设置通过 DataStore 持久化。
> **注意**: 原型中没有独立的历史记录页面。历史数据通过 Room 存储，但不在 UI 上展示（后续版本规划）。

### 依赖
M2（Android 工程骨架完成）

### 预估工期
3-4 天

### 任务清单

#### Room 数据库（后台存储，无 UI）
- [ ] 创建 `data/CompressionHistoryEntity.kt`：
  ```kotlin
  @Entity(tableName = "compression_history")
  data class CompressionHistoryEntity(
      @PrimaryKey(autoGenerate = true) val id: Long = 0,
      val inputFileName: String,
      val inputSize: Int,
      val outputSize: Int,
      val compressionRatio: Float,
      val outputFormat: String,
      val outputUri: String,
      val timestamp: Long = System.currentTimeMillis()
  )
  ```

- [ ] 创建 `data/CompressionHistoryDao.kt`、`data/AppDatabase.kt`、`data/DatabaseModule.kt`
  （同原计划，但无 HistoryScreen UI）

#### DataStore 设置
- [ ] 创建 `data/UserPreferences.kt`：
  ```kotlin
  class UserPreferences @Inject constructor(
      @ApplicationContext private val context: Context
  ) {
      private val Context.dataStore by preferencesDataStore(name = "user_preferences")

      companion object {
          val OUTPUT_FORMAT = stringPreferencesKey("output_format")
          val SAVE_LOCATION = stringPreferencesKey("save_location")
          val FILE_NAMING = stringPreferencesKey("file_naming")
          val AUTO_DELETE_ORIGINAL = booleanPreferencesKey("auto_delete_original")
          val KEEP_HISTORY = booleanPreferencesKey("keep_history")
          val COMPRESSION_COMPLETE_NOTIFY = booleanPreferencesKey("compression_complete_notify")
      }

      val outputFormat: Flow<String> = context.dataStore.data.map { it[OUTPUT_FORMAT] ?: "保持原格式" }
      val saveLocation: Flow<String> = context.dataStore.data.map { it[SAVE_LOCATION] ?: "/Pictures/Compressed" }
      val fileNaming: Flow<String> = context.dataStore.data.map { it[FILE_NAMING] ?: "原名_compressed" }
      val autoDeleteOriginal: Flow<Boolean> = context.dataStore.data.map { it[AUTO_DELETE_ORIGINAL] ?: false }
      val keepHistory: Flow<Boolean> = context.dataStore.data.map { it[KEEP_HISTORY] ?: true }
      val compressionCompleteNotify: Flow<Boolean> = context.dataStore.data.map { it[COMPRESSION_COMPLETE_NOTIFY] ?: true }

      // setter 方法省略（同原计划）
  }
  ```

#### 设置抽屉（右侧滑出）
- [ ] 创建 `ui/settings/SettingsDrawer.kt`：
  ```kotlin
  @Composable
  fun SettingsDrawer(
      isOpen: Boolean,
      onDismiss: () -> Unit,
      preferences: UserPreferences
  ) {
      val outputFormat by preferences.outputFormat.collectAsState(initial = "保持原格式")
      val saveLocation by preferences.saveLocation.collectAsState(initial = "/Pictures/Compressed")
      val fileNaming by preferences.fileNaming.collectAsState(initial = "原名_compressed")
      val autoDelete by preferences.autoDeleteOriginal.collectAsState(initial = false)
      val keepHistory by preferences.keepHistory.collectAsState(initial = true)
      val notifyEnabled by preferences.compressionCompleteNotify.collectAsState(initial = true)

      if (isOpen) {
          // 遮罩层
          Box(
              modifier = Modifier
                  .fillMaxSize()
                  .background(Color.Black.copy(alpha = 0.2f))
                  .clickable { onDismiss() }
          )
          // 抽屉内容（从右侧滑出，宽 300dp）
          Card(
              modifier = Modifier
                  .fillMaxHeight()
                  .width(300.dp)
                  .align(Alignment.CenterEnd)
                  .shadow(4.dp),
              shape = RoundedCornerShape(0.dp),
              colors = CardDefaults.cardColors(containerColor = CardSurface)
          ) {
              Column(
                  modifier = Modifier
                      .fillMaxSize()
                      .verticalScroll(rememberScrollState())
                      .padding(24.dp)
              ) {
                  // 标题行
                  Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                  ) {
                      Text("设置", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                      Box(
                          modifier = Modifier
                              .size(32.dp)
                              .clip(CircleShape)
                              .background(BorderLight)
                              .clickable { onDismiss() },
                          contentAlignment = Alignment.Center
                      ) {
                          Text("✕", fontSize = 16.sp, color = TextSecondary)
                      }
                  }
                  Spacer(modifier = Modifier.height(24.dp))

                  // ===== 通知设置 =====
                  SettingsSectionTitle("通知设置")
                  SettingsToggleItem(
                      label = "🔔 压缩完成通知",
                      description = "压缩任务完成后发送系统通知提醒",
                      checked = notifyEnabled,
                      onCheckedChange = { /* TODO: update preference */ }
                  )
                  Spacer(modifier = Modifier.height(24.dp))

                  // ===== 输出 =====
                  SettingsSectionTitle("输出")
                  SettingsInfoItem(label = "输出格式", value = outputFormat)
                  SettingsInfoItem(label = "保存位置", value = saveLocation)
                  SettingsInfoItem(label = "文件命名", value = fileNaming)
                  Spacer(modifier = Modifier.height(24.dp))

                  // ===== 文件管理 =====
                  SettingsSectionTitle("文件管理")
                  SettingsToggleItem(
                      label = "完成后自动删除原文件",
                      checked = autoDelete,
                      onCheckedChange = { /* TODO */ }
                  )
                  SettingsToggleItem(
                      label = "保留处理历史",
                      checked = keepHistory,
                      onCheckedChange = { /* TODO */ }
                  )
                  Spacer(modifier = Modifier.height(24.dp))

                  // ===== 关于 =====
                  SettingsSectionTitle("关于")
                  SettingsInfoItem(label = "版本", value = "1.0.0")
                  SettingsLinkItem(label = "开源许可", onClick = { /* TODO */ })
                  SettingsLinkItem(label = "隐私政策", onClick = { /* TODO */ })
                  SettingsLinkItem(label = "意见反馈", onClick = { /* TODO */ })
              }
          }
      }
  }

  @Composable
  private fun SettingsSectionTitle(title: String) {
      Text(
          title,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = TextTertiary,
          modifier = Modifier.padding(bottom = 12.dp)
      )
  }

  @Composable
  private fun SettingsToggleItem(
      label: String,
      description: String? = null,
      checked: Boolean,
      onCheckedChange: (Boolean) -> Unit
  ) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
      ) {
          Column(modifier = Modifier.weight(1f)) {
              Text(label, fontSize = 14.sp, color = TextPrimary)
              if (description != null) {
                  Text(description, fontSize = 12.sp, color = TextTertiary)
              }
          }
          // Toggle switch (Material3 Switch)
          Switch(
              checked = checked,
              onCheckedChange = onCheckedChange,
              colors = SwitchDefaults.colors(
                  checkedThumbColor = CardSurface,
                  checkedTrackColor = Primary,
                  uncheckedThumbColor = CardSurface,
                  uncheckedTrackColor = Border
              )
          )
      }
  }

  @Composable
  private fun SettingsInfoItem(label: String, value: String) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween
      ) {
          Text(label, fontSize = 14.sp, color = TextPrimary)
          Text(value, fontSize = 13.sp, color = TextSecondary)
      }
  }

  @Composable
  private fun SettingsLinkItem(label: String, onClick: () -> Unit) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp)
              .clickable { onClick() },
          horizontalArrangement = Arrangement.SpaceBetween
      ) {
          Text(label, fontSize = 14.sp, color = TextPrimary)
          Text("查看", fontSize = 13.sp, color = Primary)
      }
  }
  ```

> **设置抽屉使用方式**: 在 `MainActivity.kt` 或 `HomeScreen` 顶层使用 `ModalDrawer` 包裹，
> 点击 Header 行的齿轮按钮打开抽屉。

#### 通知功能实现
- [ ] 创建 `compress/CompressionNotifier.kt`：
  （同原计划，保持不变）

- [ ] 在 `AndroidManifest.xml` 添加通知权限：
  ```xml
  <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
  ```

- [ ] 在 `PicsivoApplication.kt` 中初始化通知渠道：
  ```kotlin
  @HiltAndroidApp
  class PicsivoApplication : Application() {
      @Inject lateinit var notifier: CompressionNotifier
      
      override fun onCreate() {
          super.onCreate()
          notifier.createNotificationChannel()
      }
  }
  ```

- [ ] 在批量压缩完成后（ProgressViewModel 或 CompressionManager）调用通知：
  ```kotlin
  // 在所有图片压缩完成后
  val totalSaved = results.sumOf { it.inputSize - it.outputSize }.toLong()
  notifier.sendCompletionNotification(results.size, totalSaved)
  ```

#### 国产 ROM 通知兼容性处理
- [ ] 创建 `util/NotificationGuideHelper.kt`，提供各品牌通知设置跳转：
  ```kotlin
  object NotificationGuideHelper {
      // 根据品牌返回通知设置 Intent
      fun getNotificationSettingIntent(context: Context): Intent {
          return when (Build.MANUFACTURER.lowercase()) {
              "xiaomi" -> xiaomiNotificationIntent(context)
              "vivo" -> vivoNotificationIntent(context)
              "oppo" -> oppoNotificationIntent(context)
              "huawei" -> huaweiNotificationIntent(context)
              "honor" -> honorNotificationIntent(context)
              else -> defaultNotificationIntent(context)
          }
      }

      private fun xiaomiNotificationIntent(context: Context): Intent {
          // MIUI: 设置 → 应用设置 → 图小巧 → 通知管理
          return Intent("miui.intent.action.APP_PERM_EDITOR").apply {
              setClassName("com.miui.securitycenter",
                  "com.miui.permcenter.permissions.PermissionsEditorActivity")
              putExtra("extra_pkgname", context.packageName)
          }
      }

      private fun vivoNotificationIntent(context: Context): Intent {
          // OriginOS: 设置 → 应用与权限 → 图小巧 → 通知
          return Intent().apply {
              setClassName("com.vivo.notificationmanager",
                  "com.vivo.notificationmanager.SettingsActivity")
              putExtra("packageName", context.packageName)
          }
      }

      private fun oppoNotificationIntent(context: Context): Intent {
          // ColorOS: 设置 → 应用管理 → 图小巧 → 通知管理
          return Intent().apply {
              putExtra("packageName", context.packageName)
              setClassName("com.coloros.notificationmanager",
                  "com.coloros.notificationmanager.NotificationActivity")
          }
      }

      private fun huaweiNotificationIntent(context: Context): Intent {
          // HarmonyOS: 设置 → 应用和服务 → 应用管理 → 图小巧 → 通知
          return Intent().apply {
              setClassName("com.huawei.systemmanager",
                  "com.huawei.notificationmgr.ui.NotificationMgrActivity")
              putExtra("packageName", context.packageName)
          }
      }

      private fun defaultNotificationIntent(context: Context): Intent {
          return Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
              putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
          }
      }
  }
  ```
- [ ] 创建 `ui/components/NotificationGuideDialog.kt`，在用户拒绝通知权限时弹出引导：
  ```kotlin
  @Composable
  fun NotificationGuideDialog(
      showDialog: Boolean,
      onDismiss: () -> Unit,
      onGoToSettings: () -> Unit
  ) {
      if (showDialog) {
          AlertDialog(
              onDismissRequest = onDismiss,
              title = { Text("开启通知") },
              text = {
                  Text("为了在压缩完成后及时通知您，请前往系统设置开启通知权限。\n\n" +
                       "当前设备：${Build.MANUFACTURER}")
              },
              confirmButton = {
                  TextButton(onClick = onGoToSettings) {
                      Text("前往设置")
                  }
              },
              dismissButton = {
                  TextButton(onClick = onDismiss) {
                      Text("稍后再说")
                  }
              }
          )
      }
  }
  ```

#### 前台服务实现（防止 MIUI/ColorOS 杀后台）
- [ ] 创建 `service/CompressionForegroundService.kt`：
  ```kotlin
  class CompressionForegroundService : Service() {
      companion object {
          const val CHANNEL_ID = "compression_service_channel"
          const val NOTIFICATION_ID = 1002
      }

      override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
          val notification = createNotification("正在压缩图片...")
          startForeground(NOTIFICATION_ID, notification)
          return START_STICKY
      }

      override fun onBind(intent: Intent?): IBinder? = null

      private fun createNotification(text: String): Notification {
          return NotificationCompat.Builder(this, CHANNEL_ID)
              .setContentTitle("图小巧")
              .setContentText(text)
              .setSmallIcon(R.drawable.ic_notification)
              .setPriority(NotificationCompat.PRIORITY_LOW) // 低优先级，不打扰用户
              .setOngoing(true)
              .build()
      }
  }
  ```
- [ ] 在 `AndroidManifest.xml` 注册前台服务：
  ```xml
  <service
      android:name=".service.CompressionForegroundService"
      android:foregroundServiceType="dataSync"
      android:exported="false" />
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
  ```

### 交付物
- Room 数据库实现（后台存储）
- DataStore 设置存储
- 设置抽屉 UI（从右侧滑出，含 4 个分区）
- 压缩完成通知功能（渠道创建 + 通知发送）

### 验收标准（必须全部满足）
- [ ] 压缩完成后历史记录正确保存到 Room 数据库
- [ ] 设置抽屉从右侧滑出，点击遮罩或关闭按钮可关闭
- [ ] 设置抽屉包含 4 个分区：通知设置、输出、文件管理、关于
- [ ] 通知设置区：压缩完成通知开关可正常切换
- [ ] 输出区：输出格式显示 "保持原格式"、保存位置显示 "/Pictures/Compressed"、文件命名显示 "原名_compressed"
- [ ] 文件管理区：自动删除原文件开关 + 保留处理历史开关
- [ ] 关于区：版本 "1.0.0"、开源许可/隐私政策/意见反馈链接
- [ ] 设置页面不包含压缩质量、压缩模式、速度选择等手动选项
- [ ] 通知渠道 "压缩任务" 创建成功
- [ ] 批量压缩完成后收到系统通知，显示 "已完成 X 张图片压缩，共节省 X MB"
- [ ] 点击通知可打开结果页面
- [ ] 通知开关可正确切换，关闭后不再发送通知
- [ ] Android 13+ 设备上 `POST_NOTIFICATIONS` 运行时权限请求正常
- [ ] 各品牌机型兼容性测试清单通过（见下方清单）

### 各品牌机型兼容性测试清单

#### 小米 (Xiaomi) - MIUI 14+ / HyperOS
- [ ] 通知权限：运行时权限请求弹窗正常显示
- [ ] 通知开启引导：弹窗可跳转至 MIUI 通知设置页
- [ ] 前台服务：压缩任务进行中不被 MIUI 电池优化杀死
- [ ] 文件访问：SAF 文件选择器正常工作

#### vivo - OriginOS 3.0+
- [ ] 通知权限：运行时权限请求弹窗正常显示
- [ ] 通知开启引导：弹窗可跳转至 OriginOS 通知设置页
- [ ] 前台服务：压缩任务进行中不被 OriginOS 电池优化杀死
- [ ] 文件访问：SAF 文件选择器正常工作

#### OPPO - ColorOS 13+
- [ ] 通知权限：运行时权限请求弹窗正常显示
- [ ] 通知开启引导：弹窗可跳转至 ColorOS 通知设置页
- [ ] 前台服务：压缩任务进行中不被 ColorOS 电池优化杀死
- [ ] 文件访问：SAF 文件选择器正常工作

#### 华为 (Huawei) - HarmonyOS 3.0+
- [ ] 基本功能：图片选择、压缩、保存正常工作
- [ ] 通知：基本通知功能正常（HMS Push Kit 后续版本考虑）
- [ ] 前台服务：压缩任务进行中基本正常
- [ ] 文件访问：SAF 文件选择器正常工作（无 GMS 不影响）

#### 荣耀 (Honor) - MagicOS
- [ ] 基本功能：图片选择、压缩、保存正常工作
- [ ] 通知：通知功能正常（类似华为）
- [ ] 前台服务：压缩任务进行中基本正常

#### 三星 (Samsung) - One UI 5.0+
- [ ] 全功能正常：通知、前台服务、文件访问全部正常
- [ ] 曲面屏：内容不被曲面边缘遮挡（左右安全边距）
- [ ] 折叠屏：展开后布局正确适配（600dp+ 宽度）

#### 一加 (OnePlus) - OxygenOS / ColorOS
- [ ] 基本功能正常（类似 OPPO）
- [ ] 通知功能正常
- [ ] 前台服务正常

---

## 模块 M8: 打磨与发布准备

### 描述
完成 App 图标、启动页、动画、错误处理、签名打包等发布前准备工作。

### 依赖
M0-M7 全部完成

### 预估工期
2-3 天

### 任务清单

#### App 图标
- [ ] 使用 Android Studio Image Asset 工具生成图标：
  - 背景：品牌渐变 `#0EA5E9 → #0284C7`（45° 对角线，Sky Blue）
  - 前景：极简图片框轮廓（白色圆角矩形描边）
- [ ] 生成所有尺寸的图标（mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi）
- [ ] 配置 Adaptive Icon（Android 8.0+）

#### 启动页（Splash Screen）
- [ ] 在 `res/values/themes.xml` 配置启动页主题：
  ```xml
  <style name="Theme.PicSivo.Splash" parent="Theme.SplashScreen">
      <item name="windowSplashScreenBackground">#F8F9FB</item>
      <item name="windowSplashScreenAnimatedIcon">@drawable/splash_icon</item>
      <item name="postSplashScreenTheme">@style/Theme.PicSivo</item>
  </style>
  ```
- [ ] 在 `MainActivity.kt` 中启用 Splash Screen：
  ```kotlin
  override fun onCreate(savedInstanceState: Bundle?) {
      val splashScreen = installSplashScreen()
      super.onCreate(savedInstanceState)
      // ...
  }
  ```

#### ProGuard/R8 规则
- [ ] 在 `app/proguard-rules.pro` 添加 JNI 保护规则：
  ```proguard
  # JNI
  -keepclasseswithmembernames class * {
      native <methods>;
  }
  -keep class com.wlsjr.picsivo.app.compress.PicsivoEngine {
      *;
  }
  
  # Room
  -keep class * extends androidx.room.RoomDatabase
  -keep @androidx.room.Entity class *
  ```

#### Release 签名
- [ ] 在 `app/build.gradle.kts` 配置签名：
  ```kotlin
  android {
      signingConfigs {
          create("release") {
              storeFile = file("keystore/release.keystore")
              storePassword = System.getenv("KEYSTORE_PASSWORD")
              keyAlias = System.getenv("KEY_ALIAS")
              keyPassword = System.getenv("KEY_PASSWORD")
          }
      }
      buildTypes {
          release {
              signingConfig = signingConfigs.getByName("release")
              isMinifyEnabled = true
              proguardFiles(
                  getDefaultProguardFile("proguard-android-optimize.txt"),
                  "proguard-rules.pro"
              )
          }
      }
  }
  ```

#### 开源许可页面
- [ ] 创建 `ui/settings/OssLicensesScreen.kt`：
  ```kotlin
  @Composable
  fun OssLicensesScreen(onBackClick: () -> Unit) {
      Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
          TopAppBar(
              title = { Text("开源许可") },
              navigationIcon = {
                  IconButton(onClick = onBackClick) {
                      Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                  }
              }
          )
          LazyColumn {
              item {
                  LicenseItem("slimdeer", "MIT License", "https://github.com/heydeer/slimdeer")
              }
              item {
                  LicenseItem("mozjpeg", "IJG + BSD-3", "https://github.com/mozilla/mozjpeg")
              }
              item {
                  LicenseItem("libaom", "BSD-2", "https://aomedia.googlesource.com/aom/")
              }
              item {
                  LicenseItem("libwebp", "BSD-3", "https://chromium.googlesource.com/libwebp")
              }
          }
      }
  }
  ```

#### 构建 Release APK
- [ ] 生成签名密钥：
  ```bash
  keytool -genkey -v -keystore release.keystore -alias picsivo -keyalg RSA -keysize 2048 -validity 10000
  ```
- [ ] 构建 Release APK：
  ```bash
  ./gradlew assembleRelease
  ```
- [ ] 验证 APK 签名：
  ```bash
  apksigner verify --print-certs app-release.apk
  ```

### 交付物
- App 图标（所有尺寸）
- 启动页
- Release APK
- 开源许可页面

### 验收标准（必须全部满足）
- [ ] App 图标正确显示
- [ ] 启动页正常显示（Android 12+）
- [ ] Release APK 可正常安装
- [ ] APK 签名正确
- [ ] 开源许可页面信息完整

---

## 测试与兼容性

> 本章节定义 App 在各类设备上的测试要求，确保屏幕适配和品牌兼容性达到发布标准。

### 1. 最低测试设备要求

必须使用至少 **5 台真机** 覆盖以下屏幕类型：

| 序号 | 设备类型 | 代表设备（示例） | 测试重点 |
|------|----------|------------------|----------|
| 1 | 直屏（标准尺寸） | Pixel 7 / Samsung A 系列 | 基线参考，所有功能正常 |
| 2 | 刘海屏 | iPhone 等效 Android（如 OnePlus 7） | 状态栏区域不被遮挡 |
| 3 | 挖孔屏 | Samsung S21/S22 / Xiaomi 12 | 挖孔区域不遮挡内容 |
| 4 | 水滴屏（旧机型） | Redmi Note 系列 | 小屏适配（360dp） |
| 5 | 曲面屏 | Samsung S23 Ultra / Edge 系列 | 边缘内容不被裁切 |

### 2. 模拟器补充配置

使用 Android Studio 模拟器覆盖更多场景：

| 模拟器配置 | 屏幕宽度 | 用途 |
|------------|----------|------|
| 3.7" FWCGA | 360dp | 最小屏幕验证 |
| Pixel 7 | 412dp | 标准手机验证 |
| 6.7" Large Phone | 480dp | 大屏手机验证 |
| 7" Tablet | 600dp | 小折叠屏/平板验证 |
| 10" Tablet | 840dp+ | 大平板验证 |
| Foldable | 折叠/展开两种状态 | 折叠屏动态切换验证 |

### 3. 关键测试场景

#### 屏幕适配测试
- [ ] **App 启动测试**：在刘海屏、挖孔屏、直屏设备上正确启动，无布局异常
- [ ] **内容遮挡测试**：所有页面的内容不被刘海、挖孔、水滴区域遮挡
- [ ] **导航栏测试**：导航栏（虚拟按键/手势导航）不遮挡 UI 内容
- [ ] **手势导航测试**：手势导航模式下，底部内容不被手势条遮挡
- [ ] **曲面边缘测试**：曲面屏设备上，左右边缘内容不被裁切、可正常点击
- [ ] **折叠屏展开测试**：折叠屏展开后（600dp+），布局正确切换为平板模式
- [ ] **屏幕旋转测试**：横竖屏切换时布局正确重排（如支持横屏）

#### 尺寸适配测试
- [ ] **最小宽度 360dp**：主页所有内容可见、可操作，无溢出
- [ ] **标准宽度 412dp**：布局标准、美观
- [ ] **大屏宽度 480dp**：布局合理、不松散
- [ ] **折叠屏宽度 600dp**：响应式布局正确切换
- [ ] **平板宽度 840dp+**：平板优化布局生效

#### 通知功能测试
- [ ] **Android 13+ 权限请求**：首次启动时 `POST_NOTIFICATIONS` 权限请求弹窗正常
- [ ] **小米 MIUI 通知**：
  - 权限请求弹窗正常显示
  - 引导弹窗可跳转至 MIUI 通知设置页
  - 开启后通知正常送达
- [ ] **vivo OriginOS 通知**：
  - 权限请求弹窗正常显示
  - 引导弹窗可跳转至 OriginOS 通知设置页
  - 开启后通知正常送达
- [ ] **OPPO ColorOS 通知**：
  - 权限请求弹窗正常显示
  - 引导弹窗可跳转至 ColorOS 通知设置页
  - 开启后通知正常送达
- [ ] **华为 HarmonyOS 通知**：基本通知功能正常（HMS Push Kit 后续版本）

#### 后台保活测试
- [ ] **小米 MIUI 后台保活**：压缩任务进行中，切换到其他应用，返回后任务仍在进行
- [ ] **vivo OriginOS 后台保活**：同上
- [ ] **OPPO ColorOS 后台保活**：同上
- [ ] **华为 HarmonyOS 后台保活**：同上
- [ ] **前台服务通知**：压缩进行中，通知栏显示进度通知，用户可感知

#### 文件访问测试
- [ ] **SAF 文件选择器**：在所有测试设备上可正常打开、选择图片
- [ ] **文件保存**：压缩后文件正确保存到 `/Pictures/PicSivo/` 目录
- [ ] **文件 URI 访问**：压缩结果文件可通过 URI 正常打开、分享

### 4. 测试执行流程

1. **开发阶段**：使用模拟器覆盖主要尺寸（360dp、412dp、600dp、840dp）
2. **集成测试**：在 5 台真机上执行完整测试用例
3. **回归测试**：每次大版本更新后，重新执行关键测试场景
4. **发布前验证**：在目标品牌真机上完成兼容性测试清单（M7 清单）

### 5. 测试报告要求

每次测试完成后，需记录：
- 测试设备型号、系统版本
- 测试日期
- 测试结果（通过/失败）
- 失败项的详细描述和截图
- 修复状态

---

## 技术参考

### slimdeer API 签名

```rust
// PNG 压缩
pub fn compress(input: &[u8], settings: &Settings) -> Result<Vec<u8>, Error>

// JPEG 压缩（需要 feature = "jpeg"）
pub fn compress_jpeg(input: &[u8], settings: &Settings) -> Result<CompressedJpeg, Error>

// WebP 转换（需要 feature = "webp"）
pub fn compress_webp(input: &[u8], settings: &Settings) -> Result<CompressedWebp, Error>

// AVIF 转换（需要 feature = "avif"）
pub fn compress_avif(input: &[u8], settings: &Settings) -> Result<CompressedAvif, Error>
```

### JNI 函数命名规范

```
Java_<package>_<class>_<method>

示例:
Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressPng
Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressJpeg
Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToWebp
Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToAvif
Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_getVersion
```

### Gradle 配置片段

```kotlin
// app/build.gradle.kts
android {
    namespace = "com.wlsjr.picsivo.app"
    compileSdk = 34
    
    defaultConfig {
        applicationId = "com.wlsjr.picsivo.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }
    
    buildFeatures {
        compose = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}
```

### 色彩 Token 参考（与 prototype.html 完全一致）

| Token | 色值 | 用途 |
|-------|------|------|
| AppBackground | #F8F9FB | 页面底色 |
| CardSurface | #FFFFFF | 卡片背景 |
| Primary | #0EA5E9 | 主色（Sky Blue 500）|
| PrimaryLight | #E0F2FE | 主色浅 |
| PrimaryDark | #0284C7 | 主色深 |
| Success | #10B981 | 成功 |
| SuccessLight | #D1FAE5 | 成功浅 |
| TextPrimary | #1E293B | 主文字 |
| TextSecondary | #64748B | 次文字 |
| TextTertiary | #94A3B8 | 辅助文字 |
| Border | #E2E8F0 | 边框 |
| BorderLight | #F1F5F9 | 浅边框 |
| Error | #EF4444 | 错误 |
| Disabled | #E2E8F0 | 禁用背景 |
| DisabledText | #94A3B8 | 禁用文字 |

---

**文档结束**  
*开发者：小张-苦力码农*  
*日期：2026-12-11*
