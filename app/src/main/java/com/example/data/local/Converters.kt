package com.example.data.local

import androidx.room.TypeConverter
import com.example.model.AccountStatus
import com.example.model.OfferCategory
import com.example.model.OfferProvider
import com.example.model.SurveyProvider
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalStatus

class RoomConverters {
    @TypeConverter
    fun fromAccountStatus(value: AccountStatus): String = value.name

    @TypeConverter
    fun toAccountStatus(value: String): AccountStatus = runCatching { AccountStatus.valueOf(value) }.getOrDefault(AccountStatus.ACTIVE)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = runCatching { TransactionType.valueOf(value) }.getOrDefault(TransactionType.SURVEY)

    @TypeConverter
    fun fromTransactionStatus(value: TransactionStatus): String = value.name

    @TypeConverter
    fun toTransactionStatus(value: String): TransactionStatus = runCatching { TransactionStatus.valueOf(value) }.getOrDefault(TransactionStatus.SUCCESS)

    @TypeConverter
    fun fromWithdrawalStatus(value: WithdrawalStatus): String = value.name

    @TypeConverter
    fun toWithdrawalStatus(value: String): WithdrawalStatus = runCatching { WithdrawalStatus.valueOf(value) }.getOrDefault(WithdrawalStatus.PENDING)

    @TypeConverter
    fun fromWithdrawalMethod(value: WithdrawalMethod): String = value.name

    @TypeConverter
    fun toWithdrawalMethod(value: String): WithdrawalMethod = runCatching { WithdrawalMethod.valueOf(value) }.getOrDefault(WithdrawalMethod.PAYPAL)

    @TypeConverter
    fun fromSurveyProvider(value: SurveyProvider): String = value.name

    @TypeConverter
    fun toSurveyProvider(value: String): SurveyProvider = runCatching { SurveyProvider.valueOf(value) }.getOrDefault(SurveyProvider.CPX_RESEARCH)

    @TypeConverter
    fun fromOfferProvider(value: OfferProvider): String = value.name

    @TypeConverter
    fun toOfferProvider(value: String): OfferProvider = runCatching { OfferProvider.valueOf(value) }.getOrDefault(OfferProvider.ADGATE_MEDIA)

    @TypeConverter
    fun fromOfferCategory(value: OfferCategory): String = value.name

    @TypeConverter
    fun toOfferCategory(value: String): OfferCategory = runCatching { OfferCategory.valueOf(value) }.getOrDefault(OfferCategory.ALL)
}
