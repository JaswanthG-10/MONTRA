package com.montra.app.feature.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.notifications.NotificationPermissionHelper
import com.montra.app.core.ui.DateFormatters
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPaywall: (String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDeletedAllData: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasNotifPerm by remember { mutableStateOf(NotificationPermissionHelper.hasNotificationPermission(context)) }
    var canExactAlarm by remember { mutableStateOf(NotificationPermissionHelper.canScheduleExactAlarms(context)) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup { json ->
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val payload = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (payload != null) viewModel.restoreBackup(payload)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
        ) {
            state.statusMessage?.let { msg ->
                MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text(msg, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (!hasNotifPerm || !canExactAlarm) {
                MontraCard(containerColor = MontraColors.SkippedAmber.copy(alpha = 0.14f)) {
                    Text("Reminder Permissions", style = MaterialTheme.typography.titleMedium)
                    if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Notifications disabled", modifier = Modifier.weight(1f))
                            TextButton(onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text("Enable")
                            }
                        }
                    }
                    if (!canExactAlarm) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Exact alarm timing off (using fallback)", modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                context.startActivity(NotificationPermissionHelper.exactAlarmSettingsIntent(context))
                                canExactAlarm = NotificationPermissionHelper.canScheduleExactAlarms(context)
                            }) {
                                Text("Allow")
                            }
                        }
                    }
                }
            }

            MontraCard {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.settings.themeMode == mode,
                            onClick = { viewModel.setTheme(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MontraAccents.all.forEach { preset ->
                        val locked = preset.isPremium && !state.isPremium
                        val selected = state.settings.accentKey == preset.key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(preset.primaryLight)
                                .clickable {
                                    if (locked) onOpenPaywall("accent_${preset.key}")
                                    else viewModel.setAccent(preset.key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                selected -> Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = MaterialTheme.colorScheme.onPrimary)
                                locked -> Icon(Icons.Rounded.Lock, contentDescription = "${preset.label} Premium", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                SwitchRow("Haptic feedback", state.settings.hapticsEnabled, viewModel::setHaptics)
                SwitchRow("Completion celebration", state.settings.celebrationsEnabled, viewModel::setCelebrations)
            }

            MontraCard {
                Text("Calendar & Language", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("First day of week", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY, DayOfWeek.SATURDAY).forEach { dow ->
                        FilterChip(
                            selected = state.settings.firstDayOfWeek == dow,
                            onClick = { viewModel.setFirstDayOfWeek(dow) },
                            label = { Text(dow.name.take(3)) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Language", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("en" to "English", "es" to "Español", "fr" to "Français").forEach { (tag, label) ->
                        FilterChip(
                            selected = state.settings.languageTag == tag,
                            onClick = { viewModel.setLanguage(tag) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            MontraCard {
                Text("Notifications & Mantra", style = MaterialTheme.typography.titleMedium)
                SwitchRow("Enable reminders", state.settings.notificationsEnabled, viewModel::setNotificationsEnabled)
                SwitchRow(
                    "Morning Mantra (${DateFormatters.formatMinutesOfDay(state.settings.morningMantraMinutes)})",
                    state.settings.morningMantraEnabled,
                    viewModel::setMorningMantraEnabled
                )
                Text(
                    "Quiet hours: ${DateFormatters.formatMinutesOfDay(state.settings.quietStartMinutes)} – ${DateFormatters.formatMinutesOfDay(state.settings.quietEndMinutes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            MontraCard {
                Text("Data & Backup", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { backupLauncher.launch("montra-backup.json") }) {
                        Text("Local Backup")
                    }
                    OutlinedButton(onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Text("Restore File")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.isCloudAvailable) "Firebase Cloud Backup connected"
                    else "Cloud Backup (Firebase) ready for Phase 2 — local file backup is active now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            MontraCard {
                Text("Montra Premium & Support", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenPaywall("settings") }) {
                        Text(if (state.isPremium) "Premium Active" else "Upgrade to Premium")
                    }
                    OutlinedButton(onClick = viewModel::restorePurchases) {
                        Text("Restore")
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    val mail = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:support@montra.app")
                        putExtra(Intent.EXTRA_SUBJECT, "Montra Feedback")
                    }
                    runCatching { context.startActivity(mail) }
                }) { Text("Send Feedback") }
                TextButton(onClick = onOpenPrivacyPolicy) { Text("Privacy Policy") }
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MontraColors.SlipRose)
                ) { Text("Delete All Data") }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete all local data?") },
            text = { Text("This permanently erases all habits, check-ins, focus logs, tasks, and custom mantras on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteAllData(onDeletedAllData)
                    }
                ) { Text("Delete Everything", color = MontraColors.SlipRose) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
