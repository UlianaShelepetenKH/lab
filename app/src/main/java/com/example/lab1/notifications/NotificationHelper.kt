
package com.example.lab1.notifications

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
import com.example.lab1.MainActivity
import com.example.lab1.R

object NotificationHelper {

    private const val CHANNEL_ID = "sync_channel"
    private const val CHANNEL_NAME = "Фонові оновлення"
    private const val NOTIFICATION_ID = 1001

    // Створення каналу сповіщень
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Сповіщення про завершення фонової синхронізації"
            }

            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    // Відправлення сповіщення
    fun showNotification(
        context: Context,
        title: String,
        message: String
    ) {
        createNotificationChannel(context)

        // Перевірка дозволу на Android 13+
        if (
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) &&
            (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED)
        ) {
            android.util.Log.e(
                "MyNotification",
                "Немає дозволу POST_NOTIFICATIONS"
            )
            return
        }

        val manager = NotificationManagerCompat.from(context)

        if (!manager.areNotificationsEnabled()) {
            android.util.Log.e(
                "MyNotification",
                "Сповіщення вимкнені в налаштуваннях"
            )
            return
        }

        // Дія при натисканні на сповіщення
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Створення сповіщення
        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            manager.notify(NOTIFICATION_ID, notification)

            android.util.Log.d(
                "MyNotification",
                "Сповіщення відправлено"
            )
        } catch (e: Exception) {
            android.util.Log.e(
                "MyNotification",
                "Помилка відправлення сповіщення",
                e
            )
        }
    }
}

