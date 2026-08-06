package com.example.model

enum class AccountStatus {
    ACTIVE,
    UNVERIFIED,
    LOCKED
}

enum class TransactionType {
    WELCOME_BONUS,
    DAILY_CHECKIN,
    SURVEY,
    OFFERWALL,
    REWARDED_AD,
    REFERRAL_BONUS,
    WITHDRAWAL,
    REFUND_WITHDRAWAL
}

enum class TransactionStatus {
    SUCCESS,
    PENDING,
    FAILED,
    UNDER_REVIEW,
    PROCESSING,
    REVERSED,
    REFUNDED
}

enum class WithdrawalStatus(val displayName: String) {
    CREATED("Created"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    PROCESSING("Processing"),
    PROVIDER_PENDING("Provider Pending"),
    SUCCESS("Success"),
    FAILED("Failed"),
    REVERSED("Reversed"),
    REFUNDED("Refunded"),
    CANCELED("Canceled"),
    LEGACY_REVIEW_REQUIRED("Legacy Review Required"),

    // Legacy status aliases for backwards compatibility
    PENDING("Pending"),
    REJECTED("Rejected"),
    COMPLETED("Completed")
}

enum class WithdrawalMethod(val displayName: String, val minAmountUsd: Double, val feeUsd: Double, val iconName: String) {
    PAYPAL("PayPal USD Payout", 5.0, 0.25, "paypal"),
    CRYPTO_USDT("Crypto USDT", 10.0, 1.00, "crypto"),
    BANK_TRANSFER("Wire Bank Transfer", 25.0, 2.50, "bank"),
    AMAZON_GIFT_CARD("Amazon eGift Card", 5.0, 0.00, "amazon"),
    GOOGLE_PLAY_CARD("Google Play Code", 5.0, 0.00, "googleplay")
}

enum class CryptoNetwork(val code: String, val displayName: String, val feeUsdt: Double, val memoRequired: Boolean) {
    TRC20("TRC20", "TRON (TRC-20)", 1.0, false),
    BEP20("BEP20", "BNB Smart Chain (BEP-20)", 0.5, false),
    ERC20("ERC20", "Ethereum (ERC-20)", 3.5, false)
}

data class CryptoQuote(
    val quoteId: String,
    val usdAmount: Double,
    val usdToUsdtRate: Double,
    val grossUsdtAmount: Double,
    val networkFeeUsdt: Double,
    val netUsdtAmount: Double,
    val network: CryptoNetwork,
    val expiresAtMillis: Long
)

enum class SurveyProvider(val displayName: String, val rating: Double, val logoColorHex: String) {
    CPX_RESEARCH("CPX Research", 4.9, "#06B6D4"),
    POLLFISH("Pollfish Global", 4.8, "#8B5CF6"),
    BITLABS("BitLabs Surveys", 4.7, "#10B981"),
    TAP_RESEARCH("TapResearch", 4.6, "#F59E0B")
}

enum class OfferProvider(val displayName: String, val activeOffersCount: Int) {
    ADGATE_MEDIA("AdGate Media", 42),
    OFFERTORO("OfferToro Premium", 35),
    AYET_STUDIOS("ayeT-Studios", 28),
    LOOTABLY("Lootably Rewards", 19)
}

enum class OfferCategory(val label: String) {
    ALL("All Offers"),
    APP_INSTALL("App Install"),
    GAME_MILESTONE("Game Quest"),
    SIGNUP("Quick Signup"),
    FREE_TRIAL("Free Trial")
}

