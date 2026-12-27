package com.lazyscroll.app

import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.AnalyticsDao
import com.lazyscroll.app.data.database.DailyAppUsageEntity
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
 * Verifies the mandatory 30-day maximum retention policy for local analytics.
 */
class DataRetentionTest {

    private class FakeAnalyticsDao : AnalyticsDao {
        val rows = mutableMapOf<Pair<String, String>, DailyAppUsageEntity>()
        private val flow = MutableStateFlow<List<DailyAppUsageEntity>>(emptyList())

        override fun observeAll(): Flow<List<DailyAppUsageEntity>> = flow
        override suspend fun getRow(dateKey: String, packageName: String) = rows[dateKey to packageName]
        override suspend fun upsert(entity: DailyAppUsageEntity) {
            rows[entity.dateKey to entity.packageName] = entity
            flow.value = rows.values.toList()
        }
        override suspend fun deleteOlderThan(cutoffDateKey: String): Int {
            val expired = rows.keys.filter { it.first < cutoffDateKey }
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

        dao.upsert(DailyAppUsageEntity(expiredKey, "com.example.a", swipeUpCount = 10))
        dao.upsert(DailyAppUsageEntity(boundaryExpiredKey, "com.example.a", swipeUpCount = 4))
        dao.upsert(DailyAppUsageEntity(recentKey, "com.example.a", swipeUpCount = 3))
        dao.upsert(DailyAppUsageEntity(todayKey, "com.example.a", swipeUpCount = 2))

        val deleted = repo.purgeExpiredRecords(retentionDays = 30, nowMs = nowMs)

        assertEquals(2, deleted)
        val remainingDates = dao.rows.keys.map { it.first }.toSet()
        assertFalse(expiredKey in remainingDates)
        assertFalse(boundaryExpiredKey in remainingDates)
        assertTrue(recentKey in remainingDates)
        assertTrue(todayKey in remainingDates)
    }

    @Test
    fun clearAll_removesAllLocalAnalyticsRows() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)
        dao.upsert(DailyAppUsageEntity(FormatUtils.todayDateKey(), "com.example.a", swipeUpCount = 5))
        repo.clearAll()
        assertTrue(dao.rows.isEmpty())
    }
}
