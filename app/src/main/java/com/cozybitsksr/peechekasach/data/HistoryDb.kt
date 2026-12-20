package com.cozybitsksr.peechekasach.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val brand: String,
    val barcode: String?,
    val score: Int,
    val letter: String,
    val verdict: String,
    val formulaVersion: String,
    val topReasonHi: String,
    val topReasonEn: String,
    val sugarPer100g: Double?,
    val isEstimate: Boolean,
    val scannedAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY scannedAtMillis DESC LIMIT 100")
    fun observeAll(): Flow<List<ScanHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ScanHistoryEntity): Long

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()
}

@Database(entities = [ScanHistoryEntity::class], version = 1, exportSchema = false)
abstract class PeecheKaSachDatabase : RoomDatabase() {
    abstract fun historyDao(): ScanHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: PeecheKaSachDatabase? = null

        fun get(context: Context): PeecheKaSachDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PeecheKaSachDatabase::class.java,
                    "peeche_ka_sach.db",
                ).build().also { INSTANCE = it }
            }
    }
}
