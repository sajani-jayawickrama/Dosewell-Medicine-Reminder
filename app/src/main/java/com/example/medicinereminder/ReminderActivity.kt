
package com.example.medicinereminder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import android.os.Build
import android.view.WindowManager

class ReminderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val medicineId = intent.getIntExtra("medicineId", -1)

        val medicineName = intent.getStringExtra("medicineName")
            ?: "Your medicine"

        val reminderTime = intent.getStringExtra("reminderTime")
            ?: "08:00"

        val dosage = intent.getStringExtra("dosage")
            ?: "Please follow your prescribed dosage"

        val snoozeMinutes = intent.getIntExtra("snoozeMinutes", 10)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        setContent {
            MaterialTheme {
                Surface(color = Color(0xFF0D4146)) {
                    ReminderScreen(
                        medicineName = medicineName,
                        reminderTime = reminderTime,
                        dosage = dosage,
                        snoozeMinutes = snoozeMinutes,

                        onMarkTaken = {
                            // We will connect this to Room next.
                            finish()
                        },

                        onSnooze = {
                            if (medicineId != -1) {
                                MedicineAlarm.scheduleSnooze(
                                    context = applicationContext,
                                    medicineId = medicineId,
                                    medicineName = medicineName,
                                    dosage = dosage,
                                    snoozeMinutes = snoozeMinutes,
                                    reminderTime = reminderTime
                                )
                            }
                            finish()
                        },

                        onSkipDose = {
                            // We will connect this to dose history next.
                            finish()
                        }
                    )
                }
            }
        }
    }
}
