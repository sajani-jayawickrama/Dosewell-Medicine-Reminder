package com.example.medicinereminder

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_doses",
    indices = [
        Index(
            value = ["medicineId", "date"],
            unique = true
        )
    ]
)
data class DailyDoseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val medicineId: Int,
    val date: String,
    val takenAt: Long = System.currentTimeMillis()
)