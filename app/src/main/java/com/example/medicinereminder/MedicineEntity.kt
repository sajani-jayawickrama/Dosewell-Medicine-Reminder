
package com.example.medicinereminder

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val dosage: String,

    @ColumnInfo(defaultValue = "'08:00'")
    val reminderTime: String = "08:00",

    @ColumnInfo(defaultValue = "10")
    val snoozeMinutes: Int = 10
)
