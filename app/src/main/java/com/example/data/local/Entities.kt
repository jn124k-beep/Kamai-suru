package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AccountStatus
import com.example.model.OfferCategory
import com.example.model.OfferProvider
import com.example.model.SurveyProvider
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalStatus

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val name: String,
    val phone: String,
    val country: String,
    val profilePhotoAvatar: String = "avatar_1",
    val referralCode: String,
    val passwordHash: String,
    val walletBalanceUsd: Double = 5.00, // $5.00 Welcome Sign-up reward
    val availableBalanceCents: Long = 500L, // Integer USD cents ($5.00 = 500 cents)
    val lockedBalanceCents: Long = 0L,     // Escrow locked cents
    val lifetimeEarningsCents: Long = 500L,
    val totalEarningsUsd: Double = 5.00,
    val todayEarningsUsd: Double = 0.00,
    val completedTasksCount: Int = 0,
    val referralEarningsUsd: Double = 0.00,
    val joinedDateMillis: Long = System.currentTimeMillis(),
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val isEmailVerified: Boolean = true,
    val otpCode: String? = null,
    val otpExpiryMillis: Long? = null,
    val failedLoginAttempts: Int = 0,
    val lastLoginMillis: Long? = null,
    val dailyCheckInStreak: Int = 0,
    val lastCheckInDateMillis: Long? = null,
    val isAdmin: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: Long,
    val timestampMillis: Long = System.currentTimeMillis(),
    val amountUsd: Double,
    val type: TransactionType,
    val status: TransactionStatus,
    val providerName: String,
    val remarks: String
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val userId: Long,
    val userEmail: String,
    val userName: String,
    val requestedDateMillis: Long = System.currentTimeMillis(),
    val processedDateMillis: Long? = null,
    val amountUsd: Double,
    val requestedAmountCents: Long = (amountUsd * 100).toLong(),
    val method: WithdrawalMethod,
    val accountDestination: String,
    val maskedDestination: String = if (accountDestination.length > 8) "${accountDestination.take(4)}...${accountDestination.takeLast(4)}" else accountDestination,
    val cryptoAsset: String? = null,
    val cryptoNetwork: String? = null,
    val memoOrTag: String? = null,
    val quotedRate: Double? = null,
    val quotedCryptoAmount: Double? = null,
    val netFeeUsd: Double? = null,
    val finalPayoutAmount: String? = null,
    val status: WithdrawalStatus = WithdrawalStatus.PENDING,
    val providerBatchId: String? = null,
    val providerItemId: String? = null,
    val providerWithdrawalId: String? = null,
    val blockchainTxHash: String? = null,
    val clientRequestId: String? = null,
    val failureReason: String? = null,
    val adminRemarks: String? = null
)

@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val provider: SurveyProvider,
    val rewardUsd: Double,
    val estimatedMinutes: Int,
    val category: String,
    val isCompleted: Boolean = false,
    val difficulty: String = "Easy"
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val provider: OfferProvider,
    val category: OfferCategory,
    val rewardUsd: Double,
    val stepsCount: Int = 1,
    val isClaimed: Boolean = false,
    val badgeText: String = "POPULAR"
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "REWARD"
)
