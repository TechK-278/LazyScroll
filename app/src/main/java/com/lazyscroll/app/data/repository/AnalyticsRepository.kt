package com.lazyscroll.app.data.repository

import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.DailyCount
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.AnalyticsDao
import com.lazyscroll.app.data.database.DailyGlobalUsageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

/**
 * Anonymous, local-only analytics repository backed by Room.
 * Strictly opt-in (explicit v1 consent required) and enforces a 30-day maximum retention period.
 * Does NOT store application package names or per-event timestamps.
 */
class AnalyticsRepository(private val dao: AnalyticsDao) {

    val summaryFlow: Flow<AnalyticsSummary> = dao.observeAll().map { rows ->
        buildSummary(rows)
    }

    suspend fun recordSwipe(
        isSwipeUp: Boolean,
        analyticsEnabled: Boolean,
        estimatedActiveSec: Long = 8L
    ) {
        if (!analyticsEnabled) return
        purgeExpiredRecords()
        val today = FormatUtils.todayDateKey()
        val existing = dao.getRow(today)
        val updated = if (existing == null) {
            DailyGlobalUsageEntity(
                dateKey = today,
                swipeUpCount = if (isSwipeUp) 1 else 0,
                swipeDownCount = if (isSwipeUp) 0 else 1,
                activeDurationSec = estimatedActiveSec
            )
        } else {
            existing.copy(
                swipeUpCount = existing.swipeUpCount + if (isSwipeUp) 1 else 0,
                swipeDownCount = existing.swipeDownCount + if (isSwipeUp) 0 else 1,
                activeDurationSec = existing.activeDurationSec + estimatedActiveSec
            )
        }
        dao.upsert(updated)
    }

    /**
     * Automatically deletes daily analytics rows older than [retentionDays].
     * Called on app startup and before each write. Because LazyScroll uses no background
     * polling/WorkManager, records created before a >30-day inactive period are purged
     * on the next app launch or swipe write.
     */
    suspend fun purgeExpiredRecords(
        retentionDays: Int = RETENTION_DAYS,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        val cutoff = computeCutoffDateKey(retentionDays = retentionDays, nowMs = nowMs)
        return dao.deleteOlderThan(cutoff)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }

    companion object {
        const val RETENTION_DAYS = 30

        fun computeCutoffDateKey(
            retentionDays: Int = RETENTION_DAYS,
            nowMs: Long = System.currentTimeMillis()
        ): String {
            val safeDays = retentionDays.coerceAtLeast(1)
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_YEAR, -(safeDays - 1))
            }
            return FormatUtils.todayDateKey(cal.timeInMillis)
        }
    }

    private fun buildSummary(rows: List<DailyGlobalUsageEntity>): AnalyticsSummary {
        if (rows.isEmpty()) return AnalyticsSummary()

        val todayKey = FormatUtils.todayDateKey()
        val last7 = FormatUtils.lastNDays(7)
        val last7Keys = last7.map { it.first }.toSet()

        val byDate = rows.associateBy { it.dateKey }
        val dailySeries = last7.map { (dateKey, label) ->
            val dayRow = byDate[dateKey]
            DailyCount(
                dateKey = dateKey,
                label = label,
                swipeUpCount = dayRow?.swipeUpCount ?: 0,
                swipeDownCount = dayRow?.swipeDownCount ?: 0
            )
        }

        val totalNext = rows.sumOf { it.swipeUpCount }
        val totalPrev = rows.sumOf { it.swipeDownCount }
        val todayRow = byDate[todayKey]
        val todayTotal = (todayRow?.swipeUpCount ?: 0) + (todayRow?.swipeDownCount ?: 0)
        val weeklyTotal = rows
            .filter { it.dateKey in last7Keys }
            .sumOf { it.swipeUpCount + it.swipeDownCount }

        return AnalyticsSummary(
            totalSwipes = totalNext + totalPrev,
            todaySwipes = todayTotal,
            weeklySwipes = weeklyTotal,
            totalNextCount = totalNext,
            totalPreviousCount = totalPrev,
            totalActiveDurationSec = rows.sumOf { it.activeDurationSec },
            dailySeries = dailySeries
        )
    }
}
