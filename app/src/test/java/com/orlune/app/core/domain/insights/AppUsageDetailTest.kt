package com.orlune.app.core.domain.insights

import com.orlune.app.data.local.dao.DayAppUsageRow
import com.orlune.app.data.local.entity.RuleEntity
import org.junit.Assert.*
import org.junit.Test

class AppUsageDetailTest {
    private fun row(app: String = "a", day: Long, seconds: Long) = DayAppUsageRow(app, null, day, seconds)
    private fun limit(seconds: Long?, app: String = "a", type: String = "limit") =
        RuleEntity(type = type, targetPackageOrCategory = app, threshold = seconds, windowDefinition = null)

    @Test fun includesOnlySelectedAppAndSevenDayWindow() {
        val result = appUsageDetail("a", 100, 10, listOf(
            row(day = 100, seconds = 10), row(day = 94, seconds = 20),
            row(day = 93, seconds = 90), row(day = 101, seconds = 90),
            row("b", 99, 90)), emptyList())
        assertEquals(listOf(100L, 94L), result.recordedDays.map { it.epochDay })
        assertEquals(30L, result.recordedTotalSeconds)
    }

    @Test fun noLimitIsNotZeroAllowance() {
        val result = appUsageDetail("a", 100, 30, emptyList(), emptyList())
        assertNull(result.dailyLimitSeconds)
        assertNull(result.remainingSeconds)
    }

    @Test fun strictestApplicableLimitWins() {
        val result = appUsageDetail("a", 100, 30, emptyList(), listOf(
            limit(120), limit(90), limit(1, "b"), limit(1, type = "schedule"), limit(null)))
        assertEquals(90L, result.dailyLimitSeconds)
        assertEquals(60L, result.remainingSeconds)
    }

    @Test fun reachedAndExceededLimitsHaveNoRemainingAllowance() {
        for (used in listOf(60L, 90L)) {
            assertEquals(0L, appUsageDetail("a", 100, used, emptyList(), listOf(limit(60))).remainingSeconds)
        }
    }

    @Test fun missingDaysStayMissing() {
        val result = appUsageDetail("a", 100, 0, emptyList(), emptyList())
        assertTrue(result.recordedDays.isEmpty())
        assertEquals(0L, result.recordedTotalSeconds)
    }

    @Test fun zeroAndNegativeThresholdsAreExhausted() {
        for (threshold in listOf(0L, -1L)) {
            val result = appUsageDetail("a", 100, 10, emptyList(), listOf(limit(threshold)))
            assertEquals(0L, result.dailyLimitSeconds)
            assertEquals(0L, result.remainingSeconds)
        }
    }
}
