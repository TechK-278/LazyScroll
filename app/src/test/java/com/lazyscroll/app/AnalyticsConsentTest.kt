package com.lazyscroll.app

import com.lazyscroll.app.core.model.LazyScrollSettings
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

/**
 * Verifies privacy-by-default opt-in consent rules including migration of legacy
 * installations where analytics previously defaulted to true.
 */
class AnalyticsConsentTest {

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

    @Test
    fun defaults_disableAnalyticsMasterBluetoothAndConsent() {
        val defaults = LazyScrollSettings()
        assertFalse("Analytics must be OFF by default", defaults.analyticsEnabled)
        assertEquals(0, defaults.analyticsConsentVersion)
        assertFalse("Master switch must be OFF by default", defaults.masterEnabled)
        assertFalse("Consent must not be preselected", defaults.permissionConsentGiven)
        assertFalse("Bluetooth remote must be OFF by default", defaults.bluetoothEnabled)
    }

    @Test
    fun legacyInstall_withoutExplicitConsentVersion_isNotTreatedAsConsented() {
        // Old default saved analytics_enabled = true with missing consent version (0).
        assertFalse(LazyScrollSettings.isAnalyticsConsented(rawEnabled = true, storedConsentVersion = 0))
        // Explicit opt-in with current consent version is respected.
        assertTrue(
            LazyScrollSettings.isAnalyticsConsented(
                rawEnabled = true,
                storedConsentVersion = LazyScrollSettings.CURRENT_ANALYTICS_CONSENT_VERSION
            )
        )
        // Explicit opt-out remains off even with current consent version.
        assertFalse(
            LazyScrollSettings.isAnalyticsConsented(
                rawEnabled = false,
                storedConsentVersion = LazyScrollSettings.CURRENT_ANALYTICS_CONSENT_VERSION
            )
        )
    }

    @Test
    fun recordSwipe_doesNothingWhenAnalyticsDisabled() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)

        repo.recordSwipe(isSwipeUp = true, analyticsEnabled = false)
        assertEquals(0, dao.rows.size)
    }

    @Test
    fun recordSwipe_stopsImmediatelyWhenConsentWithdrawn() = runTest {
        val dao = FakeAnalyticsDao()
        val repo = AnalyticsRepository(dao)

        repo.recordSwipe(isSwipeUp = true, analyticsEnabled = true)
        assertEquals(1, dao.rows.values.sumOf { it.swipeUpCount })

        repo.recordSwipe(isSwipeUp = true, analyticsEnabled = false)
        assertEquals(1, dao.rows.values.sumOf { it.swipeUpCount })
    }
}
