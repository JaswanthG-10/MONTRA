package com.montra.app.feature.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraPillChip
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.i18n.MontraLanguage
import com.montra.app.core.domain.model.ThemeMode
import com.montra.app.core.notifications.NotificationPermissionHelper
import com.montra.app.core.ui.DateFormatters
import com.montra.app.core.ui.LocalStrings
import java.time.DayOfWeek

private enum class ExpandedSettingsSection {
    LANGUAGE, APPEARANCE, NOTIFICATIONS
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenStats: () -> Unit,
    onDeletedAllData: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val s = LocalStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hasNotifPerm = remember(state) { NotificationPermissionHelper.hasNotificationPermission(context) }
    val hasExactAlarmPerm = remember(state) { NotificationPermissionHelper.canScheduleExactAlarms(context) }

    var showEditProfile by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf<ExpandedSettingsSection?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.setNotificationsEnabled(true)
    }

    val currentLanguage = remember(state.settings.languageTag) {
        MontraLanguage.fromTag(state.settings.languageTag)
    }

    MontraBotanicalBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                }
                Text(s.settingsTitle, style = MaterialTheme.typography.headlineSmall)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // User Profile Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEditProfile = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MontraSpacing.md)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = MontraIcons.resolve(state.settings.avatarKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val shownName = if (state.settings.displayName == "Friend") s.defaultDisplayName else state.settings.displayName
                        val shownTagline = if (state.settings.profileTagline == "Build better habits") s.defaultTagline else state.settings.profileTagline
                        Text(shownName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            shownTagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showEditProfile = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = s.editProfileDesc)
                    }
                }

                // Reminder Permissions Check
                if (!hasNotifPerm || !hasExactAlarmPerm) {
                    MontraCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(s.reminderPermissionsTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        if (!hasNotifPerm) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.notificationsDisabled, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        context.startActivity(NotificationPermissionHelper.appNotificationSettingsIntent(context))
                                    }
                                }) { Text(s.enable) }
                            }
                        }
                        if (!hasExactAlarmPerm) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.exactAlarmOff, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    context.startActivity(NotificationPermissionHelper.exactAlarmSettingsIntent(context))
                                }) { Text(s.allow) }
                            }
                        }
                    }
                }

                state.feedback?.let { fb ->
                    val feedbackText = when (fb) {
                        SettingsFeedback.PROFILE_UPDATED -> s.profileUpdatedMsg
                        SettingsFeedback.PIN_ENABLED -> s.pinEnabledMsg
                        SettingsFeedback.PIN_DISABLED -> s.pinDisabledMsg
                        SettingsFeedback.DATA_DELETED -> s.allDataDeletedMsg
                    }
                    MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(feedbackText, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Clean Settings Menu Card (Profile, Language, Appearance, Notifications, Privacy, Help & Support, About MONTRA)
                MontraCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    ProfileMenuRow(
                        icon = Icons.Rounded.EmojiEvents,
                        title = s.menuAchievements,
                        trailing = s.menuAchievementsValue,
                        onClick = onOpenStats
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Language,
                        title = s.menuLanguage,
                        trailing = currentLanguage.nativeLabel,
                        onClick = {
                            expandedSection = if (expandedSection == ExpandedSettingsSection.LANGUAGE) null else ExpandedSettingsSection.LANGUAGE
                        }
                    )
                    if (expandedSection == ExpandedSettingsSection.LANGUAGE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = MontraSpacing.md, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MontraLanguage.entries.forEach { lang ->
                                MontraPillChip(
                                    label = lang.displayLabel,
                                    selected = currentLanguage == lang,
                                    onClick = { viewModel.setLanguage(lang) }
                                )
                            }
                        }
                    }
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Palette,
                        title = s.menuAppearance,
                        trailing = when (state.settings.themeMode) {
                            ThemeMode.SYSTEM -> s.themeSystem
                            ThemeMode.LIGHT -> s.themeLight
                            ThemeMode.DARK -> s.themeDark
                        },
                        onClick = {
                            expandedSection = if (expandedSection == ExpandedSettingsSection.APPEARANCE) null else ExpandedSettingsSection.APPEARANCE
                        }
                    )
                    if (expandedSection == ExpandedSettingsSection.APPEARANCE) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MontraSpacing.md, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(s.themeLabel, style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    val themeText = when (mode) {
                                        ThemeMode.SYSTEM -> s.themeSystem
                                        ThemeMode.LIGHT -> s.themeLight
                                        ThemeMode.DARK -> s.themeDark
                                    }
                                    MontraPillChip(
                                        label = themeText,
                                        selected = state.settings.themeMode == mode,
                                        onClick = { viewModel.setTheme(mode) }
                                    )
                                }
                            }
                            Text(s.accentPaletteLabel, style = MaterialTheme.typography.labelLarge)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MontraAccents.all.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { preset ->
                                            val selected = state.settings.accentKey == preset.key
                                            FilterChip(
                                                selected = selected,
                                                onClick = { viewModel.setAccent(preset.key) },
                                                modifier = Modifier.weight(1f),
                                                leadingIcon = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(preset.primaryLight)
                                                    )
                                                },
                                                label = { Text(s.accentLabel(preset.key, preset.label), maxLines = 1) }
                                            )
                                        }
                                    }
                                }
                            }
                            Text(s.firstDayOfWeekLabel, style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(DayOfWeek.MONDAY to s.monday, DayOfWeek.SUNDAY to s.sunday).forEach { (d, label) ->
                                    MontraPillChip(
                                        label = label,
                                        selected = state.settings.firstDayOfWeek == d,
                                        onClick = { viewModel.setFirstDayOfWeek(d) }
                                    )
                                }
                            }
                        }
                    }
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Notifications,
                        title = s.menuNotifications,
                        trailing = if (state.settings.notificationsEnabled) s.on else s.off,
                        onClick = {
                            expandedSection = if (expandedSection == ExpandedSettingsSection.NOTIFICATIONS) null else ExpandedSettingsSection.NOTIFICATIONS
                        }
                    )
                    if (expandedSection == ExpandedSettingsSection.NOTIFICATIONS) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MontraSpacing.md, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SwitchRow(s.habitRemindersSwitch, state.settings.notificationsEnabled, viewModel::setNotificationsEnabled)
                            SwitchRow(s.morningMantraSwitch, state.settings.morningMantraEnabled, viewModel::setMorningMantraEnabled)
                            SwitchRow(s.tactileHapticsSwitch, state.settings.hapticsEnabled, viewModel::setHaptics)
                            SwitchRow(s.celebrationFeedbackSwitch, state.settings.celebrationsEnabled, viewModel::setCelebrations)
                            Text(
                                s.quietHoursFormat.format(
                                    DateFormatters.formatMinutesOfDay(state.settings.quietStartMinutes, s),
                                    DateFormatters.formatMinutesOfDay(state.settings.quietEndMinutes, s)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Lock,
                        title = s.menuAppLock,
                        trailing = if (state.settings.appLockEnabled) s.on else s.off,
                        onClick = { showPinDialog = true }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = s.menuPrivacy,
                        trailing = null,
                        onClick = onOpenPrivacyPolicy
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = s.menuHelpSupport,
                        trailing = null,
                        onClick = {
                            val mail = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support@montra.app")
                                putExtra(Intent.EXTRA_SUBJECT, "Montra Feedback")
                            }
                            runCatching { context.startActivity(mail) }
                        }
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Info,
                        title = s.menuAboutMontra,
                        trailing = "v1.0",
                        onClick = onOpenPrivacyPolicy
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MontraColors.SlipRose)
                    ) {
                        Text(s.deleteAllDataBtn)
                    }
                }

                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }

    if (showEditProfile) {
        var nameInput by remember(state.settings) { mutableStateOf(state.settings.displayName) }
        var taglineInput by remember(state.settings) { mutableStateOf(state.settings.profileTagline) }
        var avatarInput by remember(state.settings) { mutableStateOf(state.settings.avatarKey) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text(s.editProfileTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(30) },
                        label = { Text(s.yourNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = taglineInput,
                        onValueChange = { taglineInput = it.take(48) },
                        label = { Text(s.personalMottoLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(s.avatarEmblemLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("sprout", "leaf", "sun", "lotus", "spark").forEach { key ->
                            val selected = key == avatarInput
                            IconButton(
                                onClick = { avatarInput = key },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            ) {
                                Icon(
                                    MontraIcons.resolve(key),
                                    contentDescription = key,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateProfile(nameInput, taglineInput, avatarInput)
                    showEditProfile = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text(s.cancel) }
            }
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(s.localPinTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (state.settings.appLockEnabled) s.pinActivePrompt else s.pinSetupPrompt,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text(s.pinInputLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setPinLock(true, pinInput)
                        showPinDialog = false
                    },
                    enabled = pinInput.length == 4
                ) { Text(s.enablePinBtn) }
            },
            dismissButton = {
                Row {
                    if (state.settings.appLockEnabled) {
                        TextButton(onClick = {
                            viewModel.setPinLock(false, null)
                            showPinDialog = false
                        }) { Text(s.disable) }
                    }
                    TextButton(onClick = { showPinDialog = false }) { Text(s.cancel) }
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(s.deleteAllConfirmTitle) },
            text = { Text(s.deleteAllConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteAllData(onDeletedAllData)
                    }
                ) { Text(s.deleteEverythingBtn, color = MontraColors.SlipRose) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    trailing: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = MontraSpacing.md, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (!trailing.isNullOrBlank()) {
            Text(
                trailing,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = MontraSpacing.md),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    )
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
