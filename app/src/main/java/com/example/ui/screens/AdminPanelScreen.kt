package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.window.Dialog
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawalRequestEntity
import com.example.model.AccountStatus
import com.example.model.WithdrawalStatus
import com.example.ui.components.EmptyStatePlaceholder
import com.example.ui.components.StatCard3D
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun AdminPanelScreen(
    allUsers: List<UserEntity>,
    allWithdrawals: List<WithdrawalRequestEntity>,
    onApproveWithdrawal: (String, String) -> Unit,
    onRejectWithdrawal: (String, String) -> Unit,
    onToggleUserLock: (Long, AccountStatus) -> Unit,
    onExportCsv: () -> Unit
) {
    val scrollState = rememberScrollState()

    var activeTab by remember { mutableStateOf("WITHDRAWALS") }
    var rejectingRequest by remember { mutableStateOf<WithdrawalRequestEntity?>(null) }
    var rejectionReason by remember { mutableStateOf("High risk velocity check") }

    val pendingWithdrawals = allWithdrawals.filter { 
        it.status == WithdrawalStatus.PENDING || 
        it.status == WithdrawalStatus.UNDER_REVIEW || 
        it.status == WithdrawalStatus.PROCESSING || 
        it.status == WithdrawalStatus.PROVIDER_PENDING || 
        it.status == WithdrawalStatus.LEGACY_REVIEW_REQUIRED 
    }
    val totalPaidOut = allWithdrawals.filter { 
        it.status == WithdrawalStatus.COMPLETED || 
        it.status == WithdrawalStatus.SUCCESS 
    }.sumOf { it.amountUsd }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = GoldLight, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ADMINISTRATOR DASHBOARD",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldLight,
                    letterSpacing = 1.sp
                )
            }

            IconButton(
                onClick = onExportCsv,
                modifier = Modifier.testTag("export_csv_btn")
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = "Export CSV", tint = EmeraldSuccess)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // System Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Pending Approvals",
                    value = "${pendingWithdrawals.size}",
                    subtitle = "Action Needed",
                    icon = Icons.Default.PendingActions,
                    accentColor = GoldPrimary,
                    testTag = "admin_stat_pending"
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Total Users",
                    value = "${allUsers.size}",
                    subtitle = "Registered",
                    icon = Icons.Default.People,
                    accentColor = EmeraldSuccess,
                    testTag = "admin_stat_users"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tab Selector Row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("WITHDRAWALS", "USER MANAGEMENT").forEach { tab ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .testTag("admin_tab_${tab.lowercase().replace(" ", "_")}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) GoldPrimary else DarkSurfaceVariant)
                        .clickable { activeTab = tab }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.Black else TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == "WITHDRAWALS") {
            if (pendingWithdrawals.isEmpty()) {
                EmptyStatePlaceholder(
                    title = "No Pending Withdrawals",
                    description = "All user withdrawal requests have been reviewed and processed.",
                    icon = Icons.Default.Check
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    pendingWithdrawals.forEach { req ->
                        AdminWithdrawalCard(
                            req = req,
                            onApprove = { onApproveWithdrawal(req.id, "Verified by Admin") },
                            onRejectClick = { rejectingRequest = req }
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                allUsers.forEach { user ->
                    AdminUserRow(
                        user = user,
                        onToggleLock = { onToggleUserLock(user.id, user.accountStatus) }
                    )
                }
            }
        }
    }

    if (rejectingRequest != null) {
        Dialog(onDismissRequest = { rejectingRequest = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                tonalElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, RoseError),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reject_modal_dialog")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Reject Withdrawal & Refund Funds",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoseError
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Request ID: ${rejectingRequest!!.id} ($${String.format("%.2f", rejectingRequest!!.amountUsd)} USD). This will automatically refund the locked funds to ${rejectingRequest!!.userName}'s wallet.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Rejection Reason / Note") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rejection_reason_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { rejectingRequest = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "Cancel", fontSize = 12.sp, color = TextMuted)
                        }

                        Button(
                            onClick = {
                                onRejectWithdrawal(rejectingRequest!!.id, rejectionReason)
                                rejectingRequest = null
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("confirm_reject_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoseError, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "REJECT & REFUND", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminWithdrawalCard(
    req: WithdrawalRequestEntity,
    onApprove: () -> Unit,
    onRejectClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_req_${req.id}")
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
                Column {
                    Text(text = req.userName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = req.userEmail, fontSize = 11.sp, color = TextMuted)
                }

                Text(
                    text = "$${String.format("%.2f", req.amountUsd)} USD",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldLight
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Method: ${req.method.displayName} • Dest: ${req.accountDestination}",
                fontSize = 12.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApprove,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("admin_approve_${req.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Approve", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "APPROVE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRejectClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("admin_reject_${req.id}"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RoseError),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Reject", tint = RoseError, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "REJECT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminUserRow(
    user: UserEntity,
    onToggleLock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = user.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = "${user.email} • ${user.country}", fontSize = 11.sp, color = TextMuted)
                Text(text = "Balance: $${String.format("%.2f", user.walletBalanceUsd)} USD", fontSize = 11.sp, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
            }

            IconButton(
                onClick = onToggleLock,
                modifier = Modifier.testTag("lock_user_${user.id}")
            ) {
                Icon(
                    imageVector = if (user.accountStatus == AccountStatus.LOCKED) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Lock status",
                    tint = if (user.accountStatus == AccountStatus.LOCKED) RoseError else EmeraldSuccess
                )
            }
        }
    }
}
