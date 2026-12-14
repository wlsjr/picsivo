package com.wlsjr.picsivo.app.compress

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.wlsjr.picsivo.app.BuildConfig

internal object DetailDebug {
    // Same fields available before saving and after Room reconstruction.
    fun id(name: String, input: Long, output: Long) =
        if (BuildConfig.DEBUG) "${name.hashCode().toUInt().toString(16)}-$input-$output" else ""

    private fun key(r: CompressionResult) = id(r.inputFileName, r.inputSize.toLong(), r.outputSize.toLong())

    fun safe(uri: Uri?) = uri?.let {
        "${it.scheme}://${it.host ?: "-"}/…#${it.hashCode().toUInt().toString(16)}"
    }

    fun size(bitmap: Bitmap?) = bitmap?.let { "${it.width}x${it.height}" } ?: "null"

    inline fun log(id: String, message: () -> String) {
        if (BuildConfig.DEBUG) Log.d("DetailDebug", "[$id] ${message()}")
    }

    inline fun trace(r: CompressionResult, message: () -> String) {
        if (BuildConfig.DEBUG) log(key(r), message)
    }

    fun result(stage: String, r: CompressionResult) = trace(r) {
        val b = r.outputBytes
        val head = b.take(12).joinToString("") { "%02x".format(it) }
        val brand = if (b.size >= 12 && String(b, 4, 4, Charsets.US_ASCII) == "ftyp")
            String(b, 8, 4, Charsets.US_ASCII).filter { it.isLetterOrDigit() } else "-"
        "$stage input=${safe(r.inputUri)} output=${safe(r.outputUri)} bytes=${b.size} head=$head ftyp=$brand"
    }

    fun failure(r: CompressionResult, stage: String, e: Throwable) {
        if (BuildConfig.DEBUG) error(key(r), stage, e)
    }

    fun error(id: String, stage: String, e: Throwable) {
        // Provider exception messages can include paths and document IDs.
        if (BuildConfig.DEBUG) generateSequence(e) { it.cause }.take(6).forEach {
            Log.e("DetailDebug", "[$id] $stage ${it.javaClass.name}\n" + it.stackTrace.joinToString("\n"))
        }
    }
}
