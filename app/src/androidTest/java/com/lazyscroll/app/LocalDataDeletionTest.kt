package com.lazyscroll.app

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.DailyGlobalUsageEntity
import com.lazyscroll.app.data.database.LazyScrollDatabase
import com.lazyscroll.app.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

/**
 * Uses isolated in-memory Room & SQLite databases so real user analytics are NEVER touched.
 */
@RunWith(AndroidJUnit4::class)
class LocalDataDeletionTest {

    private lateinit var db: LazyScrollDatabase
    private lateinit var repo: AnalyticsRepository

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, LazyScrollDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = AnalyticsRepository(db.analyticsDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun roomDao_enforcesConsentRetentionAndClearAll() = runBlocking {
        // Opt-in enforcement
        repo.recordSwipe(isSwipeUp = true, analyticsEnabled = false)
        assertEquals(0, repo.summaryFlow.first().totalSwipes)

        // Retention enforcement
        val oldCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -40) }
        val oldKey = FormatUtils.todayDateKey(oldCal.timeInMillis)
        db.analyticsDao().upsert(DailyGlobalUsageEntity(oldKey, swipeUpCount = 9))
        repo.recordSwipe(isSwipeUp = true, analyticsEnabled = true)

        val afterPurge = repo.summaryFlow.first()
        assertEquals(1, afterPurge.totalSwipes)

        // Deletion enforcement
        repo.clearAll()
        assertTrue(repo.summaryFlow.first().dailySeries.isEmpty())
    }

    @Test
    fun migration1To2_aggregatesLegacyRowsAndDropsPackageNames() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null) // in-memory only
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE `daily_app_usage` (
                            `dateKey` TEXT NOT NULL,
                            `packageName` TEXT NOT NULL,
                            `swipeUpCount` INTEGER NOT NULL,
                            `swipeDownCount` INTEGER NOT NULL,
                            `activeDurationSec` INTEGER NOT NULL,
                            PRIMARY KEY(`dateKey`, `packageName`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL("INSERT INTO `daily_app_usage` VALUES ('2026-12-20', 'com.example.a', 4, 1, 40)")
                    db.execSQL("INSERT INTO `daily_app_usage` VALUES ('2026-12-20', 'com.example.b', 6, 2, 64)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val sqlite = helper.writableDatabase
        try {
            LazyScrollDatabase.MIGRATION_1_2.migrate(sqlite)

            // Verify legacy per-app table was permanently dropped
            sqlite.query("SELECT name FROM sqlite_master WHERE type='table' AND name='daily_app_usage'").use { c ->
                assertFalse("Legacy daily_app_usage table must be dropped", c.moveToFirst())
            }

            // Verify aggregated anonymous totals were preserved accurately
            sqlite.query("SELECT dateKey, swipeUpCount, swipeDownCount, activeDurationSec FROM daily_global_usage").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("2026-12-20", c.getString(0))
                assertEquals(10, c.getInt(1))
                assertEquals(3, c.getInt(2))
                assertEquals(104L, c.getLong(3))
                assertFalse(c.moveToNext())
            }
        } finally {
            helper.close()
        }
    }
}
