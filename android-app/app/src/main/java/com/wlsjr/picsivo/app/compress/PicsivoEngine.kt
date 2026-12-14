package com.wlsjr.picsivo.app.compress

/**
 * JNI 封装类 — 调用 slimdeer Rust 引擎
 */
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
