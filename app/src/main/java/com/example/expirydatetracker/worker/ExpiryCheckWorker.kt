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
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val summary = context.getString(
            R.string.notif_summary, freshCount, soonCount, expiredCount
        )

        val style = NotificationCompat.InboxStyle()
            .addLine(context.getString(R.string.notif_line_fresh, freshCount))
            .addLine(context.getString(R.string.notif_line_expiring, soonCount))
            .addLine(context.getString(R.string.notif_line_expired, expiredCount))
            .addLine(context.getString(R.string.notif_line_total, freshCount + soonCount + expiredCount))

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.notif_title))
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
