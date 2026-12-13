package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppContentBundle
import com.example.data.UserProgressState
import com.example.model.AppLanguage
import com.example.model.Course
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.SubPageTopBar
import com.example.ui.components.VerificationBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoursesScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    initialLevelFilter: String?,
    onOpenCourseDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    val lang = progress.language
    var selectedLevel by remember(initialLevelFilter) { mutableStateOf(initialLevelFilter ?: "ALL") }
    var selectedSubject by remember { mutableStateOf("ALL") }

    val allSubjects = remember(bundle.courses) {
        listOf("ALL") + bundle.courses.flatMap { it.subjects }.distinct().sorted()
    }

    val filteredCourses = remember(bundle.courses, selectedLevel, selectedSubject) {
        bundle.courses.filter { course ->
            val levelOk = selectedLevel == "ALL" || course.level == selectedLevel
            val subjectOk = selectedSubject == "ALL" || course.subjects.contains(selectedSubject)
            levelOk && subjectOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "AMU प्रवेश पाठ्यक्रम निर्देशिका" else "AMU Entrance Course Directory",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (lang == AppLanguage.HI) {
                    "शिक्षा स्तर और विषय के अनुसार फ़िल्टर करें। नवीनतम सत्र के लिए आधिकारिक AMU गाइड से सत्यापित करें।"
                } else {
                    "Filter by education level and subject. Courses needing session-wise verification are clearly marked."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))

            val levelOptions = listOf(
                "ALL" to if (lang == AppLanguage.HI) "सभी स्तर" else "All Levels",
                "SCHOOL" to if (lang == AppLanguage.HI) "स्कूल (VI/IX)" else "School (VI & IX)",
                "CLASS_XI" to if (lang == AppLanguage.HI) "कक्षा 11" else "Class XI",
                "UG" to if (lang == AppLanguage.HI) "स्नातक (UG)" else "Undergraduate",
                "PG" to if (lang == AppLanguage.HI) "स्नातकोत्तर (PG)" else "Postgraduate",
                "OTHER" to if (lang == AppLanguage.HI) "अन्य कोर्स" else "Other",
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                levelOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedLevel == key,
                        onClick = { selectedLevel = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("level_filter_$key"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                allSubjects.forEach { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(if (subject == "ALL") "All Subjects" else subject) },
                    )
                }
            }
        }

        if (filteredCourses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (lang == AppLanguage.HI) "कोई कोर्स नहीं मिला" else "No courses match this filter",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = {
                            selectedLevel = "ALL"
                            selectedSubject = "ALL"
                        }) {
                            Text(if (lang == AppLanguage.HI) "फ़िल्टर रीसेट करें" else "Reset Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredCourses, key = { it.id }) { course ->
                CourseListCard(
                    course = course,
                    language = lang,
                    isBookmarked = course.id in progress.bookmarkedCourseIds,
                    onToggleBookmark = { onToggleBookmark(course.id) },
                    onClick = { onOpenCourseDetail(course.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseListCard(
    course: Course,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("course_card_${course.id}"),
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
                VerificationBadge(isVerifiedPathway = course.isVerifiedPathway, language = language)
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onClick = onToggleBookmark,
                    tag = "bookmark_list_course_${course.id}",
                )
            }
            Text(
                text = course.categoryLabel(language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = course.title(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = course.summary(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                course.subjects.forEach { subj ->
                    AssistChip(onClick = onClick, label = { Text(subj, style = MaterialTheme.typography.labelSmall) })
                }
            }
        }
    }
}

@Composable
fun CourseDetailScreen(
    course: Course?,
    bundle: AppContentBundle,
    progress: UserProgressState,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onStartMockTest: (String) -> Unit,
    onOpenPrepareNotes: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = progress.language
    val context = LocalContext.current

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = course?.shortCode ?: "Course Guide",
                onBack = onBack,
                actions = {
                    if (course != null) {
                        BookmarkIconButton(
                            isBookmarked = course.id in progress.bookmarkedCourseIds,
                            onClick = { onToggleBookmark(course.id) },
                            tag = "detail_bookmark_btn",
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (course == null) {
            Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                Text("Course guide not found.")
            }
        } else {
            val matchingNotes = remember(bundle.studyNotes, course.id) {
                bundle.studyNotes.filter { course.id in it.courseIds }
            }
            val matchingTests = remember(bundle.mockTests, course.id) {
                bundle.mockTests.filter { it.courseId == course.id }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    VerificationBadge(isVerifiedPathway = course.isVerifiedPathway, language = lang)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = course.title(lang),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = course.summary(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (course.isVerifiedPathway) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                WarningAmberContainer
                            },
                        ),
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = course.guideNote(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "amucontrollerexams.com →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable {
                                        openExternalUrl(context, "https://www.amucontrollerexams.com/")
                                    },
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (lang == AppLanguage.HI) "सिलेबस और विषय रूपरेखा" else "Syllabus & Preparation Scope",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            course.syllabus(lang).forEach { topic ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }

                if (matchingTests.isNotEmpty()) {
                    item {
                        Text(
                            text = if (lang == AppLanguage.HI) "संबंधित DEMO मॉक टेस्ट" else "Practice DEMO Mock Tests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        matchingTests.forEach { test ->
                            Button(
                                onClick = { onStartMockTest(test.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${test.title(lang)} (${test.questions.size} MCQs)")
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onOpenPrepareNotes,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HI) {
                                "अध्ययन सामग्री देखें (${matchingNotes.size} नोट्स)"
                            } else {
                                "Open Study Materials (${matchingNotes.size} linked notes)"
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { openExternalUrl(context, "https://www.amucontrollerexams.com/") },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.HI) "आधिकारिक AMU गाइड पोर्टल खोलें" else "Open Official AMU Controller Portal")
                    }
                }
            }
        }
    }
}
