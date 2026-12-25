
package com.example.medicinereminder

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
import android.media.AudioAttributes
import android.net.Uri

object MedicineNotification {

    private const val CHANNEL_ID = "medicine_reminders_sound_v2"
    fun createChannel(context: Context): String {
        val tone = AlarmToneManager.getSelectedTone(context)
        val channelId = "medicine_reminders_v3_${tone.id}"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = Uri.parse(
                "android.resource://${context.packageName}/${tone.resourceId}"
            )

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                channelId,
                "Medicine Reminders - ${tone.name}",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Dosewell medicine reminder alerts"
                setSound(soundUri, audioAttributes)
                enableVibration(true)
            }

            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        return channelId
    }

    fun showNotification(
        context: Context,
        medicineName: String,
        dosage: String,
        notificationId: Int,
        medicineId: Int = notificationId,
        reminderTime: String = "8:00 PM",
        snoozeMinutes: Int = 10
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val channelId = createChannel(context)

        val intent = Intent(
            context,
            ReminderActivity::class.java
        ).apply {
            putExtra("medicineId", medicineId)
            putExtra("medicineName", medicineName)
            putExtra("dosage", dosage)
            putExtra("reminderTime", reminderTime)
            putExtra("snoozeMinutes", snoozeMinutes)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            channelId
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time to take your medicine")
            .setContentText("$medicineName — $dosage")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val saved = manager.getNotificationChannel(channelId)
            val audio = context.getSystemService(android.media.AudioManager::class.java)

            android.util.Log.d(
                "ToneCheck",
                "id=$channelId " +
                        "importance=${saved?.importance} " +
                        "sound=${saved?.sound} " +
                        "usage=${saved?.audioAttributes?.usage} " +
                        "alarmVol=${audio.getStreamVolume(android.media.AudioManager.STREAM_ALARM)} " +
                        "dnd=${manager.currentInterruptionFilter}"
            )
        }
        NotificationManagerCompat.from(context)

            .notify(notificationId, notification)
    }

}
