
package com.example.lab1.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.lab1.worker.SyncWorker

@Composable
fun SyncWorkerButton() {

    val context = LocalContext.current

    // Створення одноразового фонового завдання
    fun startBackgroundWork() {
        val workRequest =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .build()

        WorkManager.getInstance(context)
            .enqueue(workRequest)
    }

    // Запит дозволу на сповіщення
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            // Завдання запускається незалежно від дозволу.
            // Якщо дозвіл відхилено, сповіщення не відобразиться.
            startBackgroundWork()
        }

    Button(
        onClick = {
            if (Build.VERSION.SDK_INT >= 33) {
                val permissionGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

                if (permissionGranted) {
                    startBackgroundWork()
                } else {
                    permissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                }
            } else {
                startBackgroundWork()
            }
        }
    ) {
        Text("Запустити фонову синхронізацію")
    }
}
