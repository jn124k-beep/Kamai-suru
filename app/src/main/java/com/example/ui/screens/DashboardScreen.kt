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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfferEntity
import com.example.data.local.SurveyEntity
import com.example.data.local.UserEntity
import com.example.ui.AppTab
import com.example.ui.components.StatCard3D
import com.example.ui.components.WalletHeader3D
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun DashboardScreen(
    user: UserEntity,
    surveys: List<SurveyEntity>,
    offers: List<OfferEntity>,
    leaderboard: List<UserEntity>,
    onNavigateTab: (AppTab) -> Unit,
    onDailyClaimClick: () -> Unit,
    onStartSurveyClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top 3D Permanent Wallet Header
        WalletHeader3D(
            balanceUsd = user.walletBalanceUsd,
            totalEarningsUsd = user.totalEarningsUsd,
            accountStatus = user.accountStatus,
            dailyStreak = user.dailyCheckInStreak,
            onWithdrawClick = { onNavigateTab(AppTab.WALLET) },
            onDailyClaimClick = onDailyClaimClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "OVERVIEW ANALYTICS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 4-Grid Metrics Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Total Earned",
                    value = "$${String.format("%.2f", user.totalEarningsUsd)}",
                    subtitle = "Lifetime USD",
                    icon = Icons.Default.TrendingUp,
                    accentColor = EmeraldSuccess,
                    testTag = "stat_total_earned"
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Today",
                    value = "$${String.format("%.2f", user.todayEarningsUsd)}",
                    subtitle = "24h Earnings",
                    icon = Icons.Default.AttachMoney,
                    accentColor = GoldPrimary,
                    testTag = "stat_today_earned"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Tasks Done",
                    value = "${user.completedTasksCount}",
                    subtitle = "Verified",
                    icon = Icons.Default.TaskAlt,
                    accentColor = CyanAccent,
                    testTag = "stat_completed_tasks"
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard3D(
                    title = "Referrals",
                    value = "$${String.format("%.2f", user.referralEarningsUsd)}",
                    subtitle = "Invited Friends",
                    icon = Icons.Default.Share,
                    accentColor = PurpleAccent,
                    testTag = "stat_referral_earned"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "EARN REWARDS NOW",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Action Channels Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickChannelCard(
                title = "Surveys",
                payout = "Up to $4.50",
                icon = Icons.Default.Poll,
                accentColor = CyanAccent,
                testTag = "quick_surveys_channel",
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.SURVEYS) }
            )

            QuickChannelCard(
                title = "Offerwall",
                payout = "Up to $15.00",
                icon = Icons.Default.Games,
                accentColor = GoldPrimary,
                testTag = "quick_offerwall_channel",
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.OFFERWALL) }
            )

            QuickChannelCard(
                title = "Video Ads",
                payout = "$0.25 / ad",
                icon = Icons.Default.OndemandVideo,
                accentColor = EmeraldSuccess,
                testTag = "quick_ads_channel",
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.ADS) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Refer Friends & Earn Big Callout Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF3B0764),
                            Color(0xFF1E1B4B)
                        )
                    )
                )
                .border(1.dp, PurpleAccent.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .clickable { onNavigateTab(AppTab.REFERRAL) }
                .padding(16.dp)
                .testTag("dashboard_referral_banner")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PurpleAccent.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Referral",
                            tint = GoldLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "REFER FRIENDS & EARN BIG 🚀",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Get $1.00 USD cash per friend + 10% lifetime commission!",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PurpleAccent)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "INVITE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hot Surveys Carousel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AVAILABLE HIGH PAYING SURVEYS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp
            )
            Text(
                text = "View All",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GoldLight,
                modifier = Modifier
                    .testTag("view_all_surveys_link")
                    .clickable { onNavigateTab(AppTab.SURVEYS) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val availableSurveys = surveys.filter { !it.isCompleted }
        if (availableSurveys.isEmpty()) {
            Text(text = "All available surveys completed! Check back soon.", fontSize = 12.sp, color = TextMuted)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(availableSurveys.take(4)) { survey ->
                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkSurfaceVariant)
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = survey.provider.displayName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanAccent
                                )
                                Text(
                                    text = "${survey.estimatedMinutes}m",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = survey.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "+$${String.format("%.2f", survey.rewardUsd)} USD",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldSuccess
                                )
                                Button(
                                    onClick = { onStartSurveyClick(survey.id) },
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("start_survey_btn_${survey.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(text = "Start", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Leaderboard Top 3 Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DarkSurfaceVariant,
                            DarkSurface
                        )
                    )
                )
                .border(1.dp, GoldPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = "Leaderboard",
                            tint = GoldLight,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TOP EARNERS LEADERBOARD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = "Full Rank",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier
                            .testTag("full_leaderboard_link")
                            .clickable { onNavigateTab(AppTab.LEADERBOARD) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                leaderboard.take(3).forEachIndexed { index, rankUser ->
                    val badgeColor = when (index) {
                        0 -> GoldLight
                        1 -> Color(0xFFC0C0C0)
                        else -> Color(0xFFCD7F32)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = badgeColor
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = rankUser.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "$${String.format("%.2f", rankUser.totalEarningsUsd)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickChannelCard(
    title: String,
    payout: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = payout,
                fontSize = 10.sp,
                color = accentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
