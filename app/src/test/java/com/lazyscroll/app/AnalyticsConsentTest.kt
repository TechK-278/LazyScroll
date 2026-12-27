package com.lazyscroll.app

import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.data.database.AnalyticsDao
import com.lazyscroll.app.data.database.DailyAppUsageEntity
import com.lazyscroll.app.data.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Verifies privacy-by-default opt-in consent rules for analytics and optional features.
 */
class AnalyticsConsentTest {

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

    @Test
    fun defaults_disableAnalyticsMasterBluetoothAndConsent() {
        val defaults = LazyScrollSettings()
        assertFalse("Analytics must be OFF by default", defaults.analyticsEnabled)
        assertFalse("Master switch must be OFF by default", defaults.masterEnabled)
        assertFalse("Consent must not be preselected", defaults.permissionConsentGiven)
        assertFalse("Bluetooth remote must be OFF by default", defaults.bluetoothEnabled)
    }

    @Test
    fun recordSwipe_doesNothingWhenAnalyticsDisabled() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)

        repo.recordSwipe(
            packageName = "com.example.video",
            isSwipeUp = true,
            analyticsEnabled = false
        )

        assertEquals(0, dao.rows.size)
    }

    @Test
    fun recordSwipe_stopsImmediatelyWhenConsentWithdrawn() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)

        repo.recordSwipe("com.example.video", isSwipeUp = true, analyticsEnabled = true)
        assertEquals(1, dao.rows.values.sumOf { it.swipeUpCount })

        // User withdraws consent
        repo.recordSwipe("com.example.video", isSwipeUp = true, analyticsEnabled = false)
        assertEquals(1, dao.rows.values.sumOf { it.swipeUpCount })
    }
}
