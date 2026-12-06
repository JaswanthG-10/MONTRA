package com.montra.app.feature.stats

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraSpacing
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onOpenHabitDetail: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingExportIsCsv by remember { mutableStateOf(true) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            viewModel.buildExportPayload(pendingExportIsCsv) { payload ->
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(payload) }
                statusBanner = if (pendingExportIsCsv) "Exported CSV history." else "Exported JSON snapshot."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                actions = {
                    TextButton(onClick = {
                        pendingExportIsCsv = true
                        exportLauncher.launch("montra-habits.csv")
                    }) { Text("CSV") }
                    TextButton(onClick = {
                        pendingExportIsCsv = false
                        exportLauncher.launch("montra-backup.json")
                    }) { Text("JSON") }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MontraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            statusBanner?.let { msg ->
                item {
                    MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(msg, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)) {
                    SummaryBox("Today", "${(state.overall.dailyRate * 100).toInt()}%", Modifier.weight(1f))
                    SummaryBox("7 Days", "${(state.overall.weeklyRate * 100).toInt()}%", Modifier.weight(1f))
                    SummaryBox("30 Days", "${(state.overall.monthlyRate * 100).toInt()}%", Modifier.weight(1f))
                }
            }

            item {
                MontraCard {
                    val bestDay = state.overall.bestDayOfWeek
                        ?.getDisplayName(TextStyle.FULL, Locale.getDefault()) ?: "—"
                    Text("Highlights", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Best day of week: $bestDay (${(state.overall.bestDayRate * 100).toInt()}%)")
                    Text("Most consistent: ${state.overall.mostConsistentHabitName ?: "—"}")
                    Text("Total check-ins: ${state.overall.totalCheckIns} · Focus time: ${state.totalFocusMinutes} min")
                }
            }

            item {
                Text("HABIT BREAKDOWN", style = MaterialTheme.typography.labelSmall)
            }

            items(state.habitRows, key = { it.habit.id }) { row ->
                MontraCard(modifier = Modifier.clickable { onOpenHabitDetail(row.habit.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Icon(
                            imageVector = MontraIcons.resolve(row.habit.iconKey),
                            contentDescription = null,
                            tint = MontraAccents.habitTint(row.habit.colorToken)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.habit.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${row.currentStreak}d streak · Best ${row.bestStreak}d · ${(row.completionRate * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Open habit stats")
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text("ACHIEVEMENT MEDALS", style = MaterialTheme.typography.labelSmall)
            }

            items(state.achievements, key = { it.id }) { medal ->
                MontraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
                    ) {
                        Icon(
                            imageVector = if (medal.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = if (medal.isUnlocked) "Unlocked" else "Locked",
                            tint = if (medal.isUnlocked) MontraColors.AmberSand else MaterialTheme.colorScheme.outline
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(medal.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                medal.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBox(label: String, value: String, modifier: Modifier = Modifier) {
    MontraCard(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
