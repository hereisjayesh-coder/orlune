package com.orlune.app.feature.focus

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.orlune.app.core.domain.focus.FocusNotificationPolicy
import com.orlune.app.core.domain.focus.FocusRoutine
import com.orlune.app.core.domain.focus.FocusTimer
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.util.UUID
import com.orlune.app.data.local.entity.FocusSessionEntity
import com.orlune.app.feature.apppicker.AppPickerMode
import com.orlune.app.feature.apppicker.AppPickerScreen
import com.orlune.app.platform.usage.InstalledApp
import com.orlune.app.platform.usage.InstalledAppSource

private sealed class FocusDestination {
    data object Root : FocusDestination()
    data object PickApps : FocusDestination()
    data object PickAllowedNotificationApps : FocusDestination()
}

/**
 * Owns Focus' app-picker sub-navigation and the in-progress session-setup state
 * (selected apps, duration, notification policy, allowed-notification apps) that must
 * survive a round trip to either picker — matches LimitsSection/SettingsSection's
 * manual-back-stack pattern. Reuses the same [AppPickerScreen] for both "apps to
 * pause" and "apps allowed to notify" — they're two independent selections, kept in
 * separate state so picking one never clobbers the other.
 */
@Composable
fun FocusSection(
    modifier: Modifier,
    installedAppSource: InstalledAppSource,
    ownPackageName: String,
    todayUsageSecondsByPackage: Map<String, Long>,
    /** A package to pre-select on first composition — e.g. the app the block screen's
     * "Start Focus" button was just tapped from, so starting a session naturally
     * includes pausing the very app that triggered it. Purely a starting point: the
     * user can still add/remove apps normally afterward. */
    initialSelectedPackage: String? = null,
    sessions: List<FocusSessionEntity>,
    routines: List<FocusRoutine> = emptyList(),
    timer: FocusTimer? = null,
    onStartTimer: suspend (Int) -> Unit = {},
    onClearTimer: suspend () -> Unit = {},
    onSaveRoutine: suspend (FocusRoutine) -> Unit = {},
    usageAccessGranted: Boolean,
    overlayGranted: Boolean,
    notificationPolicyAccessGranted: Boolean,
    /** Seeds the notification-policy chip's initial selection — e.g. the choice
     * previewed at onboarding Screen 6. Still freely changeable per session here;
     * a starting point, never a lock-in. */
    initialNotificationPolicy: FocusNotificationPolicy = FocusNotificationPolicy.ALLOW_ALL,
    onOpenOverlay: () -> Unit,
    onOpenNotificationPolicySettings: () -> Unit,
    onStart: (
        minutes: Int,
        packages: List<String>,
        notificationPolicy: FocusNotificationPolicy,
        allowedNotificationPackages: List<String>
    ) -> Unit,
    onStop: () -> Unit
) {
    val backStack = remember { mutableStateListOf<FocusDestination>(FocusDestination.Root) }
    BackHandler(enabled = backStack.size > 1) { backStack.removeAt(backStack.lastIndex) }
    val saveableStateHolder = rememberSaveableStateHolder()

    var selectedApps by remember {
        val initial = initialSelectedPackage?.let { installedAppSource.resolveDisplayInfo(it) }
        mutableStateOf(if (initial != null) listOf(initial) else emptyList())
    }
    var minutesText by rememberSaveable { mutableStateOf("25") }
    // Stored as the enum's name (a plain String), not the enum itself — this project
    // previously crashed from passing a non-Bundle-storable value into a Compose
    // saveable API (see docs/PROJECT_STATE.md's SaveableStateProvider incident); a
    // String is unambiguously safe, an enum's rememberSaveable support isn't worth the risk.
    var notificationPolicyName by rememberSaveable { mutableStateOf(initialNotificationPolicy.name) }
    val notificationPolicy = FocusNotificationPolicy.fromStored(notificationPolicyName)
    var allowedNotificationApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var routineId by rememberSaveable { mutableStateOf<String?>(null) }
    var routineName by rememberSaveable { mutableStateOf("") }
    var routineMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var savingRoutine by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    when (backStack.last()) {
        FocusDestination.Root -> saveableStateHolder.SaveableStateProvider(FocusDestination.Root.toString()) {
            FocusScreen(
                modifier = modifier,
                installedAppSource = installedAppSource,
                selectedApps = selectedApps,
                minutesText = minutesText,
                onMinutesChange = { minutesText = it },
                notificationPolicy = notificationPolicy,
                onNotificationPolicyChange = { notificationPolicyName = it.name },
                notificationPolicyAccessGranted = notificationPolicyAccessGranted,
                onOpenNotificationPolicySettings = onOpenNotificationPolicySettings,
                allowedNotificationApps = allowedNotificationApps,
                onPickAllowedNotificationApps = { backStack.add(FocusDestination.PickAllowedNotificationApps) },
                onRemoveAllowedNotificationApp = { packageName ->
                    allowedNotificationApps = allowedNotificationApps.filterNot { it.packageName == packageName }
                },
                sessions = sessions,
                usageAccessGranted = usageAccessGranted,
                overlayGranted = overlayGranted,
                onOpenOverlay = onOpenOverlay,
                onPickApps = { backStack.add(FocusDestination.PickApps) },
                onRemoveApp = { packageName -> selectedApps = selectedApps.filterNot { it.packageName == packageName } },
                onStart = {
                    val minutes = minutesText.toIntOrNull()
                    if (minutes != null && minutes > 0 && selectedApps.isNotEmpty()) {
                        onStart(
                            minutes,
                            selectedApps.map { it.packageName },
                            notificationPolicy,
                            allowedNotificationApps.map { it.packageName }
                        )
                    }
                },
                onStop = onStop,
                timerControls = {
                    FocusTimerCard(timer, minutesText, { minutesText = it }, onStartTimer, onClearTimer)
                },
                routineControls = {
                    FocusRoutineControls(
                        routines = routines,
                        name = routineName,
                        isEditing = routineId != null,
                        saving = savingRoutine,
                        canSave = routineName.trim().length in 1..40 && (minutesText.toIntOrNull() ?: 0) in 1..1440,
                        message = routineMessage,
                        onNameChange = { routineName = it; routineMessage = null },
                        onChoose = { routine ->
                            routineId = routine.id
                            routineName = routine.name
                            minutesText = routine.minutes.toString()
                            selectedApps = routine.packages.filterNot { it == ownPackageName }
                                .mapNotNull(installedAppSource::resolveDisplayInfo)
                            notificationPolicyName = routine.notificationPolicy.name
                            allowedNotificationApps = routine.allowedNotificationPackages
                                .mapNotNull(installedAppSource::resolveDisplayInfo)
                            val missing = routine.packages.size - selectedApps.size +
                                routine.allowedNotificationPackages.size - allowedNotificationApps.size
                            routineMessage = if (missing > 0) "Routine loaded. $missing saved app selections are unavailable; review before starting."
                                else "Routine loaded. Review the setup, then tap Start Focus when ready."
                        },
                        onTemplate = { name, minutes ->
                            routineId = null
                            routineName = name
                            minutesText = minutes.toString()
                            selectedApps = emptyList()
                            allowedNotificationApps = emptyList()
                            notificationPolicyName = FocusNotificationPolicy.ALLOW_ALL.name
                            routineMessage = "Starter loaded, not saved. You can save just its name and duration without browsing apps. App selection and permissions are needed only to start app blocking."
                        },
                        onNew = {
                            routineId = null
                            routineName = ""
                            routineMessage = "Name this setup to save it as a new routine."
                        },
                        onSave = {
                            val minutes = minutesText.toIntOrNull()
                            if (minutes != null && !savingRoutine) {
                                val id = routineId ?: UUID.randomUUID().toString()
                                val routine = FocusRoutine(id, routineName.trim(), minutes,
                                    selectedApps.map { it.packageName }, notificationPolicy,
                                    allowedNotificationApps.map { it.packageName })
                                savingRoutine = true
                                scope.launch {
                                    try {
                                        onSaveRoutine(routine)
                                        routineId = id
                                        routineMessage = "Saved on this device. Loading a routine never starts it automatically."
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: IllegalArgumentException) {
                                        routineMessage = e.message ?: "Check the routine name and duration."
                                    } catch (_: Exception) {
                                        routineMessage = "Could not save the routine. Your current setup is still here; try again."
                                    } finally {
                                        savingRoutine = false
                                    }
                                }
                            }
                        }
                    )
                }
            )
        }
        FocusDestination.PickApps -> saveableStateHolder.SaveableStateProvider(FocusDestination.PickApps.toString()) {
            AppPickerScreen(
                modifier = modifier,
                installedAppSource = installedAppSource,
                ownPackageName = ownPackageName,
                todayUsageSecondsByPackage = todayUsageSecondsByPackage,
                mode = AppPickerMode.Multi(
                    initialSelection = selectedApps.map { it.packageName }.toSet(),
                    onConfirm = { picked ->
                        selectedApps = picked.toList()
                        backStack.removeAt(backStack.lastIndex)
                    }
                ),
                onBack = { backStack.removeAt(backStack.lastIndex) }
            )
        }
        FocusDestination.PickAllowedNotificationApps -> saveableStateHolder.SaveableStateProvider(FocusDestination.PickAllowedNotificationApps.toString()) {
            AppPickerScreen(
                modifier = modifier,
                installedAppSource = installedAppSource,
                ownPackageName = ownPackageName,
                todayUsageSecondsByPackage = todayUsageSecondsByPackage,
                mode = AppPickerMode.Multi(
                    initialSelection = allowedNotificationApps.map { it.packageName }.toSet(),
                    onConfirm = { picked ->
                        allowedNotificationApps = picked.toList()
                        backStack.removeAt(backStack.lastIndex)
                    }
                ),
                onBack = { backStack.removeAt(backStack.lastIndex) }
            )
        }
    }
}
