
package com.example.medicinereminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MedicineAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineName =
            intent.getStringExtra("medicineName") ?: "Your medicine"

        val dosage =
            intent.getStringExtra("dosage") ?: ""

        val medicineId =
            intent.getIntExtra("medicineId", 1)

        val reminderTime =
            intent.getStringExtra("reminderTime")

        val isSnooze =
            intent.getBooleanExtra("isSnooze", false)

        val snoozeMinutes =
            intent.getIntExtra("snoozeMinutes", 10)

        MedicineNotification.createChannel(context)

        MedicineNotification.showNotification(
            context = context,
            medicineName = medicineName,
            dosage = dosage,
            notificationId = if (isSnooze) {
                medicineId + 100000
            } else {
                medicineId
            },
            medicineId = medicineId,
            reminderTime = reminderTime ?: "8:00 PM",
            snoozeMinutes = snoozeMinutes
        )

        // Only normal reminders should repeat daily.
        if (!isSnooze && reminderTime != null) {
            MedicineAlarm.schedule(
                context = context,
                medicineId = medicineId,
                medicineName = medicineName,
                dosage = dosage,
                time = reminderTime
            )
        }
    }
}
