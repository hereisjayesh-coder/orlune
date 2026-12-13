package com.orlune.app.core.domain.insights

import com.orlune.app.data.local.dao.DayAppUsageRow
import com.orlune.app.data.local.entity.RuleEntity

data class AppUsageDetail(
    val recordedDays: List<DayAppUsageRow>,
    val recordedTotalSeconds: Long,
    val dailyLimitSeconds: Long?,
    val remainingSeconds: Long?
)

/** Missing days stay missing, rather than being presented as measured zero usage. */
fun appUsageDetail(
    packageName: String,
    today: Long,
    todaySeconds: Long,
    rows: List<DayAppUsageRow>,
    rules: List<RuleEntity>
): AppUsageDetail {
    val days = rows.filter { it.packageName == packageName && it.epochDay in (today - 6)..today }
        .sortedByDescending { it.epochDay }
    // Several limits can apply; the strictest threshold is reached first.
    val limit = rules.filter { it.type == "limit" && it.targetPackageOrCategory == packageName }
        .mapNotNull { it.threshold }.minOrNull()?.coerceAtLeast(0L)
    return AppUsageDetail(days, days.sumOf { it.totalUsageSeconds }, limit,
        limit?.let { (it - todaySeconds.coerceAtLeast(0L)).coerceAtLeast(0L) })
}
