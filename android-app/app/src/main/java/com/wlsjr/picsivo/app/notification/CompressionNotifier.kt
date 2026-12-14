package com.wlsjr.picsivo.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.wlsjr.picsivo.app.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompressionNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID_COMPRESSION = "compression_result"
        const val CHANNEL_ID_SERVICE = "compression_service"
        const val NOTIFICATION_ID_RESULT = 1001
        const val NOTIFICATION_ID_SERVICE = 1002
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 压缩结果通知
            val resultChannel = NotificationChannel(
                CHANNEL_ID_COMPRESSION,
                "压缩任务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "压缩完成后的结果通知"
            }
            notificationManager.createNotificationChannel(resultChannel)

            // 前台服务通知
            val serviceChannel = NotificationChannel(
                CHANNEL_ID_SERVICE,
                "压缩服务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "压缩进行中的前台服务通知"
            }
            notificationManager.createNotificationChannel(serviceChannel)
        }
    }

    /**
     * 发送批量压缩完成通知
     */
    fun sendCompletionNotification(
        completedCount: Int,
        totalSavedBytes: Long
    ) {
        if (!hasNotificationPermission()) return

        val savedMB = String.format("%.1f", totalSavedBytes / (1024.0 * 1024.0))

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_COMPRESSION)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentTitle("压缩完成")
            .setContentText("已完成 $completedCount 张图片压缩，共节省 ${savedMB}MB")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_RESULT, notification)
    }

    /**
     * 检查是否有通知权限
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Android 12 及以下不需要运行时权限
        }
    }
}
