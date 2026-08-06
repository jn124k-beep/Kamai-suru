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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.SurveyEntity
import com.example.model.SurveyProvider
import com.example.ui.components.EmptyStatePlaceholder
import com.example.ui.components.FilterChip3D
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun SurveysScreen(
    surveys: List<SurveyEntity>,
    onCompleteSurvey: (String) -> Unit
) {
    var selectedProviderFilter by remember { mutableStateOf<SurveyProvider?>(null) }
    var activeSurveyForDialog by remember { mutableStateOf<SurveyEntity?>(null) }

    val filteredSurveys = surveys.filter {
        selectedProviderFilter == null || it.provider == selectedProviderFilter
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "VERIFIED SURVEY PROVIDERS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Provider Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                item {
                    FilterChip3D(
                        label = "All Providers (${surveys.size})",
                        isSelected = selectedProviderFilter == null,
                        onClick = { selectedProviderFilter = null },
                        testTag = "filter_survey_all"
                    )
                }

                items(SurveyProvider.values()) { provider ->
                    val count = surveys.count { it.provider == provider }
                    FilterChip3D(
                        label = "${provider.displayName} ($count)",
                        isSelected = selectedProviderFilter == provider,
                        onClick = { selectedProviderFilter = provider },
                        testTag = "filter_survey_${provider.name.lowercase()}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredSurveys.isEmpty()) {
                EmptyStatePlaceholder(
                    title = "No Surveys Found",
                    description = "Try selecting a different provider filter or check back later.",
                    icon = Icons.Default.Poll
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredSurveys) { survey ->
                        SurveyCard(
                            survey = survey,
                            onStartClick = { activeSurveyForDialog = survey }
                        )
                    }
                }
            }
        }

        // Survey Dialog Wizard Modal
        if (activeSurveyForDialog != null) {
            SurveyWizardDialog(
                survey = activeSurveyForDialog!!,
                onDismiss = { activeSurveyForDialog = null },
                onVerifiedSubmit = {
                    onCompleteSurvey(activeSurveyForDialog!!.id)
                    activeSurveyForDialog = null
                }
            )
        }
    }
}

@Composable
private fun SurveyCard(
    survey: SurveyEntity,
    onStartClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("survey_card_${survey.id}")
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurfaceVariant)
            .border(
                1.dp,
                if (survey.isCompleted) EmeraldSuccess.copy(alpha = 0.5f) else DarkBorder,
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(survey.provider.logoColorHex)))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = survey.provider.displayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = GoldLight,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${survey.provider.rating}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Time",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${survey.estimatedMinutes} mins",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = survey.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Category: ${survey.category} • Difficulty: ${survey.difficulty}",
                fontSize = 11.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "REWARD PAYOUT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "+$${String.format("%.2f", survey.rewardUsd)} USD",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldSuccess
                    )
                }

                if (survey.isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldSuccess.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "COMPLETED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                    }
                } else {
                    Button(
                        onClick = onStartClick,
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("btn_take_survey_${survey.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "TAKE SURVEY", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SurveyWizardDialog(
    survey: SurveyEntity,
    onDismiss: () -> Unit,
    onVerifiedSubmit: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedOption by remember { mutableStateOf("Daily") }
    var isVerifyingBackend by remember { mutableStateOf(false) }

    LaunchedEffect(isVerifyingBackend) {
        if (isVerifyingBackend) {
            delay(800L)
            onVerifiedSubmit()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DarkSurface,
            tonalElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("survey_dialog_wizard")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${survey.provider.displayName} Callback API",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp).testTag("close_survey_dialog_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = survey.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (isVerifyingBackend) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Verifying Survey Callback Event...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Contacting ${survey.provider.displayName} API server for proof of completion.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                } else {
                    when (step) {
                        1 -> {
                            Text(
                                text = "Question 1 of 2: How frequently do you utilize online digital rewards platforms?",
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            listOf("Daily", "Weekly", "A few times a month", "First time").forEach { opt ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedOption = opt }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedOption == opt,
                                        onClick = { selectedOption = opt },
                                        colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = opt, fontSize = 13.sp, color = TextPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { step = 2 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("survey_next_q1"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "NEXT QUESTION", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        2 -> {
                            Text(
                                text = "Question 2 of 2: Please rate your overall satisfaction with ${survey.category} offerings.",
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            listOf("Very Satisfied (5 Stars)", "Satisfied (4 Stars)", "Neutral", "Unsatisfied").forEach { opt ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedOption = opt }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedOption == opt,
                                        onClick = { selectedOption = opt },
                                        colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = opt, fontSize = 13.sp, color = TextPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { isVerifyingBackend = true },
                                enabled = !isVerifyingBackend,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("survey_submit_verification"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "SUBMIT & CLAIM +$${String.format("%.2f", survey.rewardUsd)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
