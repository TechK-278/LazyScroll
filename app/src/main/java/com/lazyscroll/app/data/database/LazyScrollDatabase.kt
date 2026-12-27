package com.lazyscroll.app.data.database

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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Anonymous global aggregated daily usage row (NO package names, NO video IDs,
 * NO per-event timestamps, NO screen contents, NO raw key events).
 */
@Entity(tableName = "daily_global_usage")
data class DailyGlobalUsageEntity(
    @PrimaryKey val dateKey: String,
    val swipeUpCount: Int = 0,
    val swipeDownCount: Int = 0,
    val activeDurationSec: Long = 0L
)

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM daily_global_usage ORDER BY dateKey ASC")
    fun observeAll(): Flow<List<DailyGlobalUsageEntity>>

    @Query("SELECT * FROM daily_global_usage WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getRow(dateKey: String): DailyGlobalUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyGlobalUsageEntity)

    @Query("DELETE FROM daily_global_usage WHERE dateKey < :cutoffDateKey")
    suspend fun deleteOlderThan(cutoffDateKey: String): Int

    @Query("DELETE FROM daily_global_usage")
    suspend fun clearAll()
}

@Database(
    entities = [DailyGlobalUsageEntity::class],
    version = 2,
    exportSchema = true
)
abstract class LazyScrollDatabase : RoomDatabase() {
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        /**
         * Safe v1 -> v2 migration:
         * Aggregates any legacy per-application rows into anonymous daily global totals
         * and permanently drops the old `daily_app_usage` table (removing `packageName`).
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_global_usage` (
                        `dateKey` TEXT NOT NULL,
                        `swipeUpCount` INTEGER NOT NULL,
                        `swipeDownCount` INTEGER NOT NULL,
                        `activeDurationSec` INTEGER NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `daily_global_usage` (`dateKey`, `swipeUpCount`, `swipeDownCount`, `activeDurationSec`)
                    SELECT `dateKey`, SUM(`swipeUpCount`), SUM(`swipeDownCount`), SUM(`activeDurationSec`)
                    FROM `daily_app_usage`
                    GROUP BY `dateKey`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS `daily_app_usage`")
            }
        }

        @Volatile
        private var instance: LazyScrollDatabase? = null

        fun getInstance(context: Context): LazyScrollDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LazyScrollDatabase::class.java,
                    "lazyscroll_analytics.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
