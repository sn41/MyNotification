package kz.misal.mynotification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationHelper(private val context: Context) {
    private val CHANNEL_ID = "main_channel"
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Основной канал",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Для учебных уведомлений"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }


    fun sendNotification(message: String = "") {
        val intent = Intent(context, Activity2::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            // todo 2: Отправляем текст в активити
//            putExtra("EXTRA_MESSAGE", message)
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            //Обязательно для Android 12+
            // Используем FLAG_UPDATE_CURRENT, чтобы при новом уведомлении
            // данные в PendingIntent обновлялись
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Стандартная иконка
            .setContentTitle("Compose Оповещение")
            .setContentText("Это уведомление вызвано из Jetpack Compose!")
            // todo 2: Используем переданный текст в уведомлении
//            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(1, builder.build())
    }
}