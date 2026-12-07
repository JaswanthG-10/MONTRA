package com.montra.app.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.SunriseHeroArtwork
import com.montra.app.core.designsystem.icons.MontraLeafMark
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.ui.LocalStrings

@Composable
fun OnboardingScreen(onFinish: (String) -> Unit) {
    val s = LocalStrings.current
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onFinish(name) }

    MontraBotanicalBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MontraSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MontraLeafMark(size = 26.dp)
                    Text(s.appName, style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = { onFinish(name) }) { Text(s.skip) }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.md)
            ) {
                SunriseHeroArtwork(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )

                when (page) {
                    0 -> {
                        Text(
                            s.onboardingHeadline,
                            style = MaterialTheme.typography.displaySmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            s.onboardingBody,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    1 -> {
                        Text(
                            s.onboardingNameTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        MontraCard {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it.take(30) },
                                label = { Text(s.onboardingNameQuestion) },
                                placeholder = { Text(s.onboardingNamePlaceholder) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    else -> {
                        Text(
                            s.onboardingNotifTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            s.onboardingNotifBody,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (page < 2) {
                    Button(
                        onClick = { page++ },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(s.continueBtn)
                    }
                } else {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onFinish(name)
                            }
                        },
                        shape = RoundedCornerShape(MontraSpacing.pillCorner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(s.enableRemindersStartBtn)
                    }
                    TextButton(
                        onClick = { onFinish(name) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.notNowBtn)
                    }
                }
            }
        }
    }
}
