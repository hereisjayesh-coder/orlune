package com.orlune.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import com.orlune.app.data.local.dao.AppDailyUsage
import com.orlune.app.data.local.dao.DayAppUsageRow
import com.orlune.app.data.local.entity.RuleEntity
import com.orlune.app.core.domain.insights.appUsageDetail
import java.time.LocalDate
import com.orlune.app.data.local.entity.FocusSessionEntity
import com.orlune.app.platform.usage.InstalledAppSource
import com.orlune.app.ui.components.AppUsageRow
import com.orlune.app.ui.components.EmptyState
import com.orlune.app.ui.components.InfoCard
import com.orlune.app.ui.components.MetricCard
import com.orlune.app.ui.components.formatDuration
import com.orlune.app.ui.components.rememberAppDisplayInfos

@Composable
fun HomeScreen(
    modifier: Modifier,
    todayUsage: List<AppDailyUsage>,
    totalToday: Long,
    activeRules: Int,
    activeFocus: FocusSessionEntity?,
    usageAccessGranted: Boolean,
    installedAppSource: InstalledAppSource,
    ownPackageName: String,
    onOpenUsageAccess: () -> Unit,
    onRefresh: () -> Unit,
    onFocus: () -> Unit,
    recentUsage: List<DayAppUsageRow> = emptyList(),
    rules: List<RuleEntity> = emptyList(),
    today: Long = LocalDate.now().toEpochDay(),
    onFocusApp: (String) -> Unit = {},
    onManageLimits: () -> Unit = {}
) {
    var selectedPackage by rememberSaveable { mutableStateOf<String?>(null) }
    val displayedUsage = remember(todayUsage, ownPackageName) {
        todayUsage.filter { it.packageName != ownPackageName }.take(5)
    }
    val displayInfos = rememberAppDisplayInfos(installedAppSource, displayedUsage.map { it.packageName to it.label })
    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Orlune", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Less screen time. More time for you.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!usageAccessGranted) {
            item {
                InfoCard("Usage Access is off", "Orlune needs this local Android permission to measure app usage.", "Open settings", onOpenUsageAccess)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Today", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(if (usageAccessGranted) formatDuration(totalToday) else "Not measured", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
                    Text("Screen time is measured usage, not a goal. Timer minutes do not count as time saved.", style = MaterialTheme.typography.bodySmall)
                    Text("tracked on this device", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onRefresh) { Text("Refresh") }
                        Button(onClick = onFocus) { Text("Start focus") }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Rules", activeRules.toString(), Modifier.weight(1f))
                MetricCard("Focus", if (activeFocus == null) "Ready" else "Active", Modifier.weight(1f))
            }
        }
        item { Text("Most used today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        if (displayedUsage.isNotEmpty()) {
            item { Text("Tap an app to see its usage and choose your next step.", style = MaterialTheme.typography.bodySmall) }
        }
        if (displayedUsage.isEmpty()) {
            item { EmptyState("No usage recorded yet today.", "Refresh after using an app.") }
        } else {
            items(displayedUsage, key = { it.packageName }) { usage ->
                val display = displayInfos[usage.packageName]
                if (display != null) {
                    Column(Modifier.fillMaxWidth().clickable(onClickLabel = "View usage for ${display.label}") {
                        selectedPackage = usage.packageName
                    }) { AppUsageRow(display, usage.totalUsageSeconds) }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
    selectedPackage?.let { packageName ->
        val usage = todayUsage.firstOrNull { it.packageName == packageName }
        val detail = appUsageDetail(packageName, today, usage?.totalUsageSeconds ?: 0L, recentUsage, rules)
        val title = displayInfos[packageName]?.label ?: usage?.label ?: "App usage"
        AlertDialog(
            onDismissRequest = { selectedPackage = null },
            title = { Text(title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Today: ${formatDuration(usage?.totalUsageSeconds ?: 0L)}")
                    Text("Recorded sessions today: ${usage?.sessionCount ?: 0}")
                    if (!usageAccessGranted) Text("Usage Access is off. These are previously recorded totals, not live usage.")
                    if (detail.dailyLimitSeconds == null) {
                        Text("No daily limit set for this app.")
                    } else {
                        Text("Daily limit: ${formatDuration(detail.dailyLimitSeconds)}")
                        Text("Remaining allowance: ${formatDuration(detail.remainingSeconds ?: 0L)}")
                        Text("Allowance is based on recorded usage. Schedules and focus sessions can also restrict this app.", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Last 7 days", fontWeight = FontWeight.SemiBold)
                    Text("Recorded total: ${formatDuration(detail.recordedTotalSeconds)}")
                    detail.recordedDays.forEach { day ->
                        Text("${LocalDate.ofEpochDay(day.epochDay)}: ${formatDuration(day.totalUsageSeconds)}")
                    }
                    if (detail.recordedDays.isEmpty()) Text("No daily history recorded in this period.")
                    Text("Days without records are not shown; missing data does not mean zero usage.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = {
                        selectedPackage = null
                        onManageLimits()
                    }) { Text("Manage limits") }
                    Button(onClick = {
                        selectedPackage = null
                        onFocusApp(packageName)
                    }) { Text("Set up focus for this app") }
                }
            },
            confirmButton = { TextButton(onClick = { selectedPackage = null }) { Text("Close") } }
        )
    }
}
