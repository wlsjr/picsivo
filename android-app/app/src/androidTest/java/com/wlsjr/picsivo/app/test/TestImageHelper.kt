package com.wlsjr.picsivo.app.test

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import java.io.File
import java.io.FileOutputStream

/**
 * 生成三张可区分的测试图片（纯颜色 + 标签文字），仅用于测试。
 */
object TestImageHelper {

    data class TestImage(
        val label: String,
        val color: Int,
        val file: File
    )

    fun createThreeTestImages(context: Context): List<TestImage> {
        val dir = File(context.cacheDir, "test_images").also { it.mkdirs() }
        // 清理旧文件
        dir.listFiles()?.forEach { it.delete() }

        val images = listOf(
            TestImage("RED_IMG_001", Color.RED, File(dir, "test_red.png")),
            TestImage("GREEN_IMG_002", Color.GREEN, File(dir, "test_green.png")),
            TestImage("BLUE_IMG_003", Color.BLUE, File(dir, "test_blue.png"))
        )

        for (img in images) {
            generateLabeledBitmap(img.label, img.color).let { bitmap ->
                FileOutputStream(img.file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
                }
                bitmap.recycle()
            }
        }
        return images
    }

    private fun generateLabeledBitmap(label: String, bgColor: Int): Bitmap {
        val width = 200
        val height = 200
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgColor)
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(label, width / 2f, height / 2f, paint)
        return bitmap
    }

    fun cleanup(context: Context) {
        val dir = File(context.cacheDir, "test_images")
        if (dir.exists()) dir.deleteRecursively()
    }
}
