package com.orlune.app.feature.settings

import android.Manifest
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orlune.app.R
import com.orlune.app.core.domain.focus.FocusDefaults
import com.orlune.app.ui.components.FormCard
import com.orlune.app.ui.components.PermissionLine

@Composable
fun SettingsScreen(
    modifier: Modifier,
    themeMode: String,
    usageAccessGranted: Boolean,
    overlayGranted: Boolean,
    notificationGranted: Boolean,
    onThemeChange: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenOverlay: () -> Unit,
    onExport: () -> Unit,
    onDeleteRequest: () -> Unit,
    onOpenPrivacyCenter: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val installedVersion = remember(context) {
        FocusDefaults.installedVersion(runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull())
    }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var showUpdates by remember { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Settings", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
            Text("Private by design. Stored on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            FormCard("Appearance") {
                listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
                    Row(modifier = Modifier.fillMaxWidth().clickable { onThemeChange(value) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = themeMode == value, onClick = { onThemeChange(value) })
                        Text(label)
                    }
                }
            }
        }
        item {
            FormCard("Permissions") {
                PermissionLine("Usage Access", usageAccessGranted, onOpenUsageAccess)
                PermissionLine("Display over other apps", overlayGranted, onOpenOverlay)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) PermissionLine("Notifications", notificationGranted) { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
        }
        item {
            FormCard("Data") {
                Text("Usage, rules, schedules, focus sessions, and preferences stay local. Orlune has no account or server.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Export local data") }
                OutlinedButton(onClick = onDeleteRequest, modifier = Modifier.fillMaxWidth()) { Text("Delete all local data") }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenPrivacyCenter).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Privacy & Legal", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenFeedback).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Feedback", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Help improve Orlune", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAbout)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.mipmap.ic_launcher_foreground),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Orlune", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Version $installedVersion - About Orlune", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            FormCard("App updates") {
                Text("Installed version: $installedVersion")
                OutlinedButton(onClick = { updateMessage = null; showUpdates = true }) { Text("Check for updates") }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
    if (showUpdates) {
        AlertDialog(
            onDismissRequest = { showUpdates = false },
            title = { Text("Check for updates") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Installed version: $installedVersion")
                    Text("View available releases on GitHub. No automatic checks or downloads.")
                    SelectionContainer { Text(FocusDefaults.RELEASES_URL) }
                    updateMessage?.let { Text(it) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(FocusDefaults.RELEASES_URL)))
                        updateMessage = null
                    } catch (_: ActivityNotFoundException) {
                        updateMessage = "No browser available. Copy the link and open it on another device."
                    }
                }) { Text("Open GitHub") }
            },
            dismissButton = { TextButton(onClick = { showUpdates = false }) { Text("Close") } }
        )
    }
}
