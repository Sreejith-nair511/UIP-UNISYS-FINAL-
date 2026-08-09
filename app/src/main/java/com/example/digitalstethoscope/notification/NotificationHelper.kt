package com.example.digitalstethoscope.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.digitalstethoscope.MainActivity
import com.example.digitalstethoscope.R

object NotificationHelper {

    const val CHANNEL_ALERTS = "ds_alerts"
    const val CHANNEL_MQTT   = "ds_mqtt"
    const val CHANNEL_INFO   = "ds_info"

    private var notifId = 1000

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            nm.createNotificationChannel(NotificationChannel(
                CHANNEL_ALERTS,
                context.getString(R.string.channel_alerts_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_alerts_desc)
                enableVibration(true)
                enableLights(true)
                lightColor = android.graphics.Color.RED
            })

            nm.createNotificationChannel(NotificationChannel(
                CHANNEL_MQTT,
                context.getString(R.string.channel_mqtt_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_mqtt_desc)
            })

            nm.createNotificationChannel(NotificationChannel(
                CHANNEL_INFO,
                "System Info",
                NotificationManager.IMPORTANCE_LOW
            ))
        }
    }

    fun sendLeakAlert(context: Context, zone: String, severity: String, confidence: Double) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isCritical = severity == "MAJOR_LEAK" || severity == "CRITICAL"
        val title = if (isCritical) "🚨 Critical Leak Detected" else "⚠️ Leak Alert — $zone"
        val body  = "Zone: $zone | Severity: $severity | AI Confidence: ${String.format("%.1f", confidence)}%"

        val notif = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isCritical) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setColor(if (isCritical) android.graphics.Color.RED else android.graphics.Color.parseColor("#FBBF24"))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId++, notif)
        } catch (_: SecurityException) { /* POST_NOTIFICATIONS not granted */ }
    }

    fun sendMqttStatus(context: Context, connected: Boolean, broker: String) {
        val notif = NotificationCompat.Builder(context, CHANNEL_MQTT)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (connected) "MQTT Connected" else "MQTT Disconnected")
            .setContentText(if (connected) "Syncing with $broker" else "Attempting reconnect to $broker")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId++, notif)
        } catch (_: SecurityException) {}
    }

    fun sendEmergencyBroadcast(context: Context, zone: String, confidence: Double) {
        val intent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🚨 EMERGENCY — Infrastructure Failure")
            .setContentText("Zone $zone | AI Confidence ${String.format("%.1f", confidence)}% | Emergency protocol active")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Critical infrastructure emergency detected in $zone.\nAI confidence: ${String.format("%.1f", confidence)}%\nEmergency response protocol activated.\nField teams have been notified."))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(pi)
            .setAutoCancel(false)
            .setOngoing(true)
            .setColor(android.graphics.Color.RED)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(9999, notif)
        } catch (_: SecurityException) {}
    }

    fun cancelEmergency(context: Context) {
        NotificationManagerCompat.from(context).cancel(9999)
    }
}
