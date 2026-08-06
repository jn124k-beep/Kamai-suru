package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawalRequestEntity
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalStatus
import com.example.ui.components.EmptyStatePlaceholder
import com.example.ui.components.StyledTextField
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletWithdrawalScreen(
    user: UserEntity,
    transactions: List<TransactionEntity>,
    withdrawals: List<WithdrawalRequestEntity>,
    onSubmitWithdrawal: (Double, WithdrawalMethod, String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(WithdrawalMethod.PAYPAL) }
    var destinationInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("5.00") }
    var historyTab by remember { mutableStateOf("ALL") }

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "PERMANENT USD WALLET & WITHDRAWALS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Balance Overview Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurfaceVariant)
                .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Available Balance", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$${String.format("%.2f", user.walletBalanceUsd)} USD",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldLight
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldSuccess.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verified", tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "No Fake Balance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "REQUEST WITHDRAWAL",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Method Selector Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(WithdrawalMethod.values()) { method ->
                val selected = selectedMethod == method
                Box(
                    modifier = Modifier
                        .testTag("method_chip_${method.name.lowercase()}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) EmeraldPrimary else DarkSurfaceVariant)
                        .border(1.dp, if (selected) EmeraldPrimary else DarkBorder, RoundedCornerShape(14.dp))
                        .clickable {
                            selectedMethod = method
                            amountInput = String.format("%.2f", method.minAmountUsd)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = method.displayName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.Black else TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Method Limits Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DarkSurface)
                .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Min Withdrawal: $${String.format("%.2f", selectedMethod.minAmountUsd)} USD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight
                )
                Text(
                    text = "Processing Fee: $${String.format("%.2f", selectedMethod.feeUsd)} USD",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        StyledTextField(
            value = destinationInput,
            onValueChange = { destinationInput = it },
            label = "Account / Destination (${selectedMethod.displayName})",
            leadingIcon = when (selectedMethod) {
                WithdrawalMethod.PAYPAL -> Icons.Default.Email
                WithdrawalMethod.CRYPTO_USDT -> Icons.Default.QrCode
                WithdrawalMethod.BANK_TRANSFER -> Icons.Default.AccountBalance
                else -> Icons.Default.Payment
            },
            testTag = "withdrawal_destination_input"
        )

        Spacer(modifier = Modifier.height(12.dp))

        StyledTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = "Withdrawal Amount ($ USD)",
            leadingIcon = Icons.Default.CurrencyExchange,
            testTag = "withdrawal_amount_input"
        )

        Spacer(modifier = Modifier.height(18.dp))

        val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
        val isValidAmount = parsedAmount >= selectedMethod.minAmountUsd && parsedAmount <= user.walletBalanceUsd

        Button(
            onClick = { onSubmitWithdrawal(parsedAmount, selectedMethod, destinationInput) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_withdrawal_btn"),
            enabled = isValidAmount && destinationInput.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(text = "SUBMIT WITHDRAWAL REQUEST", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TRANSACTION HISTORY & WORKFLOW",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.2.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "EARNINGS", "WITHDRAWALS").forEach { tab ->
                    val selected = historyTab == tab
                    Box(
                        modifier = Modifier
                            .testTag("history_filter_$tab")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) GoldPrimary else DarkSurfaceVariant)
                            .clickable { historyTab = tab }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tab,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.Black else TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (historyTab == "WITHDRAWALS") {
            if (withdrawals.isEmpty()) {
                EmptyStatePlaceholder(
                    title = "No Withdrawal Requests Yet",
                    description = "Your submitted withdrawal requests will be tracked here.",
                    icon = Icons.Default.History
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    withdrawals.forEach { wd ->
                        WithdrawalItemCard(wd, dateFormat)
                    }
                }
            }
        } else {
            val filteredTx = when (historyTab) {
                "EARNINGS" -> transactions.filter { it.type != TransactionType.WITHDRAWAL }
                else -> transactions
            }

            if (filteredTx.isEmpty()) {
                EmptyStatePlaceholder(
                    title = "No Transactions Found",
                    description = "Completed tasks and earnings will appear here.",
                    icon = Icons.Default.History
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredTx.forEach { tx ->
                        TransactionItemCard(tx, dateFormat)
                    }
                }
            }
        }
    }
}

@Composable
private fun WithdrawalItemCard(wd: WithdrawalRequestEntity, dateFormat: SimpleDateFormat) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wd_item_${wd.id}")
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = wd.id, fontSize = 12.sp, fontWeight = FontWeight.Black, color = GoldLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = wd.method.displayName, fontSize = 11.sp, color = TextMuted)
                }

                StatusChip(statusName = wd.status.name)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Dest: ${wd.accountDestination}", fontSize = 11.sp, color = TextPrimary)
                Text(text = "-$${String.format("%.2f", wd.amountUsd)} USD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldLight)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dateFormat.format(Date(wd.requestedDateMillis)),
                fontSize = 10.sp,
                color = TextMuted
            )

            if (!wd.adminRemarks.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Admin Note: ${wd.adminRemarks}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (wd.status == WithdrawalStatus.REJECTED) RoseError else GoldLight
                )
            }
        }
    }
}

@Composable
private fun TransactionItemCard(tx: TransactionEntity, dateFormat: SimpleDateFormat) {
    val isDebit = tx.type == TransactionType.WITHDRAWAL
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_item_${tx.id}")
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isDebit) GoldPrimary.copy(alpha = 0.15f) else EmeraldSuccess.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = if (isDebit) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = "Tx",
                        tint = if (isDebit) GoldLight else EmeraldSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(text = tx.remarks, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = "${tx.providerName} • ${dateFormat.format(Date(tx.timestampMillis))}", fontSize = 10.sp, color = TextMuted)
                }
            }

            Text(
                text = "${if (isDebit) "-" else "+"}$${String.format("%.2f", tx.amountUsd)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = if (isDebit) GoldLight else EmeraldSuccess
            )
        }
    }
}

@Composable
private fun StatusChip(statusName: String) {
    val (bgColor, textColor) = when (statusName) {
        "APPROVED", "COMPLETED", "SUCCESS" -> EmeraldSuccess.copy(alpha = 0.15f) to EmeraldSuccess
        "PENDING" -> GoldPrimary.copy(alpha = 0.15f) to GoldLight
        else -> RoseError.copy(alpha = 0.15f) to RoseError
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = statusName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}
