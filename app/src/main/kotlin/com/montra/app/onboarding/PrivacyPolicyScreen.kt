package com.montra.app.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.components.MontraBotanicalBackdrop
import com.montra.app.core.designsystem.components.MontraBrandLogo
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.components.MontraLogoVariant
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.ui.LocalStrings

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val s = LocalStrings.current

    MontraBotanicalBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back)
                }
                Text(s.aboutPrivacyTitle, style = MaterialTheme.typography.headlineSmall)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MontraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
            ) {
                MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MontraBrandLogo(
                            variant = MontraLogoVariant.CompactLeaf,
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(s.allFeaturesFreeTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(s.allFeaturesFreeBody, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                MontraCard {
                    Text(s.privacyCommitmentHeading, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(s.privacyPoint1, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(s.privacyPoint2, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(s.privacyPoint3, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(s.privacyPoint4, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
