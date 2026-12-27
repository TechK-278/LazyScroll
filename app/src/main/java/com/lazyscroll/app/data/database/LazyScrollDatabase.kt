package com.lazyscroll.app.data.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Aggregated daily usage row per application.
 * Never stores screen content, captions, URLs, or raw key events.
 */
@Entity(
    tableName = "daily_app_usage",
    primaryKeys = ["dateKey", "packageName"]
)
data class DailyAppUsageEntity(
    val dateKey: String,
    val packageName: String,
    val swipeUpCount: Int = 0,
    val swipeDownCount: Int = 0,
    val activeDurationSec: Long = 0L
)

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM daily_app_usage ORDER BY dateKey ASC")
    fun observeAll(): Flow<List<DailyAppUsageEntity>>

    @Query("SELECT * FROM daily_app_usage WHERE dateKey = :dateKey AND packageName = :packageName LIMIT 1")
    suspend fun getRow(dateKey: String, packageName: String): DailyAppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyAppUsageEntity)

    @Query("DELETE FROM daily_app_usage WHERE dateKey < :cutoffDateKey")
    suspend fun deleteOlderThan(cutoffDateKey: String): Int

    @Query("DELETE FROM daily_app_usage")
    suspend fun clearAll()
}

@Database(
    entities = [DailyAppUsageEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LazyScrollDatabase : RoomDatabase() {
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        @Volatile
        private var instance: LazyScrollDatabase? = null

        fun getInstance(context: Context): LazyScrollDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LazyScrollDatabase::class.java,
                    "lazyscroll_analytics.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
