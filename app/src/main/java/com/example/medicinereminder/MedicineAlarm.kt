package com.example.medicinereminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object MedicineAlarm {

    fun schedule(
        context: Context,
        medicineId: Int,
        medicineName: String,
        dosage: String,
        time: String
    ) {
        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, MedicineAlarmReceiver::class.java).apply {
            putExtra("medicineName", medicineName)
            putExtra("dosage", dosage)
            putExtra("medicineId", medicineId)
            putExtra("reminderTime", time)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
    fun cancel(context: Context, medicineId: Int) {
        val intent = Intent(context, MedicineAlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }


    fun scheduleSnooze(
        context: Context,
        medicineId: Int,
        medicineName: String,
        dosage: String,
        snoozeMinutes: Int = 10,
        reminderTime: String? = null
    ) {
        val calendar = Calendar.getInstance().apply {
            add(Calendar.MINUTE, snoozeMinutes.coerceAtLeast(1))
        }

        val intent = Intent(
            context,
            MedicineAlarmReceiver::class.java
        ).apply {
            putExtra("medicineName", medicineName)
            putExtra("dosage", dosage)
            putExtra("medicineId", medicineId)
            putExtra("isSnooze", true)
            putExtra("snoozeMinutes", snoozeMinutes)
            putExtra("reminderTime", reminderTime)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId + 100000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

}