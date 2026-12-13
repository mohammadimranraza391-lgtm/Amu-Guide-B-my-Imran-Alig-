package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.AppContentBundle
import com.example.data.UserProgressState
import com.example.model.AppLanguage
import com.example.model.MockTest
import com.example.model.MockTestResultDetail
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SubPageTopBar
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun MockTestHubScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onStartMockTest: (String) -> Unit,
) {
    val lang = progress.language
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "ऑनलाइन DEMO मॉक टेस्ट" else "Online DEMO Mock Tests",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (lang == AppLanguage.HI) {
                    "सभी टेस्ट मूल DEMO अभ्यास प्रश्न हैं—काउंटडाउन टाइमर, प्रश्न पैलेट और विस्तृत व्याख्या सहित।"
                } else {
                    "Original DEMO practice tests with live countdown timer, question palette, Mark for Review, and detailed explanations."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(bundle.mockTests, key = { it.id }) { test ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mock_test_card_${test.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DemoPillBadge(label = "DEMO • ${test.levelLabel}")
                        Text(
                            text = "${test.durationMinutes} min • ${test.questions.size} MCQs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = test.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = test.description(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onStartMockTest(test.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_mock_btn_${test.id}"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.HI) "मॉक टेस्ट शुरू करें" else "Start Timed DEMO Test")
                    }
                }
            }
        }

        if (progress.mockTestHistory.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.HI) "स्थानीय अभ्यास इतिहास" else "Recent Local Progress History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            items(progress.mockTestHistory.take(5), key = { it.attemptId }) { attempt ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.HI) attempt.titleHi else attempt.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Score: ${attempt.score}/${attempt.totalQuestions} • ${attempt.timeSpentSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DemoPillBadge(label = "${attempt.accuracyPercent}%")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MockTestEngineScreen(
    test: MockTest?,
    language: AppLanguage,
    onExit: () -> Unit,
    onSubmitCompleted: (MockTest, Map<Int, Int>, Set<Int>, Int) -> Unit,
) {
    BackHandler { onExit() }

    if (test == null || test.questions.isEmpty()) {
        Scaffold(topBar = { SubPageTopBar(title = "Mock Test", onBack = onExit) }) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Mock test not found.")
            }
        }
        return
    }

    val totalSeconds = test.durationMinutes * 60
    var secondsLeft by remember(test.id) { mutableIntStateOf(totalSeconds) }
    var currentIndex by remember(test.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(test.id) { mutableStateMapOf<Int, Int>() }
    var markedForReview by remember(test.id) { mutableStateOf(setOf<Int>()) }
    var showPalette by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var hasSubmitted by remember { mutableStateOf(false) }

    fun finishTest() {
        if (!hasSubmitted) {
            hasSubmitted = true
            val spent = (totalSeconds - secondsLeft).coerceAtLeast(1)
            onSubmitCompleted(test, selectedAnswers.toMap(), markedForReview, spent)
        }
    }

    LaunchedEffect(test.id, hasSubmitted) {
        while (secondsLeft > 0 && !hasSubmitted) {
            delay(1000L)
            secondsLeft--
        }
        if (secondsLeft == 0 && !hasSubmitted) {
            finishTest()
        }
    }

    val currentQuestion = test.questions[currentIndex]
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val timeText = "%02d:%02d".format(mins, secs)

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { showSubmitDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit or submit")
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DemoPillBadge(label = "DEMO")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = test.levelLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "Q ${currentIndex + 1} / ${test.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (secondsLeft < 60) ErrorCrimson.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Time left",
                                tint = if (secondsLeft < 60) ErrorCrimson else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (secondsLeft < 60) ErrorCrimson else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("mock_timer_text"),
                            )
                        }
                    }
                    IconButton(
                        onClick = { showPalette = true },
                        modifier = Modifier.testTag("question_palette_button"),
                    ) {
                        Icon(Icons.Filled.GridView, contentDescription = "Question Palette")
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (language == AppLanguage.HI) "पिछला" else "Prev")
                    }
                    if (currentIndex < test.questions.lastIndex) {
                        Button(
                            onClick = { currentIndex++ },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mock_next_button"),
                        ) {
                            Text(if (language == AppLanguage.HI) "अगला" else "Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Button(
                            onClick = { showSubmitDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mock_submit_button"),
                        ) {
                            Text(if (language == AppLanguage.HI) "सबमिट करें" else "Submit")
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / test.questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DemoPillBadge(label = currentQuestion.subject(language))
                val isMarked = currentIndex in markedForReview
                TextButton(
                    onClick = {
                        markedForReview = if (isMarked) markedForReview - currentIndex else markedForReview + currentIndex
                    },
                    modifier = Modifier.testTag("mark_review_button"),
                ) {
                    Icon(
                        imageVector = if (isMarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isMarked) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isMarked) {
                            if (language == AppLanguage.HI) "समीक्षा हेतु चिह्नित" else "Marked for Review"
                        } else {
                            if (language == AppLanguage.HI) "समीक्षा हेतु चिह्नित करें" else "Mark for Review"
                        },
                        color = if (isMarked) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentQuestion.question(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(14.dp))
            currentQuestion.options(language).forEachIndexed { optIndex, optText ->
                val isSelected = selectedAnswers[currentIndex] == optIndex
                Surface(
                    onClick = { selectedAnswers[currentIndex] = optIndex },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("mock_option_$optIndex"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                        ) {
                            Text(
                                text = "${'A' + optIndex}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (selectedAnswers.containsKey(currentIndex)) {
                    TextButton(onClick = { selectedAnswers.remove(currentIndex) }) {
                        Text(if (language == AppLanguage.HI) "उत्तर हटाएं" else "Clear Selection")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                TextButton(onClick = { showSubmitDialog = true }) {
                    Text(if (language == AppLanguage.HI) "टेस्ट समाप्त करें" else "Finish & Submit")
                }
            }
        }
    }

    if (showPalette) {
        ModalBottomSheet(onDismissRequest = { showPalette = false }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (language == AppLanguage.HI) "प्रश्न पैलेट" else "Question Palette",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Answered: ${selectedAnswers.size} • Review: ${markedForReview.size} • Total: ${test.questions.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    test.questions.indices.forEach { idx ->
                        val answered = selectedAnswers.containsKey(idx)
                        val marked = idx in markedForReview
                        val bg = when {
                            marked -> WarningAmber
                            answered -> SuccessGreen
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = if (marked || answered) Color.White else MaterialTheme.colorScheme.onSurface
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable {
                                    currentIndex = idx
                                    showPalette = false
                                },
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text(if (language == AppLanguage.HI) "मॉक टेस्ट सबमिट करें?" else "Submit DEMO Mock Test?") },
            text = {
                Text(
                    "Answered: ${selectedAnswers.size} / ${test.questions.size}\n" +
                        "Marked for review: ${markedForReview.size}\n" +
                        "Unanswered: ${test.questions.size - selectedAnswers.size}",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        finishTest()
                    },
                    modifier = Modifier.testTag("confirm_submit_dialog_btn"),
                ) {
                    Text(if (language == AppLanguage.HI) "हाँ, सबमिट करें" else "Submit Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text(if (language == AppLanguage.HI) "जारी रखें" else "Continue Test")
                }
            },
        )
    }
}

@Composable
fun MockTestResultScreen(
    result: MockTestResultDetail?,
    language: AppLanguage,
    onBackToHub: () -> Unit,
    onRestartTest: (String) -> Unit,
) {
    BackHandler(onBack = onBackToHub)

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = if (language == AppLanguage.HI) "मॉक टेस्ट परिणाम" else "Mock Test Result",
                onBack = onBackToHub,
            )
        },
    ) { padding ->
        if (result == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No test result available.")
            }
            return@Scaffold
        }

        val total = result.test.questions.size
        val pct = if (total > 0) (result.correctCount * 100) / total else 0

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        DemoPillBadge(label = "DEMO RESULT SUMMARY")
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = result.test.title(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = BrandWhite,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            ResultMetric("Score", "${result.score}/$total", BrandGold)
                            ResultMetric("Accuracy", "$pct%", BrandWhite)
                            ResultMetric("Time", "${result.timeSpentSeconds}s", BrandWhite)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Correct: ${result.correctCount}  •  Incorrect: ${result.incorrectCount}  •  Skipped: ${result.skippedCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWhite.copy(alpha = 0.9f),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onRestartTest(result.test.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = BrandNavy),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (language == AppLanguage.HI) "पुनः प्रयास" else "Restart Test", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onBackToHub,
                                border = BorderStroke(1.dp, BrandWhite.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandWhite),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (language == AppLanguage.HI) "सभी टेस्ट" else "All Tests")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (language == AppLanguage.HI) "उत्तर समीक्षा एवं व्याख्या" else "Answer Review & Explanations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            items(result.test.questions.indices.toList()) { idx ->
                val q = result.test.questions[idx]
                val chosen = result.selectedAnswers[idx]
                val isCorrect = chosen == q.correctIndex
                val opts = q.options(language)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        when {
                            chosen == null -> MaterialTheme.colorScheme.outlineVariant
                            isCorrect -> SuccessGreen
                            else -> ErrorCrimson
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Q${idx + 1} • ${q.subject(language)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when {
                                    chosen == null -> "Skipped"
                                    isCorrect -> "Correct"
                                    else -> "Incorrect"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    chosen == null -> WarningAmber
                                    isCorrect -> SuccessGreen
                                    else -> ErrorCrimson
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = q.question(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (chosen != null) {
                            Text(
                                text = "Your Answer: ${'A' + chosen}. ${opts.getOrNull(chosen) ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrect) SuccessGreen else ErrorCrimson,
                            )
                        }
                        Text(
                            text = "Correct Answer: ${'A' + q.correctIndex}. ${opts.getOrNull(q.correctIndex) ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = q.explanation(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetric(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = BrandWhite.copy(alpha = 0.75f))
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
    }
}
