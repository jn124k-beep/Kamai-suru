package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.SurveyEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawalRequestEntity
import com.example.model.AccountStatus
import com.example.model.OfferCategory
import com.example.model.OfferProvider
import com.example.model.SurveyProvider
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

class RewardHubRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val transactionDao = db.transactionDao()
    private val withdrawalDao = db.withdrawalDao()
    private val surveyDao = db.surveyDao()
    private val offerDao = db.offerDao()
    private val notificationDao = db.notificationDao()

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        // Seed default Admin user if none exists
        val adminUser = userDao.getUserByEmail("admin@rewardhub.pro")
        if (adminUser == null) {
            userDao.insertUser(
                UserEntity(
                    email = "admin@rewardhub.pro",
                    name = "System Administrator",
                    phone = "+1 800 555 0199",
                    country = "United States",
                    profilePhotoAvatar = "avatar_admin",
                    referralCode = "RWD-ADMIN1",
                    passwordHash = hashPassword("admin123"),
                    walletBalanceUsd = 1250.00,
                    totalEarningsUsd = 5400.00,
                    isAdmin = true
                )
            )
        }

        // Seed default demo user if none exists
        val demoUser = userDao.getUserByEmail("demo@rewardhub.pro")
        if (demoUser == null) {
            val demoId = userDao.insertUser(
                UserEntity(
                    email = "demo@rewardhub.pro",
                    name = "Alex Vance",
                    phone = "+1 415 892 3011",
                    country = "United States",
                    profilePhotoAvatar = "avatar_1",
                    referralCode = "RWD-ALEX88",
                    passwordHash = hashPassword("password123"),
                    walletBalanceUsd = 28.50,
                    totalEarningsUsd = 64.20,
                    todayEarningsUsd = 4.50,
                    completedTasksCount = 14,
                    referralEarningsUsd = 6.00,
                    dailyCheckInStreak = 3
                )
            )

            // Seed initial transactions for demo user
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "TX-INIT-001",
                    userId = demoId,
                    timestampMillis = System.currentTimeMillis() - 86400000L * 4,
                    amountUsd = 5.00,
                    type = TransactionType.WELCOME_BONUS,
                    status = TransactionStatus.SUCCESS,
                    providerName = "RewardHub",
                    remarks = "Sign-up Welcome Bonus"
                )
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "TX-INIT-002",
                    userId = demoId,
                    timestampMillis = System.currentTimeMillis() - 86400000L * 3,
                    amountUsd = 3.20,
                    type = TransactionType.SURVEY,
                    status = TransactionStatus.SUCCESS,
                    providerName = "CPX Research",
                    remarks = "Consumer Tech Preferences Survey"
                )
            )
            transactionDao.insertTransaction(
                TransactionEntity(
                    id = "TX-INIT-003",
                    userId = demoId,
                    timestampMillis = System.currentTimeMillis() - 86400000L * 2,
                    amountUsd = 8.50,
                    type = TransactionType.OFFERWALL,
                    status = TransactionStatus.SUCCESS,
                    providerName = "AdGate Media",
                    remarks = "Completed Quest Level 15 in CyberKnights"
                )
            )

            // Seed sample notification
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = demoId,
                    title = "Welcome to RewardHub Pro!",
                    message = "Your $5.00 welcome bonus has been credited to your permanent wallet.",
                    type = "WELCOME"
                )
            )
        }

        // Seed Surveys
        val existingSurveys = surveyDao.getSurveysFlow().firstOrNull() ?: emptyList()
        if (existingSurveys.isEmpty()) {
            surveyDao.insertSurveys(
                listOf(
                    SurveyEntity("SRV-101", "Global Streaming Habits 2026", SurveyProvider.CPX_RESEARCH, 3.50, 8, "Entertainment"),
                    SurveyEntity("SRV-102", "Mobile Gaming Trends & In-App Purchases", SurveyProvider.POLLFISH, 2.25, 5, "Gaming"),
                    SurveyEntity("SRV-103", "AI Software Adoption in Enterprise", SurveyProvider.BITLABS, 4.80, 12, "Technology"),
                    SurveyEntity("SRV-104", "Daily Coffee & Beverage Choices", SurveyProvider.TAP_RESEARCH, 1.20, 3, "Consumer Goods"),
                    SurveyEntity("SRV-105", "Fintech & Digital Banking Study", SurveyProvider.CPX_RESEARCH, 3.90, 10, "Finance"),
                    SurveyEntity("SRV-106", "EV Vehicles & Green Energy Perception", SurveyProvider.POLLFISH, 2.75, 7, "Automotive")
                )
            )
        }

        // Seed Offers
        val existingOffers = offerDao.getOffersFlow().firstOrNull() ?: emptyList()
        if (existingOffers.isEmpty()) {
            offerDao.insertOffers(
                listOf(
                    OfferEntity("OFR-201", "CyberKnights 3D: Reach HQ Level 10", "Install game and reach Town Center HQ Level 10 within 7 days.", OfferProvider.ADGATE_MEDIA, OfferCategory.GAME_MILESTONE, 12.50, 3, badgeText = "HOT REWARD"),
                    OfferEntity("OFR-202", "CryptoVault Pro: Register & Verify ID", "Create a free account and complete basic identity verification.", OfferProvider.OFFERTORO, OfferCategory.SIGNUP, 8.00, 2, badgeText = "QUICK EASY"),
                    OfferEntity("OFR-203", "FitPulse Tracker: 7-Day Free Trial", "Start a 7-day trial. Can cancel anytime before billing.", OfferProvider.AYET_STUDIOS, OfferCategory.FREE_TRIAL, 6.50, 1, badgeText = "HIGH RATE"),
                    OfferEntity("OFR-204", "NordVPN Security: Install & Open App", "Download application and run first quick connection check.", OfferProvider.LOOTABLY, OfferCategory.APP_INSTALL, 1.80, 1, badgeText = "INSTANT"),
                    OfferEntity("OFR-205", "Fantasy Conquest: Clear Castle Dungeon 3", "Battle through Castle Dungeon stage 3.", OfferProvider.ADGATE_MEDIA, OfferCategory.GAME_MILESTONE, 15.00, 4, badgeText = "EPIC PAY")
                )
            )
        }
    }

    // AUTHENTICATION & SECURITY
    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email.lowercase().trim())
    }

    fun getUserFlow(userId: Long): Flow<UserEntity?> = userDao.getUserByIdFlow(userId)

    suspend fun registerUser(
        name: String,
        email: String,
        phone: String,
        country: String,
        password: String,
        referredByCode: String?
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.lowercase().trim()
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return@withContext Result.failure(Exception("An account with this email already exists."))
        }

        val generatedReferralCode = "RWD-${cleanEmail.take(3).uppercase()}${Random.nextInt(1000, 9999)}"
        val newUserId = userDao.insertUser(
            UserEntity(
                name = name.trim(),
                email = cleanEmail,
                phone = phone.trim(),
                country = country.trim(),
                passwordHash = hashPassword(password),
                referralCode = generatedReferralCode,
                walletBalanceUsd = 5.00, // $5.00 Welcome Bonus
                totalEarningsUsd = 5.00,
                todayEarningsUsd = 0.00
            )
        )

        val createdUser = userDao.getUserById(newUserId)!!

        // Record welcome transaction
        transactionDao.insertTransaction(
            TransactionEntity(
                id = "TX-WEL-${UUID.randomUUID().toString().take(8)}",
                userId = newUserId,
                amountUsd = 5.00,
                type = TransactionType.WELCOME_BONUS,
                status = TransactionStatus.SUCCESS,
                providerName = "RewardHub",
                remarks = "Sign-up Welcome Bonus"
            )
        )

        // Handle referral code processing if provided
        if (!referredByCode.isNullOrBlank()) {
            val referrer = userDao.getUserByReferralCode(referredByCode.trim().uppercase())
            if (referrer != null) {
                // Grant $1.00 bonus to referrer
                userDao.addEarnings(referrer.id, 1.00)
                transactionDao.insertTransaction(
                    TransactionEntity(
                        id = "TX-REF-${UUID.randomUUID().toString().take(8)}",
                        userId = referrer.id,
                        amountUsd = 1.00,
                        type = TransactionType.REFERRAL_BONUS,
                        status = TransactionStatus.SUCCESS,
                        providerName = "Referral System",
                        remarks = "Referral Bonus for inviting ${name.trim()}"
                    )
                )
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = referrer.id,
                        title = "Referral Bonus Earned!",
                        message = "You earned $1.00 for inviting ${name.trim()}!",
                        type = "REFERRAL"
                    )
                )
            }
        }

        Result.success(createdUser)
    }

    suspend fun loginUser(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.lowercase().trim()
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return@withContext Result.failure(Exception("Invalid email or password."))

        if (user.accountStatus == AccountStatus.LOCKED) {
            return@withContext Result.failure(Exception("Account is locked due to security rules. Contact support."))
        }

        if (user.failedLoginAttempts >= 5) {
            userDao.updateUser(user.copy(accountStatus = AccountStatus.LOCKED))
            return@withContext Result.failure(Exception("Account locked after 5 failed login attempts."))
        }

        if (user.passwordHash != hashPassword(password)) {
            val updatedUser = user.copy(failedLoginAttempts = user.failedLoginAttempts + 1)
            userDao.updateUser(updatedUser)
            val remaining = 5 - updatedUser.failedLoginAttempts
            return@withContext Result.failure(Exception("Invalid password. $remaining attempts remaining before account lock."))
        }

        // Reset failed login attempts and update last login
        val updatedUser = user.copy(
            failedLoginAttempts = 0,
            lastLoginMillis = System.currentTimeMillis()
        )
        userDao.updateUser(updatedUser)

        Result.success(updatedUser)
    }

    suspend fun generateAndSendOtp(email: String): Result<String> = withContext(Dispatchers.IO) {
        val user = userDao.getUserByEmail(email.lowercase().trim())
            ?: return@withContext Result.failure(Exception("No account found with this email."))

        val otp = String.format("%06d", Random.nextInt(100000, 999999))
        val expiry = System.currentTimeMillis() + 600000L // 10 mins expiry

        userDao.updateUser(user.copy(otpCode = otp, otpExpiryMillis = expiry))
        Result.success(otp)
    }

    suspend fun verifyOtpAndResetPassword(email: String, otpCode: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        val user = userDao.getUserByEmail(email.lowercase().trim())
            ?: return@withContext Result.failure(Exception("Account not found."))

        if (user.otpCode != otpCode.trim()) {
            return@withContext Result.failure(Exception("Invalid 6-digit OTP code."))
        }

        if (user.otpExpiryMillis == null || System.currentTimeMillis() > user.otpExpiryMillis) {
            return@withContext Result.failure(Exception("OTP code has expired. Please request a new one."))
        }

        userDao.updateUser(
            user.copy(
                passwordHash = hashPassword(newPassword),
                otpCode = null,
                otpExpiryMillis = null,
                isEmailVerified = true
            )
        )
        Result.success(Unit)
    }

    // REWARD EVENT VERIFICATION & BACKEND CONFIRMATION
    suspend fun completeSurveyVerified(userId: Long, surveyId: String): Result<Double> = withContext(Dispatchers.IO) {
        val surveys = surveyDao.getSurveysFlow().firstOrNull() ?: emptyList()
        val survey = surveys.find { it.id == surveyId }
            ?: return@withContext Result.failure(Exception("Survey not found or expired."))

        if (survey.isCompleted) {
            return@withContext Result.failure(Exception("You have already completed this survey."))
        }

        // Perform backend verified completion callback simulation
        surveyDao.markSurveyCompleted(surveyId)
        userDao.addEarnings(userId, survey.rewardUsd)

        val txId = "TX-SRV-${UUID.randomUUID().toString().take(8).uppercase()}"
        transactionDao.insertTransaction(
            TransactionEntity(
                id = txId,
                userId = userId,
                amountUsd = survey.rewardUsd,
                type = TransactionType.SURVEY,
                status = TransactionStatus.SUCCESS,
                providerName = survey.provider.displayName,
                remarks = "Completed survey: ${survey.title}"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Survey Reward Credited!",
                message = "Earned $${String.format("%.2f", survey.rewardUsd)} from ${survey.provider.displayName}",
                type = "REWARD"
            )
        )

        Result.success(survey.rewardUsd)
    }

    suspend fun completeOfferVerified(userId: Long, offerId: String): Result<Double> = withContext(Dispatchers.IO) {
        val offers = offerDao.getOffersFlow().firstOrNull() ?: emptyList()
        val offer = offers.find { it.id == offerId }
            ?: return@withContext Result.failure(Exception("Offer not found."))

        if (offer.isClaimed) {
            return@withContext Result.failure(Exception("You have already claimed this offer."))
        }

        // Backend event verification callback
        offerDao.markOfferClaimed(offerId)
        userDao.addEarnings(userId, offer.rewardUsd)

        val txId = "TX-OFR-${UUID.randomUUID().toString().take(8).uppercase()}"
        transactionDao.insertTransaction(
            TransactionEntity(
                id = txId,
                userId = userId,
                amountUsd = offer.rewardUsd,
                type = TransactionType.OFFERWALL,
                status = TransactionStatus.SUCCESS,
                providerName = offer.provider.displayName,
                remarks = "Offer completion: ${offer.title}"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Offer Reward Credited!",
                message = "Earned $${String.format("%.2f", offer.rewardUsd)} from ${offer.provider.displayName}",
                type = "REWARD"
            )
        )

        Result.success(offer.rewardUsd)
    }

    suspend fun completeRewardedAdVerified(userId: Long, networkName: String, rewardAmount: Double): Result<Double> = withContext(Dispatchers.IO) {
        userDao.addEarnings(userId, rewardAmount)

        val txId = "TX-AD-${UUID.randomUUID().toString().take(8).uppercase()}"
        transactionDao.insertTransaction(
            TransactionEntity(
                id = txId,
                userId = userId,
                amountUsd = rewardAmount,
                type = TransactionType.REWARDED_AD,
                status = TransactionStatus.SUCCESS,
                providerName = networkName,
                remarks = "Watched Rewarded Video Ad"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Ad Reward Credited!",
                message = "Earned $${String.format("%.2f", rewardAmount)} for watching video ad.",
                type = "REWARD"
            )
        )

        Result.success(rewardAmount)
    }

    suspend fun claimDailyStreakBonus(userId: Long): Result<Double> = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId)
            ?: return@withContext Result.failure(Exception("User not found."))

        val now = System.currentTimeMillis()
        val lastCheckIn = user.lastCheckInDateMillis ?: 0L

        // Allow once per 20 hours
        if (now - lastCheckIn < 72000000L) {
            val hoursRemaining = ((72000000L - (now - lastCheckIn)) / 3600000L) + 1
            return@withContext Result.failure(Exception("Daily reward already claimed. Next check-in available in ~$hoursRemaining hrs."))
        }

        val newStreak = if (now - lastCheckIn > 172800000L) 1 else user.dailyCheckInStreak + 1
        val bonusAmount = 0.25 * newStreak

        userDao.updateUser(user.copy(dailyCheckInStreak = newStreak, lastCheckInDateMillis = now))
        userDao.addEarnings(userId, bonusAmount)

        val txId = "TX-STRK-${UUID.randomUUID().toString().take(8).uppercase()}"
        transactionDao.insertTransaction(
            TransactionEntity(
                id = txId,
                userId = userId,
                amountUsd = bonusAmount,
                type = TransactionType.DAILY_CHECKIN,
                status = TransactionStatus.SUCCESS,
                providerName = "RewardHub Daily",
                remarks = "Day $newStreak Check-in Bonus"
            )
        )

        Result.success(bonusAmount)
    }

    // WITHDRAWAL WORKFLOW
    suspend fun requestWithdrawal(
        userId: Long,
        amount: Double,
        method: WithdrawalMethod,
        destination: String
    ): Result<WithdrawalRequestEntity> = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId)
            ?: return@withContext Result.failure(Exception("User account not found."))

        if (amount < method.minAmountUsd) {
            return@withContext Result.failure(Exception("Minimum withdrawal for ${method.displayName} is $${String.format("%.2f", method.minAmountUsd)} USD."))
        }

        if (user.walletBalanceUsd < amount) {
            return@withContext Result.failure(Exception("Insufficient wallet balance. Current: $${String.format("%.2f", user.walletBalanceUsd)}"))
        }

        if (destination.isBlank()) {
            return@withContext Result.failure(Exception("Please enter a valid destination address or account."))
        }

        // Deduct balance to holding state
        val deducted = userDao.deductBalance(userId, amount)
        if (deducted <= 0) {
            return@withContext Result.failure(Exception("Failed to lock funds for withdrawal. Check balance."))
        }

        val wdId = "WD-${UUID.randomUUID().toString().take(8).uppercase()}"
        val request = WithdrawalRequestEntity(
            id = wdId,
            userId = userId,
            userEmail = user.email,
            userName = user.name,
            amountUsd = amount,
            method = method,
            accountDestination = destination.trim(),
            status = WithdrawalStatus.PENDING
        )

        withdrawalDao.insertWithdrawal(request)

        // Log transaction
        transactionDao.insertTransaction(
            TransactionEntity(
                id = "TX-$wdId",
                userId = userId,
                amountUsd = amount,
                type = TransactionType.WITHDRAWAL,
                status = TransactionStatus.PENDING,
                providerName = method.displayName,
                remarks = "Withdrawal request to ${destination.trim()}"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = userId,
                title = "Withdrawal Requested",
                message = "Your request for $${String.format("%.2f", amount)} via ${method.displayName} is now PENDING review.",
                type = "WITHDRAWAL"
            )
        )

        Result.success(request)
    }

    // ADMIN ACTIONS
    suspend fun approveWithdrawal(withdrawalId: String, adminRemarks: String): Result<Unit> = withContext(Dispatchers.IO) {
        val request = withdrawalDao.getWithdrawalById(withdrawalId)
            ?: return@withContext Result.failure(Exception("Withdrawal request not found."))

        if (request.status != WithdrawalStatus.PENDING) {
            return@withContext Result.failure(Exception("This request has already been processed."))
        }

        val updated = request.copy(
            status = WithdrawalStatus.COMPLETED,
            processedDateMillis = System.currentTimeMillis(),
            adminRemarks = adminRemarks
        )
        withdrawalDao.updateWithdrawal(updated)

        // Update corresponding transaction status to SUCCESS
        transactionDao.insertTransaction(
            TransactionEntity(
                id = "TX-${request.id}",
                userId = request.userId,
                amountUsd = request.amountUsd,
                type = TransactionType.WITHDRAWAL,
                status = TransactionStatus.SUCCESS,
                providerName = request.method.displayName,
                remarks = "Approved & Completed by Admin. Ref: $withdrawalId"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = request.userId,
                title = "Withdrawal Approved & Sent!",
                message = "Your withdrawal of $${String.format("%.2f", request.amountUsd)} via ${request.method.displayName} has been COMPLETED.",
                type = "WITHDRAWAL"
            )
        )

        Result.success(Unit)
    }

    suspend fun rejectWithdrawal(withdrawalId: String, reason: String): Result<Unit> = withContext(Dispatchers.IO) {
        val request = withdrawalDao.getWithdrawalById(withdrawalId)
            ?: return@withContext Result.failure(Exception("Withdrawal request not found."))

        if (request.status != WithdrawalStatus.PENDING) {
            return@withContext Result.failure(Exception("This request has already been processed."))
        }

        val updated = request.copy(
            status = WithdrawalStatus.REJECTED,
            processedDateMillis = System.currentTimeMillis(),
            adminRemarks = reason
        )
        withdrawalDao.updateWithdrawal(updated)

        // REFUND THE BALANCES TO USER WALLET!
        userDao.refundBalance(request.userId, request.amountUsd)

        // Update transaction status to FAILED and add refund log
        transactionDao.insertTransaction(
            TransactionEntity(
                id = "TX-REFUND-${request.id}",
                userId = request.userId,
                amountUsd = request.amountUsd,
                type = TransactionType.REFUND_WITHDRAWAL,
                status = TransactionStatus.SUCCESS,
                providerName = request.method.displayName,
                remarks = "Withdrawal Rejected. $${String.format("%.2f", request.amountUsd)} refunded to wallet. Reason: $reason"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = request.userId,
                title = "Withdrawal Rejected & Refunded",
                message = "Withdrawal request $withdrawalId was rejected ($reason). $${String.format("%.2f", request.amountUsd)} has been refunded to your wallet.",
                type = "WITHDRAWAL"
            )
        )

        Result.success(Unit)
    }

    suspend fun setUserAccountStatus(userId: Long, newStatus: AccountStatus): Result<Unit> = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId)
            ?: return@withContext Result.failure(Exception("User not found."))
        userDao.updateUser(user.copy(accountStatus = newStatus, failedLoginAttempts = 0))
        Result.success(Unit)
    }

    // READ FLOWS FOR UI
    fun getTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> = transactionDao.getTransactionsForUser(userId)
    fun getWithdrawalsForUser(userId: Long): Flow<List<WithdrawalRequestEntity>> = withdrawalDao.getWithdrawalsForUser(userId)
    fun getSurveysFlow(): Flow<List<SurveyEntity>> = surveyDao.getSurveysFlow()
    fun getOffersFlow(): Flow<List<OfferEntity>> = offerDao.getOffersFlow()
    fun getNotificationsForUser(userId: Long): Flow<List<NotificationEntity>> = notificationDao.getNotificationsForUser(userId)
    fun getLeaderboard(): Flow<List<UserEntity>> = userDao.getLeaderboardUsers()
    fun getAllUsersFlow(): Flow<List<UserEntity>> = userDao.getAllUsersFlow()
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>> = withdrawalDao.getAllWithdrawalsFlow()
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactionsFlow()

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(("RH_SALT_2026_" + password).toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
