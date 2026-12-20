
package com.example.lab1.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.lab1.notifications.NotificationHelper
import kotlinx.coroutines.delay

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Імітація завантаження оновлень
            delay(3000)

            // Після завершення роботи показуємо сповіщення
            NotificationHelper.showNotification(
                context = applicationContext,
                title = "Оновлення!",
                message = "Фонова перевірка завершена успішно."
            )

            Result.success()

        } catch (e: Exception) {
            Result.failure()
        }
    }
}
