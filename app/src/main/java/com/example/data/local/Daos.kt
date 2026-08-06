package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserByIdFlow(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE referralCode = :code LIMIT 1")
    suspend fun getUserByReferralCode(code: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY totalEarningsUsd DESC LIMIT 50")
    fun getLeaderboardUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY joinedDateMillis DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET walletBalanceUsd = walletBalanceUsd + :amount, totalEarningsUsd = totalEarningsUsd + :amount, todayEarningsUsd = todayEarningsUsd + :amount, completedTasksCount = completedTasksCount + 1 WHERE id = :userId")
    suspend fun addEarnings(userId: Long, amount: Double)

    @Query("UPDATE users SET walletBalanceUsd = walletBalanceUsd - :amount WHERE id = :userId AND walletBalanceUsd >= :amount")
    suspend fun deductBalance(userId: Long, amount: Double): Int

    @Query("UPDATE users SET walletBalanceUsd = walletBalanceUsd + :amount WHERE id = :userId")
    suspend fun refundBalance(userId: Long, amount: Double)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun getTransactionsForUser(userId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC LIMIT 100")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
}

@Dao
interface WithdrawalDao {
    @Query("SELECT * FROM withdrawal_requests WHERE userId = :userId ORDER BY requestedDateMillis DESC")
    fun getWithdrawalsForUser(userId: Long): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests ORDER BY requestedDateMillis DESC")
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawalById(id: String): WithdrawalRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(request: WithdrawalRequestEntity)

    @Update
    suspend fun updateWithdrawal(request: WithdrawalRequestEntity)
}

@Dao
interface SurveyDao {
    @Query("SELECT * FROM surveys ORDER BY rewardUsd DESC")
    fun getSurveysFlow(): Flow<List<SurveyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurveys(surveys: List<SurveyEntity>)

    @Query("UPDATE surveys SET isCompleted = 1 WHERE id = :surveyId")
    suspend fun markSurveyCompleted(surveyId: String)
}

@Dao
interface OfferDao {
    @Query("SELECT * FROM offers ORDER BY rewardUsd DESC")
    fun getOffersFlow(): Flow<List<OfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<OfferEntity>)

    @Query("UPDATE offers SET isClaimed = 1 WHERE id = :offerId")
    suspend fun markOfferClaimed(offerId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun getNotificationsForUser(userId: Long): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: Long)
}
