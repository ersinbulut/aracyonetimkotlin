package com.example.aracyonetim

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.aracyonetim.db.CarDatabaseHelper
import com.example.aracyonetim.model.Alert
import java.text.SimpleDateFormat
import java.util.*

class NotificationHelper(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "car_alerts"
        private const val CHANNEL_NAME = "Araç Uyarıları"
        private const val CHANNEL_DESC = "Araç sigorta, kasko ve muayene tarihi uyarıları"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun checkAndSendNotifications() {
        val dbHelper = CarDatabaseHelper(context)
        val alerts = getAlerts(dbHelper)

        if (alerts.isNotEmpty()) {
            sendNotification(alerts)
        }
    }

    private fun getAlerts(dbHelper: CarDatabaseHelper): List<Alert> {
        val alerts = mutableListOf<Alert>()
        val cars = dbHelper.getCars()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = Date()

        for (car in cars) {
            checkDate(car.id, car.plate, "Trafik Sigortası", car.trafficInsuranceDate,
                currentDate, dateFormat, alerts)
            checkDate(car.id, car.plate, "Kasko", car.kaskoDate,
                currentDate, dateFormat, alerts)
            checkDate(car.id, car.plate, "Muayene", car.trafficInspectionDate,
                currentDate, dateFormat, alerts)
            checkDate(car.id, car.plate, "MTV", car.mtvDate,
                currentDate, dateFormat, alerts)
        }

        return alerts
    }

    private fun checkDate(
        carId: Int,
        plate: String,
        type: String,
        dateString: String,
        currentDate: Date,
        dateFormat: SimpleDateFormat,
        alerts: MutableList<Alert>
    ) {
        if (dateString.isNotEmpty()) {
            try {
                val date = dateFormat.parse(dateString)
                if (date != null) {
                    val daysLeft = ((date.time - currentDate.time) / (24 * 60 * 60 * 1000)).toInt()
                    if (daysLeft in 0..7) { // Notify within 7 days
                        alerts.add(Alert(carId, plate, type, dateString, daysLeft))
                    }
                }
            } catch (e: Exception) {
                // Invalid date format
            }
        }
    }

    private fun sendNotification(alerts: List<Alert>) {
        val intent = Intent(context, AlertsActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (alerts.size == 1) {
            "Araç Uyarısı"
        } else {
            "${alerts.size} Araç Uyarısı"
        }

        val message = if (alerts.size == 1) {
            val alert = alerts[0]
            "${alert.plate} - ${alert.alertType} ${if (alert.daysLeft == 0) "bugün" else "${alert.daysLeft} gün içinde"} sona eriyor"
        } else {
            "Birden fazla aracınızın tarih uyarısı var"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.car)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
