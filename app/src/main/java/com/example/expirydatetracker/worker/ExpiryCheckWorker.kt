package com.example.expirydatetracker.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.expirydatetracker.R
import com.example.expirydatetracker.data.local.ProductDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

@HiltWorker
class ExpiryCheckWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val productDao: ProductDao
): CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        val products = productDao.getFreshProducts()

        var expired = 0
        var expiringSoon = 0
        var fresh = 0

        products.forEach {
            if(it.expiryDate != null && !it.expiryDate.isAfter(today)) expired++
            else if(it.expiryDate != null && it.expiryDate.isAfter(today) &&
                !it.expiryDate.isAfter(today.plusDays(3))
            ) expiringSoon++
            else if(it.expiryDate == null || it.expiryDate.isAfter(today.plusDays(3))) fresh++
        }

        sendNotification(fresh, expiringSoon, expired)

        return Result.success()
    }

    private fun sendNotification(freshCount: Int, soonCount: Int, expiredCount: Int) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Expiry alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val summary = buildString {
            append("\uD83D\uDFE2 $freshCount  ")
            append("\uD83D\uDFE1 $soonCount  ")
            append("\uD83D\uDD34 $expiredCount")
        }

        val style = NotificationCompat.InboxStyle()
            .addLine("\uD83D\uDFE2 Свежие: $freshCount")
            .addLine("\uD83D\uDFE1 Скоро истечёт: $soonCount")
            .addLine("\uD83D\uDD34 Просроченные: $expiredCount")
            .addLine("Всего: ${freshCount + soonCount + expiredCount}")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Проверка годности")
            .setContentText(summary)
            .setStyle(style)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "expiry_alerts"
        const val NOTIFICATION_ID = 1001
    }
}
