package com.lazyscroll.app.data.repository

import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.AppUsageStat
import com.lazyscroll.app.core.model.DailyCount
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.data.database.AnalyticsDao
import com.lazyscroll.app.data.database.DailyAppUsageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

/**
 * Local-only analytics repository backed by Room.
 * Strictly opt-in (disabled by default) and enforces a 30-day maximum retention period.
 */
class AnalyticsRepository(private val dao: AnalyticsDao) {

    val summaryFlow: Flow<AnalyticsSummary> = dao.observeAll().map { rows ->
        buildSummary(rows)
    }

    suspend fun recordSwipe(
        packageName: String,
        isSwipeUp: Boolean,
        analyticsEnabled: Boolean,
        estimatedActiveSec: Long = 8L
    ) {
        if (!analyticsEnabled || packageName.isBlank()) return
        purgeExpiredRecords()
        val today = FormatUtils.todayDateKey()
        val existing = dao.getRow(today, packageName)
        val updated = if (existing == null) {
            DailyAppUsageEntity(
                dateKey = today,
                packageName = packageName,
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

    private fun buildSummary(rows: List<DailyAppUsageEntity>): AnalyticsSummary {
        if (rows.isEmpty()) return AnalyticsSummary()

        val todayKey = FormatUtils.todayDateKey()
        val last7 = FormatUtils.lastNDays(7)
        val last7Keys = last7.map { it.first }.toSet()

        val byDate = rows.groupBy { it.dateKey }
        val dailySeries = last7.map { (dateKey, label) ->
            val dayRows = byDate[dateKey].orEmpty()
            DailyCount(
                dateKey = dateKey,
                label = label,
                swipeUpCount = dayRows.sumOf { it.swipeUpCount },
                swipeDownCount = dayRows.sumOf { it.swipeDownCount }
            )
        }

        val totalNext = rows.sumOf { it.swipeUpCount }
        val totalPrev = rows.sumOf { it.swipeDownCount }
        val todayRows = byDate[todayKey].orEmpty()
        val todayTotal = todayRows.sumOf { it.swipeUpCount + it.swipeDownCount }
        val weeklyTotal = rows
            .filter { it.dateKey in last7Keys }
            .sumOf { it.swipeUpCount + it.swipeDownCount }

        val topApps = rows
            .groupBy { it.packageName }
            .map { (pkg, pkgRows) ->
                AppUsageStat(
                    packageName = pkg,
                    totalSwipes = pkgRows.sumOf { it.swipeUpCount + it.swipeDownCount },
                    activeDurationSec = pkgRows.sumOf { it.activeDurationSec }
                )
            }
            .sortedByDescending { it.totalSwipes }
            .take(6)

        return AnalyticsSummary(
            totalSwipes = totalNext + totalPrev,
            todaySwipes = todayTotal,
            weeklySwipes = weeklyTotal,
            totalNextCount = totalNext,
            totalPreviousCount = totalPrev,
            totalActiveDurationSec = rows.sumOf { it.activeDurationSec },
            dailySeries = dailySeries,
            topApps = topApps
        )
    }
}
