package com.lazyscroll.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.DailyAppUsageEntity
import com.lazyscroll.app.data.database.LazyScrollDatabase
import com.lazyscroll.app.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

/**
 * Uses an isolated in-memory Room database so real user analytics are NEVER touched.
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
        repo.recordSwipe("com.example.video", isSwipeUp = true, analyticsEnabled = false)
        assertEquals(0, repo.summaryFlow.first().totalSwipes)

        // Retention enforcement
        val oldCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -40) }
        val oldKey = FormatUtils.todayDateKey(oldCal.timeInMillis)
        db.analyticsDao().upsert(DailyAppUsageEntity(oldKey, "com.example.video", swipeUpCount = 9))
        repo.recordSwipe("com.example.video", isSwipeUp = true, analyticsEnabled = true)

        val afterPurge = repo.summaryFlow.first()
        assertEquals(1, afterPurge.totalSwipes)

        // Deletion enforcement
        repo.clearAll()
        assertTrue(repo.summaryFlow.first().dailySeries.isEmpty())
    }
}
