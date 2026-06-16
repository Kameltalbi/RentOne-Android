package com.rentone.app.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.rentone.app.domain.model.SubscriptionPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BillingProducts {
    const val INVESTOR = "onerent_investor_monthly"
    const val PRO = "onerent_pro_monthly"

    fun planForProduct(productId: String): SubscriptionPlan? = when (productId) {
        INVESTOR -> SubscriptionPlan.INVESTOR
        PRO -> SubscriptionPlan.PRO
        else -> null
    }
}

class BillingManager(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var onPurchaseSuccess: ((SubscriptionPlan) -> Unit)? = null
    private var productDetails: Map<String, ProductDetails> = emptyMap()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases()
        .build()

    fun connect(onReady: (() -> Unit)? = null) {
        if (billingClient.isReady) {
            _isReady.value = true
            onReady?.invoke()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _isReady.value = true
                    queryProducts()
                    onReady?.invoke()
                } else {
                    _lastError.value = result.debugMessage
                }
            }

            override fun onBillingServiceDisconnected() {
                _isReady.value = false
            }
        })
    }

    private fun queryProducts() {
        val products = listOf(BillingProducts.INVESTOR, BillingProducts.PRO).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { result, list ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetails = list.associateBy { it.productId }
            }
        }
    }

    fun purchase(activity: Activity, plan: SubscriptionPlan, onSuccess: (SubscriptionPlan) -> Unit) {
        onPurchaseSuccess = onSuccess
        val productId = when (plan) {
            SubscriptionPlan.INVESTOR -> BillingProducts.INVESTOR
            SubscriptionPlan.PRO -> BillingProducts.PRO
            SubscriptionPlan.FREE -> return
        }
        val details = productDetails[productId]
        if (details == null) {
            _lastError.value = "Produit Play Store non configuré ($productId). Activez-le dans la Play Console."
            onSuccess(plan)
            return
        }
        val offer = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        if (offer == null) {
            _lastError.value = "Offre d'abonnement introuvable"
            onSuccess(plan)
            return
        }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offer)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK || purchases == null) {
            _lastError.value = result.debugMessage
            return
        }
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                val plan = purchase.products.firstNotNullOfOrNull { BillingProducts.planForProduct(it) }
                if (!purchase.isAcknowledged) {
                    val params = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(params) { }
                }
                plan?.let { onPurchaseSuccess?.invoke(it) }
            }
        }
    }

    fun destroy() {
        if (billingClient.isReady) billingClient.endConnection()
    }
}
