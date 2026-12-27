package com.lazyscroll.app

import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.AnalyticsDao
import com.lazyscroll.app.data.database.DailyGlobalUsageEntity
import com.lazyscroll.app.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Verifies the mandatory 30-day maximum retention policy for anonymous local analytics.
 */
class DataRetentionTest {

    private class FakeAnalyticsDao : AnalyticsDao {
        val rows = mutableMapOf<String, DailyGlobalUsageEntity>()
        private val flow = MutableStateFlow<List<DailyGlobalUsageEntity>>(emptyList())

        override fun observeAll(): Flow<List<DailyGlobalUsageEntity>> = flow
        override suspend fun getRow(dateKey: String) = rows[dateKey]
        override suspend fun upsert(entity: DailyGlobalUsageEntity) {
            rows[entity.dateKey] = entity
            flow.value = rows.values.toList()
        }
        override suspend fun deleteOlderThan(cutoffDateKey: String): Int {
            val expired = rows.keys.filter { it < cutoffDateKey }
            expired.forEach { rows.remove(it) }
            flow.value = rows.values.toList()
            return expired.size
        }
        override suspend fun clearAll() {
            rows.clear()
            flow.value = emptyList()
        }
    }

    private fun dateDaysAgo(daysAgo: Int, nowMs: Long): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return FormatUtils.todayDateKey(cal.timeInMillis)
    }

    @Test
    fun purgeExpiredRecords_deletesEntriesOlderThan30Days() = runTest {
        val nowMs = System.currentTimeMillis()
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)

        val expiredKey = dateDaysAgo(45, nowMs)
        val boundaryExpiredKey = dateDaysAgo(30, nowMs)
        val recentKey = dateDaysAgo(5, nowMs)
        val todayKey = FormatUtils.todayDateKey(nowMs)

        dao.upsert(DailyGlobalUsageEntity(expiredKey, swipeUpCount = 10))
        dao.upsert(DailyGlobalUsageEntity(boundaryExpiredKey, swipeUpCount = 4))
        dao.upsert(DailyGlobalUsageEntity(recentKey, swipeUpCount = 3))
        dao.upsert(DailyGlobalUsageEntity(todayKey, swipeUpCount = 2))

        val deleted = repo.purgeExpiredRecords(retentionDays = 30, nowMs = nowMs)

        assertEquals(2, deleted)
        val remainingDates = dao.rows.keys.toSet()
        assertFalse(expiredKey in remainingDates)
        assertFalse(boundaryExpiredKey in remainingDates)
        assertTrue(recentKey in remainingDates)
        assertTrue(todayKey in remainingDates)
    }

    @Test
    fun clearAll_removesAllLocalAnalyticsRows() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)
        dao.upsert(DailyGlobalUsageEntity(FormatUtils.todayDateKey(), swipeUpCount = 5))
        repo.clearAll()
        assertTrue(dao.rows.isEmpty())
    }
}
