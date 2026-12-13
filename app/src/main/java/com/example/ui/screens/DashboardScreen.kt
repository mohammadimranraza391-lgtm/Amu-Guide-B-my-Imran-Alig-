package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppContentBundle
import com.example.data.UserProgressState
import com.example.model.AppLanguage
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SubPageTopBar
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandWhite

@Composable
fun DashboardScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onBack: () -> Unit,
    onSaveDemoProfile: (String, String) -> Unit,
    onClearProgress: () -> Unit,
    onOpenCourseDetail: (String) -> Unit,
    onStartMockTest: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = progress.language
    var nameInput by remember(progress.demoStudentName) { mutableStateOf(progress.demoStudentName) }
    var targetInput by remember(progress.demoTargetCourse) { mutableStateOf(progress.demoTargetCourse) }
    var savedNotice by remember { mutableStateOf(false) }

    val bookmarkedCourses = remember(bundle.courses, progress.bookmarkedCourseIds) {
        bundle.courses.filter { it.id in progress.bookmarkedCourseIds }
    }
    val bookmarkedNotes = remember(bundle.studyNotes, progress.bookmarkedNoteIds) {
        bundle.studyNotes.filter { it.id in progress.bookmarkedNoteIds }
    }

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = if (lang == AppLanguage.HI) "छात्र डैशबोर्ड (स्थानीय)" else "Student Dashboard",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = BrandGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            DemoPillBadge(label = "LOCAL DEVICE PROGRESS")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (progress.demoStudentName.isNotBlank()) {
                                progress.demoStudentName
                            } else if (lang == AppLanguage.HI) {
                                "अतिथि अभ्यर्थी (Guest Aspirant)"
                            } else {
                                "Guest Aspirant"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = BrandWhite,
                        )
                        Text(
                            text = "Target: ${progress.demoTargetCourse}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandGold,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            DashboardStat("Mock Attempts", "${progress.mockTestHistory.size}")
                            DashboardStat("Bookmarks", "${bookmarkedCourses.size + bookmarkedNotes.size}")
                            DashboardStat("Daily Solved", "${progress.completedDailyQuestionIds.size}")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (lang == AppLanguage.HI) "स्थानीय अध्ययन प्रोफ़ाइल (लॉगिन आवश्यक नहीं)" else "Local Study Profile (No Account Required)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) {
                                "यह वैकल्पिक प्रोफ़ाइल केवल आपके डिवाइस पर अभ्यास प्रगति सहेजती है (कोई सर्वर प्रमाणीकरण नहीं)।"
                            } else {
                                "Optional local profile for personalizing your device progress. Local storage is not authentication; cloud accounts can be added later with Firebase."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                nameInput = it
                                savedNotice = false
                            },
                            label = { Text(if (lang == AppLanguage.HI) "आपका नाम" else "Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = targetInput,
                            onValueChange = {
                                targetInput = it
                                savedNotice = false
                            },
                            label = { Text(if (lang == AppLanguage.HI) "लक्षित कोर्स" else "Target Course (e.g., BA LLB)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSaveDemoProfile(nameInput, targetInput)
                                savedNotice = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (lang == AppLanguage.HI) "स्थानीय प्रोफ़ाइल सहेजें" else "Save Local Profile")
                        }
                        if (savedNotice) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (lang == AppLanguage.HI) "सहेजा गया!" else "Saved locally on device.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }

            if (bookmarkedCourses.isNotEmpty() || bookmarkedNotes.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = BrandGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) "सहेजे गए बुकमार्क" else "Saved Bookmarks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                items(bookmarkedCourses, key = { it.id }) { c ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCourseDetail(c.id) },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(c.title(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(c.categoryLabel(lang), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                items(bookmarkedNotes, key = { it.id }) { n ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(n.title(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(n.subject(lang), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (progress.mockTestHistory.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) "मॉक टेस्ट इतिहास" else "Mock Test History",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                items(progress.mockTestHistory, key = { it.attemptId }) { attempt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartMockTest(attempt.testId) },
                        shape = RoundedCornerShape(12.dp),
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
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Score: ${attempt.score}/${attempt.totalQuestions} • ${attempt.timeSpentSeconds}s",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            DemoPillBadge(label = "${attempt.accuracyPercent}%")
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onClearProgress,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.HI) "स्थानीय प्रगति रीसेट करें" else "Reset Local Demo Progress")
                }
            }
        }
    }
}

@Composable
private fun DashboardStat(label: String, value: String) {
    Column {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = BrandGold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = BrandWhite.copy(alpha = 0.8f))
    }
}
