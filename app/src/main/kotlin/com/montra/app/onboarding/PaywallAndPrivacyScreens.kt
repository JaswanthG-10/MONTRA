package com.montra.app.onboarding

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.montra.app.core.billing.BillingManager
import com.montra.app.core.billing.MontraOffer
import com.montra.app.core.billing.MontraSkus
import com.montra.app.core.designsystem.components.MontraCard
import com.montra.app.core.designsystem.icons.MontraHorizonMark
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.repository.PremiumEntitlement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingManager: BillingManager
) : ViewModel() {
    val entitlement = billingManager.entitlement
    val offers = billingManager.offers

    fun purchase(activity: Activity, offer: MontraOffer) {
        billingManager.launchPurchase(activity, offer)
    }

    fun restore() {
        viewModelScope.launch { billingManager.refreshEntitlements() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    onBack: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val entitlement by viewModel.entitlement.collectAsStateWithLifecycle()
    val liveOffers by viewModel.offers.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    val fallbackOffers = remember {
        listOf(
            MontraOffer(MontraSkus.SUB_YEARLY, "Annual", "$24.99 / year", "7-day free trial"),
            MontraOffer(MontraSkus.SUB_MONTHLY, "Monthly", "$3.99 / month", null),
            MontraOffer(MontraSkus.INAPP_LIFETIME, "Lifetime", "$49.99 once", "Pay once, own forever")
        )
    }
    val displayOffers = liveOffers.ifEmpty { fallbackOffers }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Montra Premium") },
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
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MontraHorizonMark(size = 64.dp)
            Text("Grow without limits. Still zero ads.", style = MaterialTheme.typography.headlineSmall)

            if (entitlement is PremiumEntitlement.Premium) {
                MontraCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text("You already have Montra Premium active. Thank you for supporting calm software!")
                }
            }

            MontraCard {
                listOf(
                    "Unlimited active habits (Free includes up to 5)",
                    "All 11+ 30-Day Guided Journeys",
                    "All calm accent palettes & themes",
                    "Full ambient soundscapes (Ocean, Forest, Brown Noise)",
                    "Cloud backup access when Phase 2 launches"
                ).forEach { perk ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(perk, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            displayOffers.forEach { offer ->
                MontraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(offer.title, style = MaterialTheme.typography.titleMedium)
                            offer.trialSummary?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Button(
                            onClick = { activity?.let { viewModel.purchase(it, offer) } },
                            enabled = offer.productDetails != null
                        ) {
                            Text(offer.formattedPrice)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = viewModel::restore) { Text("Restore Purchases") }
                TextButton(onClick = onOpenPrivacyPolicy) { Text("Privacy Policy") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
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
            verticalArrangement = Arrangement.spacedBy(MontraSpacing.sm)
        ) {
            Text("Montra Privacy Commitment", style = MaterialTheme.typography.titleMedium)
            Text(
                "1. Offline-First Storage: Your habits, check-ins, focus sessions, tasks, and personal mantras are stored locally on your device in an app-private SQLite database.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "2. No Ads or Behavioral Tracking: Montra contains zero third-party ad SDKs and does not sell or share your personal routines.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "3. Backups & Billing: Local backups are written only to destinations you explicitly pick via Android's file picker. Subscription and lifetime purchases are processed securely through Google Play Billing.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "4. Full Control: You can export your history as CSV/JSON or permanently delete all local data anytime in Settings.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
