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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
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
    var showTermsPolicyModal by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }
    val scrollState = rememberScrollState()

    val pendingWithdrawalsTotal = remember(withdrawals) {
        withdrawals.filter { it.status == WithdrawalStatus.PENDING }.sumOf { it.amountUsd }
    }

    val destinationValidationError = remember(selectedMethod, destinationInput) {
        if (destinationInput.isBlank()) null
        else validateWithdrawalDestination(selectedMethod, destinationInput)
    }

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
            Column {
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

                if (pendingWithdrawalsTotal > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.HourglassTop, contentDescription = "Pending", tint = GoldLight, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Pending in Escrow:", fontSize = 11.sp, color = TextMuted)
                            }
                            Text(text = "$${String.format("%.2f", pendingWithdrawalsTotal)} USD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                        }
                    }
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
                        .background(if (selected) GoldPrimary else DarkSurfaceVariant)
                        .border(1.dp, if (selected) GoldPrimary else DarkBorder, RoundedCornerShape(14.dp))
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

        // Destination Input Field with Method Specific Formatting
        StyledTextField(
            value = destinationInput,
            onValueChange = { destinationInput = it },
            label = when (selectedMethod) {
                WithdrawalMethod.PAYPAL -> "PayPal Email Address"
                WithdrawalMethod.CRYPTO_USDT -> "TRC-20 Wallet Address (Starts with T)"
                WithdrawalMethod.BANK_TRANSFER -> "Bank Wire Details (Name, Acc #, SWIFT/IFSC)"
                WithdrawalMethod.AMAZON_GIFT_CARD -> "Amazon Account Email"
                WithdrawalMethod.GOOGLE_PLAY_CARD -> "Google Play Email Address"
            },
            leadingIcon = when (selectedMethod) {
                WithdrawalMethod.PAYPAL -> Icons.Default.Email
                WithdrawalMethod.CRYPTO_USDT -> Icons.Default.QrCode
                WithdrawalMethod.BANK_TRANSFER -> Icons.Default.AccountBalance
                else -> Icons.Default.Payment
            },
            testTag = "withdrawal_destination_input"
        )

        // Destination Format Hint or Validation Error
        if (destinationValidationError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = RoseError, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = destinationValidationError, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = RoseError)
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (selectedMethod) {
                    WithdrawalMethod.PAYPAL -> "Enter your verified PayPal email address."
                    WithdrawalMethod.CRYPTO_USDT -> "Format: 34 base58 characters starting with 'T' (TRON network)."
                    WithdrawalMethod.BANK_TRANSFER -> "Include Bank Name, Account Number, and SWIFT/Routing code."
                    WithdrawalMethod.AMAZON_GIFT_CARD, WithdrawalMethod.GOOGLE_PLAY_CARD -> "Code will be delivered to this verified email address."
                },
                fontSize = 10.sp,
                color = TextMuted
            )
        }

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
        val isDestinationValid = destinationInput.isNotBlank() && validateWithdrawalDestination(selectedMethod, destinationInput) == null

        Button(
            onClick = { onSubmitWithdrawal(parsedAmount, selectedMethod, destinationInput) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_withdrawal_btn"),
            enabled = isValidAmount && isDestinationValid,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(text = "SUBMIT WITHDRAWAL REQUEST", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Processing & Compliance Info Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurfaceVariant)
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PROCESSING & TRUST POLICY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Terms & Policy",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        modifier = Modifier
                            .clickable { showTermsPolicyModal = true }
                            .testTag("open_terms_policy_btn")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• Pending Requests: Deducted from Available Balance and placed in escrow during anti-fraud postback audit.",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Processing Timeline: PayPal & USDT (1–24 hrs), Bank Wire (1–3 business days), e-Gift Cards (Instant–12 hrs).",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Anti-Fraud Policy: 1 account per user/device. Payouts over $50.00 require verified partner completion history.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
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

        if (showTermsPolicyModal) {
            TermsPolicyDialog(onDismiss = { showTermsPolicyModal = false })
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

@Composable
private fun TermsPolicyDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DarkSurface,
            tonalElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("terms_policy_dialog")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRUST & COMPLIANCE POLICY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        letterSpacing = 1.sp
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp).testTag("close_terms_dialog_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "1. Permanent Real Wallet Guarantee",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "RewardHub guarantees that all displayed account balances represent real USD earnings accrued from verified partner offerwalls, surveys, and rewarded media completions. No fake or dummy credits are ever generated.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )

                    Text(
                        text = "2. Escrow & Processing Timelines",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Upon requesting a withdrawal, requested funds are deducted from Available Balance and placed in Escrow (Pending status). Processing takes 1–24 hours for PayPal and USDT TRC-20, and 1–3 business days for Wire Bank Transfers.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )

                    Text(
                        text = "3. Anti-Fraud & KYC Standard",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "To prevent automated abuse, users are restricted to one account per physical device/payout destination. Payout requests exceeding $50.00 require basic identity verification as mandated by financial payment partners.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("accept_terms_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "I UNDERSTAND & AGREE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun validateWithdrawalDestination(method: WithdrawalMethod, destination: String): String? {
    val input = destination.trim()
    if (input.isBlank()) return "Destination address or account cannot be empty."
    return when (method) {
        WithdrawalMethod.PAYPAL, WithdrawalMethod.AMAZON_GIFT_CARD, WithdrawalMethod.GOOGLE_PLAY_CARD -> {
            val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
            if (emailRegex.matches(input)) null
            else "Invalid email address format (e.g. name@domain.com)."
        }
        WithdrawalMethod.CRYPTO_USDT -> {
            val tronRegex = Regex("^T[1-9A-HJ-NP-Za-km-z]{33}\$")
            if (tronRegex.matches(input)) null
            else "Invalid TRC-20 address. Must start with 'T' and be 34 characters long."
        }
        WithdrawalMethod.BANK_TRANSFER -> {
            if (input.length >= 10) null
            else "Provide complete Bank Wire details (Bank Name, Account #, SWIFT/Routing code)."
        }
    }
}
