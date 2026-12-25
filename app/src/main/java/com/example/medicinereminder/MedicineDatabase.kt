
package com.example.medicinereminder
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [
        MedicineEntity::class,
        DailyDoseEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MedicineDatabase : RoomDatabase() {

    abstract fun medicineDao(): MedicineDao
    abstract fun dailyDoseDao(): DailyDoseDao
    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(  """
            CREATE TABLE IF NOT EXISTS daily_doses (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                medicineId INTEGER NOT NULL,
                date TEXT NOT NULL,
                takenAt INTEGER NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_daily_doses_medicineId_date
            ON daily_doses (medicineId, date)
            """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE medicines ADD COLUMN snoozeMinutes INTEGER NOT NULL DEFAULT 10"
                )
            }
        }
        @Volatile

        private var INSTANCE: MedicineDatabase? = null

        fun getDatabase(context: Context): MedicineDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedicineDatabase::class.java,
                    "medicine_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    ).build()

                INSTANCE = instance
                instance


            }
        }
    }
}
