// picsivo-bridge — Android JNI bridge for slimdeer
// M1: JNI 导出函数实现

use jni::sys::{jbyteArray, jstring, jclass};
use jni::{JNIEnv, objects::JByteArray};

use slimdeer::{compress, compress_jpeg, compress_webp, compress_avif, Settings};

// ─────────────────────────────────────────────
// 辅助函数
// ─────────────────────────────────────────────

/// 从 &[u8] 创建 Java byte[]，出错时抛 RuntimeException
fn bytes_to_jni(env: &mut JNIEnv, data: &[u8]) -> jbyteArray {
    match env.byte_array_from_slice(data) {
        Ok(arr) => arr.as_raw(),
        Err(e) => {
            let _ = env.throw_new(
                "java/lang/RuntimeException",
                format!("Failed to create byte array: {}", e),
            );
            std::ptr::null_mut()
        }
    }
}

/// 将 Rust Error 转为 Java RuntimeException 并返回 null
fn throw_error(env: &mut JNIEnv, op: &str, e: Box<dyn std::error::Error>) -> jbyteArray {
    let _ = env.throw_new(
        "java/lang/RuntimeException",
        format!("{} failed: {}", op, e),
    );
    std::ptr::null_mut()
}

/// 从 Java byte[] 读取 Vec<u8>
fn jni_to_bytes(env: &mut JNIEnv, input: jbyteArray) -> Result<Vec<u8>, String> {
    let arr = unsafe { JByteArray::from_raw(input) };
    env.convert_byte_array(arr)
        .map_err(|e| format!("Failed to read input bytes: {}", e))
}

// ─────────────────────────────────────────────
// JNI 导出函数
// ─────────────────────────────────────────────

/// PNG 压缩（自动最优质量）
/// 输入: Java byte[] (PNG 文件字节)
/// 输出: Java byte[] (压缩后的 PNG 文件字节)
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressPng(
    mut env: JNIEnv,
    _cls: jclass,
    input: jbyteArray,
) -> jbyteArray {
    let input_bytes = match jni_to_bytes(&mut env, input) {
        Ok(b) => b,
        Err(msg) => {
            let _ = env.throw_new("java/lang/RuntimeException", &msg);
            return std::ptr::null_mut();
        }
    };

    let settings = Settings::default();
    match compress(&input_bytes, &settings) {
        Ok(output) => bytes_to_jni(&mut env, &output.png),
        Err(e) => throw_error(&mut env, "PNG compression", e),
    }
}

/// JPEG 压缩
/// 输入: Java byte[] (JPEG 文件字节)
/// 输出: Java byte[] (压缩后的 JPEG 文件字节)
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressJpeg(
    mut env: JNIEnv,
    _cls: jclass,
    input: jbyteArray,
) -> jbyteArray {
    let input_bytes = match jni_to_bytes(&mut env, input) {
        Ok(b) => b,
        Err(msg) => {
            let _ = env.throw_new("java/lang/RuntimeException", &msg);
            return std::ptr::null_mut();
        }
    };

    let settings = Settings::default();
    match compress_jpeg(&input_bytes, &settings) {
        Ok(output) => bytes_to_jni(&mut env, &output.jpeg),
        Err(e) => throw_error(&mut env, "JPEG compression", e),
    }
}

/// WebP 转换
/// 输入: Java byte[] (PNG 或 JPEG 文件字节)
/// 输出: Java byte[] (WebP 文件字节)
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToWebp(
    mut env: JNIEnv,
    _cls: jclass,
    input: jbyteArray,
) -> jbyteArray {
    let input_bytes = match jni_to_bytes(&mut env, input) {
        Ok(b) => b,
        Err(msg) => {
            let _ = env.throw_new("java/lang/RuntimeException", &msg);
            return std::ptr::null_mut();
        }
    };

    let settings = Settings::default();
    match compress_webp(&input_bytes, &settings) {
        Ok(output) => bytes_to_jni(&mut env, &output.webp),
        Err(e) => throw_error(&mut env, "WebP conversion", e),
    }
}

/// AVIF 转换
/// 输入: Java byte[] (PNG 或 JPEG 文件字节)
/// 输出: Java byte[] (AVIF 文件字节)
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_compressToAvif(
    mut env: JNIEnv,
    _cls: jclass,
    input: jbyteArray,
) -> jbyteArray {
    let input_bytes = match jni_to_bytes(&mut env, input) {
        Ok(b) => b,
        Err(msg) => {
            let _ = env.throw_new("java/lang/RuntimeException", &msg);
            return std::ptr::null_mut();
        }
    };

    let settings = Settings::default();
    match compress_avif(&input_bytes, &settings) {
        Ok(output) => bytes_to_jni(&mut env, &output.avif),
        Err(e) => throw_error(&mut env, "AVIF conversion", e),
    }
}

/// 获取引擎版本号
/// 输出: Java String
#[no_mangle]
pub extern "C" fn Java_com_wlsjr_picsivo_app_compress_PicsivoEngine_getVersion(
    mut env: JNIEnv,
    _cls: jclass,
) -> jstring {
    let version = "slimdeer 0.3.1 + picsivo-bridge 0.1.0";
    match env.new_string(version) {
        Ok(s) => s.into_raw(),
        Err(e) => {
            let _ = env.throw_new(
                "java/lang/RuntimeException",
                format!("Failed to create version string: {}", e),
            );
            std::ptr::null_mut()
        }
    }
}
