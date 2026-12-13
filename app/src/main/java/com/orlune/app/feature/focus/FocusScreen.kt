package com.orlune.app.feature.focus

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orlune.app.core.domain.focus.FocusNotificationPolicy
import com.orlune.app.core.domain.focus.FocusSessionEngine
import com.orlune.app.core.domain.focus.FocusSessionState
import com.orlune.app.core.domain.focus.allowedNotificationPackages
import com.orlune.app.data.local.entity.FocusSessionEntity
import com.orlune.app.platform.usage.AppDisplayInfo
import com.orlune.app.platform.usage.InstalledApp
import com.orlune.app.platform.usage.InstalledAppSource
import com.orlune.app.ui.components.AppIcon
import com.orlune.app.ui.components.EmptyState
import com.orlune.app.ui.components.FocusDurationPicker
import com.orlune.app.ui.components.InfoCard
import com.orlune.app.ui.components.NotificationPolicySelector
import com.orlune.app.ui.components.SessionLine
import com.orlune.app.ui.components.rememberAppDisplayInfos
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(
    modifier: Modifier,
    installedAppSource: InstalledAppSource,
    selectedApps: List<InstalledApp>,
    minutesText: String,
    onMinutesChange: (String) -> Unit,
    notificationPolicy: FocusNotificationPolicy,
    onNotificationPolicyChange: (FocusNotificationPolicy) -> Unit,
    notificationPolicyAccessGranted: Boolean,
    onOpenNotificationPolicySettings: () -> Unit,
    allowedNotificationApps: List<InstalledApp>,
    onPickAllowedNotificationApps: () -> Unit,
    onRemoveAllowedNotificationApp: (String) -> Unit,
    sessions: List<FocusSessionEntity>,
    usageAccessGranted: Boolean,
    overlayGranted: Boolean,
    onOpenOverlay: () -> Unit,
    onPickApps: () -> Unit,
    onRemoveApp: (String) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    routineControls: @Composable () -> Unit = {},
    timerControls: @Composable () -> Unit = {}
) {
    val duration = minutesText.toIntOrNull()
    val canStart = usageAccessGranted && overlayGranted && duration != null && duration in 1..1440 && selectedApps.isNotEmpty()
    var showBlocking by rememberSaveable { mutableStateOf(false) }
    val activeSessions = sessions.filter { FocusSessionEngine.stateOf(it, System.currentTimeMillis()) == FocusSessionState.ACTIVE }
    val scheduledSessions = sessions.filter { FocusSessionEngine.stateOf(it, System.currentTimeMillis()) == FocusSessionState.SCHEDULED }
    val activeOrScheduled = activeSessions + scheduledSessions
    val blockedPackageEntries = remember(activeOrScheduled) {
        activeOrScheduled.flatMap { FocusSessionEngine.blockedPackages(it) }.distinct().map { it to (null as String?) }
    }
    val blockedAppDisplay = rememberAppDisplayInfos(installedAppSource, blockedPackageEntries)
    val involvesCalls = notificationPolicy == FocusNotificationPolicy.ALLOW_CALLS ||
        notificationPolicy == FocusNotificationPolicy.ALLOW_CALLS_AND_SELECTED
    // The soonest-ending active session gets the hero treatment — the one the user is
    // actually about to feel the effect of, when more than one happens to overlap.
    val heroSession = remember(activeSessions) {
        activeSessions.minByOrNull { it.startTs + it.plannedMinutes * 60_000L }
    }

    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("ORLUNE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Focus", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
            if (heroSession == null) {
                Text("Make time for what matters. Use a simple timer, or optionally pause distracting apps.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (heroSession != null) {
            item {
                ActiveFocusHero(
                    session = heroSession,
                    blockedAppDisplay = blockedAppDisplay,
                    notificationSummary = notificationSummary(heroSession, notificationPolicyAccessGranted),
                    onStop = onStop
                )
            }
        }

        item { timerControls() }
        if (heroSession == null) {
            item { routineControls() }
            item {
                OutlinedButton(onClick = { showBlocking = !showBlocking }) {
                    Text(if (showBlocking) "Hide app blocking setup" else "Optional: set up app blocking")
                }
            }
        }
        if (showBlocking && !usageAccessGranted) item { EmptyState("App blocking needs Usage Access.", "The timer above works without it. Grant access from Settings only if you want app blocking.") }
        if (showBlocking && !overlayGranted) item { InfoCard("Blocking permission is off", "Only app blocking needs overlay permission. The timer does not.", "Open settings", onOpenOverlay) }

        if (heroSession == null && showBlocking) {
            item { Text("Choose what to pause", style = MaterialTheme.typography.titleLarge) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPickApps)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (selectedApps.isEmpty()) "Choose apps to pause" else "${selectedApps.size} apps selected — tap to change",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selectedApps.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(selectedApps, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(app.icon)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(app.label, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { onRemoveApp(app.packageName) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove ${app.label}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { Text("Duration", style = MaterialTheme.typography.titleLarge) }
            item { FocusDurationPicker(minutesText = minutesText, onMinutesChange = onMinutesChange) }

            item { Text("Notifications", style = MaterialTheme.typography.titleLarge) }
            item { NotificationPolicySelector(selected = notificationPolicy, onSelect = onNotificationPolicyChange) }
            if (notificationPolicy != FocusNotificationPolicy.ALLOW_ALL && !notificationPolicyAccessGranted) {
                item {
                    InfoCard(
                        "Notification access needed",
                        "Focus can silence interruptions while you work. Orlune does not read or store your notification content.",
                        "Open notification settings",
                        onOpenNotificationPolicySettings
                    )
                }
            }
            if (involvesCalls) {
                item {
                    Text(
                        "Whether calls actually ring depends on Android and your device's own settings — Orlune cannot guarantee emergency calls get through on every device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (notificationPolicy == FocusNotificationPolicy.ALLOW_CALLS_AND_SELECTED) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                    item {
                        Text(
                            "Selecting individual apps isn't supported on this Android version — Focus will allow calls only.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    Text(
                        "Orlune can't mark another app's notifications as priority for you — pick apps below, then also mark each one \"Allow interruptions\" in its own Android notification settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onPickAllowedNotificationApps).padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (allowedNotificationApps.isEmpty()) "Choose allowed apps" else "${allowedNotificationApps.size} apps selected — tap to change",
                            color = if (allowedNotificationApps.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(allowedNotificationApps, key = { "allowed-${it.packageName}" }) { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(app.icon)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(app.label, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onRemoveAllowedNotificationApp(app.packageName) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove ${app.label}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Button(onClick = onStart, enabled = canStart, modifier = Modifier.fillMaxWidth()) { Text("Start Focus") }
            }
        }

        if (scheduledSessions.isNotEmpty()) {
            item { Text("Scheduled", style = MaterialTheme.typography.titleLarge) }
            items(scheduledSessions, key = { it.id }) { session ->
                SessionLine(session, blockedAppDisplay)
                Text(
                    notificationSummary(session, notificationPolicyAccessGranted),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

/** The prominent "session in progress" visual — a big live countdown plus what's
 * paused and how notifications are handled, replacing the numeric setup form while a
 * session actually runs (per the redesigned Focus screen's "don't overload this
 * screen" goal: setup controls and an active session are never shown at once). */
@Composable
private fun ActiveFocusHero(
    session: FocusSessionEntity,
    blockedAppDisplay: Map<String, AppDisplayInfo>,
    notificationSummary: String,
    onStop: () -> Unit
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session.id) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }
    val plannedEndMillis = session.startTs + session.plannedMinutes * 60_000L
    val remainingSeconds = ((plannedEndMillis - nowMillis) / 1000).coerceAtLeast(0)
    val blockedPackages = FocusSessionEngine.blockedPackages(session)

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (remainingSeconds <= 0L) {
                Text("🎯 Focus session complete.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            } else {
                Text("Focus", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatCountdown(remainingSeconds), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.SemiBold)
                Text("remaining", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                blockedPackages.forEach { packageName -> AppIcon(blockedAppDisplay[packageName]?.icon) }
            }
            Text(
                blockedPackages.joinToString { blockedAppDisplay[it]?.label ?: it },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(notificationSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Text("Stop Focus") }
        }
    }
}

private fun formatCountdown(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

private fun notificationSummary(session: FocusSessionEntity, notificationPolicyAccessGranted: Boolean): String {
    val policy = FocusNotificationPolicy.fromStored(session.notificationPolicy)
    val base = when (policy) {
        FocusNotificationPolicy.ALLOW_ALL -> "Notifications: allowed as normal"
        FocusNotificationPolicy.SILENCE_ALL -> "Notifications: silenced"
        FocusNotificationPolicy.ALLOW_CALLS -> "Notifications: calls allowed, rest silenced"
        FocusNotificationPolicy.ALLOW_CALLS_AND_SELECTED ->
            "Notifications: calls + ${session.allowedNotificationPackages().size} app(s) allowed"
    }
    return if (policy != FocusNotificationPolicy.ALLOW_ALL && !notificationPolicyAccessGranted) {
        "$base — not applied (grant notification access in Settings)"
    } else {
        base
    }
}
