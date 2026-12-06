package com.montra.app.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.montra.app.core.domain.repository.BillingRepository
import com.montra.app.core.domain.repository.PremiumEntitlement
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

object MontraSkus {
    const val SUB_MONTHLY = "montra_premium_monthly"
    const val SUB_YEARLY = "montra_premium_yearly"
    const val INAPP_LIFETIME = "montra_premium_lifetime"
}

data class MontraOffer(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val trialSummary: String? = null,
    val productDetails: ProductDetails? = null
)

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context
) : BillingRepository, PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _entitlement = MutableStateFlow<PremiumEntitlement>(PremiumEntitlement.Free)
    override val entitlement: StateFlow<PremiumEntitlement> = _entitlement.asStateFlow()

    private val _offers = MutableStateFlow<List<MontraOffer>>(emptyList())
    val offers: StateFlow<List<MontraOffer>> = _offers.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun connectAndQuery() {
        if (billingClient.isReady) {
            scope.launch {
                refreshEntitlements()
                queryOffers()
            }
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    scope.launch {
                        refreshEntitlements()
                        queryOffers()
                    }
                }
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    override suspend fun refreshEntitlements() {
        if (!billingClient.isReady) return

        val subResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        )
        val inAppResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        )

        val lifetimePurchase = inAppResult.purchasesList.firstOrNull {
            it.purchaseState == Purchase.PurchaseState.PURCHASED &&
                it.products.contains(MontraSkus.INAPP_LIFETIME)
        }
        if (lifetimePurchase != null) {
            acknowledgeIfNeeded(lifetimePurchase)
            _entitlement.value = PremiumEntitlement.Premium(MontraSkus.INAPP_LIFETIME, isLifetime = true)
            return
        }

        val activeSub = subResult.purchasesList.firstOrNull {
            it.purchaseState == Purchase.PurchaseState.PURCHASED &&
                (it.products.contains(MontraSkus.SUB_MONTHLY) || it.products.contains(MontraSkus.SUB_YEARLY))
        }
        if (activeSub != null) {
            acknowledgeIfNeeded(activeSub)
            _entitlement.value = PremiumEntitlement.Premium(activeSub.products.first(), isLifetime = false)
            return
        }

        _entitlement.value = PremiumEntitlement.Free
    }

    private suspend fun queryOffers() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(MontraSkus.SUB_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(MontraSkus.SUB_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(MontraSkus.INAPP_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        val subDetails = billingClient.queryProductDetails(subsParams).productDetailsList.orEmpty()
        val inAppDetails = billingClient.queryProductDetails(inAppParams).productDetailsList.orEmpty()

        val list = mutableListOf<MontraOffer>()
        subDetails.forEach { pd ->
            val offer = pd.subscriptionOfferDetails?.firstOrNull()
            val price = offer?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice ?: ""
            val hasTrial = offer?.pricingPhases?.pricingPhaseList?.any { it.priceAmountMicros == 0L } == true
            list.add(
                MontraOffer(
                    productId = pd.productId,
                    title = pd.name,
                    formattedPrice = price,
                    trialSummary = if (hasTrial) "Includes 7-day free trial" else null,
                    productDetails = pd
                )
            )
        }
        inAppDetails.forEach { pd ->
            val price = pd.oneTimePurchaseOfferDetails?.formattedPrice ?: ""
            list.add(
                MontraOffer(
                    productId = pd.productId,
                    title = pd.name,
                    formattedPrice = price,
                    trialSummary = "Pay once, own forever",
                    productDetails = pd
                )
            )
        }
        _offers.value = list
    }

    fun launchPurchase(activity: Activity, offer: MontraOffer): BillingResult? {
        val details = offer.productDetails ?: return null
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return null
            paramsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        return billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK && !purchases.isNullOrEmpty()) {
            scope.launch {
                purchases.forEach { acknowledgeIfNeeded(it) }
                refreshEntitlements()
            }
        }
    }

    private suspend fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
            billingClient.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
            )
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {
    @Binds
    @Singleton
    abstract fun bindBillingRepository(impl: BillingManager): BillingRepository
}
