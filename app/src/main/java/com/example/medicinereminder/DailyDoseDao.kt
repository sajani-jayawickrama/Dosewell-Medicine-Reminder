package com.example.medicinereminder

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyDoseDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markTaken(dose: DailyDoseEntity): Long

    @Query(
        "SELECT medicineId FROM daily_doses WHERE date = :date"
    )
    fun getTakenMedicineIds(date: String): Flow<List<Int>>
}