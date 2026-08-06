package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun LeaderboardScreen(
    currentUserId: Long?,
    leaderboard: List<UserEntity>
) {
    val currentUserRank = leaderboard.indexOfFirst { it.id == currentUserId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "GLOBAL LEADERBOARD RANKINGS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Top 3 Podium Row
        if (leaderboard.size >= 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // #2 Silver
                PodiumCard(
                    user = leaderboard[1],
                    rank = 2,
                    badgeColor = Color(0xFFC0C0C0),
                    modifier = Modifier.weight(1f).height(140.dp)
                )

                // #1 Gold
                PodiumCard(
                    user = leaderboard[0],
                    rank = 1,
                    badgeColor = GoldLight,
                    modifier = Modifier.weight(1.1f).height(160.dp)
                )

                // #3 Bronze
                PodiumCard(
                    user = leaderboard[2],
                    rank = 3,
                    badgeColor = Color(0xFFCD7F32),
                    modifier = Modifier.weight(1f).height(130.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (currentUserRank >= 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GoldPrimary.copy(alpha = 0.15f))
                    .border(1.dp, GoldPrimary, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Current Rank: #${currentUserRank + 1}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight
                    )
                    Text(
                        text = "$${String.format("%.2f", leaderboard[currentUserRank].totalEarningsUsd)} USD",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldSuccess
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(leaderboard) { index, user ->
                val isMe = user.id == currentUserId
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_row_$index")
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isMe) DarkSurfaceVariant else DarkSurface)
                        .border(1.dp, if (isMe) GoldPrimary else DarkBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${index + 1}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (index < 3) GoldLight else TextMuted,
                                modifier = Modifier.width(32.dp)
                            )

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant)
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "Avatar", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = user.name + if (isMe) " (YOU)" else "",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${user.completedTasksCount} Tasks Done",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Text(
                            text = "$${String.format("%.2f", user.totalEarningsUsd)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumCard(
    user: UserEntity,
    rank: Int,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.2f))
            ) {
                Text(text = "#$rank", fontSize = 12.sp, fontWeight = FontWeight.Black, color = badgeColor)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = user.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "$${String.format("%.2f", user.totalEarningsUsd)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = EmeraldSuccess
            )
        }
    }
}
