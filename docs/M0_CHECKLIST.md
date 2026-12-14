# M0 环境搭建 — 执行清单

> **状态**: ⬜ 未开始  
> **开发者**: 小张-苦力码农  
> **预估工期**: 2-3 天

---

## 一、磁盘空间规划（全部装 D 盘）

| 工具 | 目标路径 | 预估空间 |
|------|----------|:--------:|
| Android Studio | `D:\Android\Android Studio\` | ~5 GB |
| Android SDK | `D:\Android\Sdk\` | ~5-8 GB |
| Android NDK | `D:\Android\Sdk\ndk\26.1.10909125\` | ~3-4 GB |
| Rust 工具链 | `D:\.rustup\` + `D:\.cargo\` | ~2-3 GB |
| Gradle 缓存 | `D:\.gradle\` | ~5-10 GB |
| **合计** | | **~20-30 GB** |

---

## 二、安装步骤（按顺序执行）

### Step 1: 安装 Rust 到 D 盘

```powershell
# 1. 下载 rustup-init.exe
#    https://static.rust-lang.org/rustup/dist/x86_64-pc-windows-msvc/rustup-init.exe

# 2. 安装前设置环境变量（让 Rust 装到 D 盘）
$env:RUSTUP_HOME = "D:\.rustup"
$env:CARGO_HOME = "D:\.cargo"

# 3. 运行 rustup-init.exe（默认选项即可）
.\rustup-init.exe

# 4. 验证安装
rustc --version   # 应输出 rustc 1.x.x
cargo --version   # 应输出 cargo 1.x.x

# 5. 安装 Android 目标架构
rustup target add aarch64-linux-android
rustup target add armv7-linux-androideabi
rustup target add x86_64-linux-android

# 6. 验证 targets
rustup target list --installed
# 应包含: aarch64-linux-android, armv7-linux-androideabi, x86_64-linux-android
```

**⚠️ 注意**: 安装完成后，将以下环境变量添加到**系统环境变量**（控制面板 → 系统 → 高级系统设置 → 环境变量）：
```
RUSTUP_HOME = D:\.rustup
CARGO_HOME  = D:\.cargo
```
然后将 `D:\.cargo\bin` 添加到系统 `PATH`。

---

### Step 2: 安装 Android Studio 到 D 盘

1. 下载 Android Studio: https://developer.android.com/studio
2. 安装时选择自定义路径: `D:\Android\Android Studio\`
3. 首次启动时，SDK 安装路径选择: `D:\Android\Sdk\`

---

### Step 3: 安装 NDK 和 SDK 组件

打开 Android Studio → Tools → SDK Manager:

**SDK Platforms 标签:**
- [x] Android 14 (API 34) — compileSdk
- [x] Android 7.0 (API 24) — minSdk（确认勾选）

**SDK Tools 标签:**
- [x] Android SDK Build-Tools（最新版）
- [x] Android SDK Command-line Tools（最新版）
- [x] NDK (Side by side) — 版本 26.1.10909125
- [x] CMake（NDK 需要）
- [x] Android SDK Platform-Tools

安装完成后验证路径:
```
D:\Android\Sdk\ndk\26.1.10909125\
```

---

### Step 4: 配置系统环境变量

在系统环境变量中添加（控制面板 → 系统 → 高级系统设置 → 环境变量 → 系统变量）：

| 变量名 | 值 |
|--------|-----|
| `ANDROID_HOME` | `D:\Android\Sdk` |
| `ANDROID_NDK_HOME` | `D:\Android\Sdk\ndk\26.1.10909125` |
| `GRADLE_USER_HOME` | `D:\.gradle` |

将以下路径添加到 `PATH`:
```
D:\.cargo\bin
D:\Android\Sdk\platform-tools
D:\Android\Sdk\cmdline-tools\latest\bin
```

---

### Step 5: 安装 cargo-ndk

```powershell
cargo install cargo-ndk
```

验证:
```powershell
cargo ndk --version
```

---

### Step 6: 验证 slimdeer 交叉编译

```powershell
cd D:\orca\workspaces\image_zip_app\dev\slimdeer

# 编译 arm64-v8a 目标
cargo ndk -t arm64-v8a build --release

# 验证输出
ls target\aarch64-linux-android\release\
# 应看到 libslimdeer.so（或 slimdeer.exe 如果是 binary target）
```

**预期结果**: 编译成功，无报错。

**可能的问题**:
- libaom 编译时间长（5-15 分钟）— 正常，耐心等待
- 如果 libaom ARM64 NEON 编译失败，尝试去掉 avif feature:
  ```
  cargo ndk -t arm64-v8a build --release --no-default-features --features "parallel,oxipng,webp,jpeg"
  ```

---

### Step 7: 创建 picsivo-bridge 骨架

```powershell
cd D:\orca\workspaces\image_zip_app\dev
mkdir picsivo-bridge
cd picsivo-bridge
```

创建 `Cargo.toml`:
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

创建 `src/lib.rs`（占位，M1 阶段再填充）:
```rust
// picsivo-bridge — Android JNI bridge for slimdeer
// M0: 占位文件，M1 阶段实现具体 JNI 函数

#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_getVersion(
    mut env: jni::JNIEnv,
    _cls: jni::JClass,
) -> jni::sys::jstring {
    env.new_string("slimdeer 0.3.1 + picsivo-bridge 0.1.0")
        .expect("Failed to create version string")
        .into_raw()
}
```

验证编译:
```powershell
cargo ndk -t arm64-v8a build --release
```

---

## 三、M0 验收标准

- [ ] `rustc --version` 输出版本号
- [ ] `cargo --version` 输出版本号
- [ ] `rustup target list --installed` 包含 3 个 Android targets
- [ ] `cargo ndk --version` 输出版本号
- [ ] `D:\Android\Sdk\ndk\26.1.10909125\` 目录存在
- [ ] `D:\Android\Sdk\` 包含 platform-tools, build-tools, platforms
- [ ] `cargo ndk -t arm64-v8a build --release` 在 slimdeer 目录编译成功
- [ ] `cargo ndk -t arm64-v8a build --release` 在 picsivo-bridge 目录编译成功
- [ ] `picsivo-bridge/target/aarch64-linux-android/release/libpicsivo_bridge.so` 文件存在
- [ ] 所有工具路径在 D 盘（Rust、Android SDK、Gradle 缓存）

---

## 四、环境信息模板

安装完成后，填写以下信息用于后续模块参考：

```
Rust 版本:     rustc _________ / cargo _________
NDK 版本:      _________
SDK compileSdk: _________
SDK minSdk:    _________
JDK 版本:      _________
Gradle 版本:   _________
```

---

**M0 完成后**: 更新 DEV_PLAN.md 顶部进度表，将 M0 状态改为 ✅，填写完成日期。
