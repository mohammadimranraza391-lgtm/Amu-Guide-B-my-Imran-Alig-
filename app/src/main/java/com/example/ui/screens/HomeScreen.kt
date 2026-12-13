package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppContentBundle
import com.example.data.UserProgressState
import com.example.model.AppLanguage
import com.example.model.Course
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.IndependentDisclaimerBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.VerificationBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.components.shareText
import com.example.ui.navigation.InfoTab
import com.example.ui.navigation.PrepareTab
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessGreen
import com.example.util.AppStrings

@Composable
fun HomeScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onOpenSearch: () -> Unit,
    onOpenCourses: (String?) -> Unit,
    onOpenCourseDetail: (String) -> Unit,
    onOpenPrepare: (PrepareTab) -> Unit,
    onOpenMockTests: () -> Unit,
    onStartMockTest: (String) -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenInfo: (InfoTab) -> Unit,
    onToggleCourseBookmark: (String) -> Unit,
    onMarkDailyCompleted: (String) -> Unit,
) {
    val lang = progress.language
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Hero Section
        item {
            HeroBannerCard(
                language = lang,
                onSearchClick = onOpenSearch,
                onExploreCourses = { onOpenCourses(null) },
                onStartDemoTest = {
                    val firstTest = bundle.mockTests.firstOrNull()?.id ?: "mock_class_xi"
                    onStartMockTest(firstTest)
                },
            )
        }

        // 2. Prominent Independent Disclaimer
        item {
            IndependentDisclaimerBanner(language = lang)
        }

        // 3. Entrance Category Cards
        item {
            SectionHeaderRow(
                title = AppStrings.entranceCategories.get(lang),
                actionLabel = AppStrings.viewAll.get(lang),
                onActionClick = { onOpenCourses(null) },
            )
            Spacer(modifier = Modifier.height(10.dp))
            EntranceCategoryGrid(
                language = lang,
                onSelectCourseOrLevel = { courseId, levelFilter ->
                    if (courseId != null) onOpenCourseDetail(courseId) else onOpenCourses(levelFilter)
                },
            )
        }

        // 4. Popular Courses Carousel
        item {
            val popularCourses = remember(bundle.courses) { bundle.courses.filter { it.popular } }
            SectionHeaderRow(
                title = AppStrings.popularCourses.get(lang),
                actionLabel = AppStrings.viewAll.get(lang),
                onActionClick = { onOpenCourses(null) },
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(popularCourses, key = { it.id }) { course ->
                    PopularCourseCard(
                        course = course,
                        language = lang,
                        isBookmarked = course.id in progress.bookmarkedCourseIds,
                        onToggleBookmark = { onToggleCourseBookmark(course.id) },
                        onClick = { onOpenCourseDetail(course.id) },
                    )
                }
            }
        }

        // 5. Free Study Material, Mock Tests, Previous Papers, Daily Practice Hub
        item {
            SectionHeaderRow(title = AppStrings.freeStudyTools.get(lang))
            Spacer(modifier = Modifier.height(10.dp))
            PreparationQuickHub(
                language = lang,
                notesCount = bundle.studyNotes.size,
                testsCount = bundle.mockTests.size,
                papersCount = bundle.previousPapers.size,
                dailyCount = bundle.dailyPractice.size,
                onOpenNotes = { onOpenPrepare(PrepareTab.NOTES) },
                onOpenMockTests = onOpenMockTests,
                onOpenPapers = { onOpenPrepare(PrepareTab.PAPERS) },
                onOpenDaily = { onOpenPrepare(PrepareTab.DAILY) },
            )
        }

        // 6. Featured Mock Test Spotlight
        item {
            bundle.mockTests.firstOrNull()?.let { featured ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DemoPillBadge(label = "DEMO MOCK ENGINE")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = featured.levelLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandGold,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = featured.title(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = BrandWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = featured.description(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWhite.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = BrandGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${featured.durationMinutes} min • ${featured.questions.size} MCQs",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandWhite,
                                )
                            }
                            Button(
                                onClick = { onStartMockTest(featured.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandGold,
                                    contentColor = BrandNavyDeep,
                                ),
                                modifier = Modifier.testTag("home_start_featured_mock"),
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.HI) "टेस्ट शुरू करें" else "Start Test",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Latest Admission Updates
        item {
            SectionHeaderRow(
                title = AppStrings.latestUpdatesTitle.get(lang),
                actionLabel = AppStrings.viewAll.get(lang),
                onActionClick = onOpenUpdates,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bundle.updates.take(3).forEach { update ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenUpdates),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DemoPillBadge(label = update.categoryLabel(lang))
                                Text(
                                    text = update.publicationDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = update.title(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = update.summary(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // 8. Daily Practice Quick Question Widget
        item {
            if (bundle.dailyPractice.isNotEmpty()) {
                val question = bundle.dailyPractice.first()
                var selectedOption by remember { mutableIntStateOf(-1) }
                SectionHeaderRow(
                    title = AppStrings.dailyPracticeTitle.get(lang),
                    actionLabel = AppStrings.viewAll.get(lang),
                    onActionClick = { onOpenPrepare(PrepareTab.DAILY) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DemoPillBadge(label = "DEMO • ${question.subject(lang)}")
                            Text(
                                text = "${progress.completedDailyQuestionIds.size}/${bundle.dailyPractice.size} solved",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = question.question(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        question.options(lang).forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isAnswered = selectedOption != -1
                            val isCorrect = idx == question.correctIndex
                            val borderColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.outline
                                isCorrect -> SuccessGreen
                                isSelected -> ErrorCrimson
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = {
                                    if (selectedOption == -1) {
                                        selectedOption = idx
                                        onMarkDailyCompleted(question.id)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, borderColor),
                                color = when {
                                    isAnswered && isCorrect -> SuccessGreen.copy(alpha = 0.1f)
                                    isAnswered && isSelected && !isCorrect -> ErrorCrimson.copy(alpha = 0.1f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                            ) {
                                Text(
                                    text = "${'A' + idx}. $opt",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                        if (selectedOption != -1) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.explanation(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // 9. Student Preparation Roadmap
        item {
            SectionHeaderRow(title = AppStrings.roadmapTitle.get(lang))
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    bundle.extras.roadmap.forEach { step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(BrandNavy),
                            ) {
                                Text(
                                    text = "${step.step}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGold,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = step.desc(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 10. About Imran Alig Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenInfo(InfoTab.ABOUT) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mentor_imran),
                        contentDescription = "Imran Alig portrait",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.aboutFounderTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) {
                                "इमरान अलीग द्वारा शुरू की गई निःशुल्क शैक्षिक पहल—हर छात्र तक स्पष्ट और भरोसेमंद AMU प्रवेश मार्गदर्शन पहुँचाने के लिए।"
                            } else {
                                "Founded by Imran Alig to make structured AMU entrance preparation accessible and free for aspirants across India."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HI) "पूरा परिचय पढ़ें →" else "Read full story →",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        // 11. FAQ Accordion
        item {
            SectionHeaderRow(title = AppStrings.faqTitle.get(lang))
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bundle.extras.faqs.forEach { faq ->
                    var expanded by remember { mutableStateOf(false) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = faq.question(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = faq.answer(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 12. Contact & Footer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = AppStrings.contactTitle.get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (lang == AppLanguage.HI) {
                            "संदेह, सुझाव या संसाधन योगदान के लिए संपर्क करें अथवा आधिकारिक AMU पोर्टल देखें।"
                        } else {
                            "Reach out with syllabus questions, feedback, or open official AMU updates."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onOpenInfo(InfoTab.CONTACT) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (lang == AppLanguage.HI) "संपर्क पेज" else "Contact Us")
                        }
                        Button(
                            onClick = {
                                shareText(
                                    context,
                                    "AMU Entrance Guide By Imran Alig",
                                    "Prepare for AMU Entrance Exams with free notes, syllabus guides & DEMO mock tests: AMU Entrance Guide By Imran Alig.",
                                )
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.HI) "शेयर करें" else "Share App")
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        TextButton(onClick = { onOpenInfo(InfoTab.PRIVACY) }) {
                            Text(if (lang == AppLanguage.HI) "गोपनीयता" else "Privacy Policy")
                        }
                        TextButton(onClick = { onOpenInfo(InfoTab.TERMS) }) {
                            Text(if (lang == AppLanguage.HI) "नियम व शर्तें" else "Terms")
                        }
                        TextButton(onClick = { onOpenInfo(InfoTab.DISCLAIMER) }) {
                            Text(if (lang == AppLanguage.HI) "अस्वीकरण" else "Disclaimer")
                        }
                    }
                    Text(
                        text = "© 2026 AMU Entrance Guide By Imran Alig • Independent Free Initiative",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Official University Portal: amucontrollerexams.com",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.clickable {
                            openExternalUrl(context, "https://www.amucontrollerexams.com/")
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HeroBannerCard(
    language: AppLanguage,
    onSearchClick: () -> Unit,
    onExploreCourses: () -> Unit,
    onStartDemoTest: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BrandNavyDeep),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_campus),
                contentDescription = "Academic campus illustration",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                BrandNavyDeep.copy(alpha = 0.78f),
                                BrandNavyDeep.copy(alpha = 0.88f),
                                BrandNavyDeep.copy(alpha = 0.96f),
                            )
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = BrandGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = AppStrings.brandFull.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = AppStrings.tagline.get(language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrandWhite,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AppStrings.heroSubtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandWhite.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(12.dp),
                    color = BrandWhite.copy(alpha = 0.95f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_search_bar"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = BrandNavy,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.searchPlaceholder.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandNavy.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onExploreCourses,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGold,
                            contentColor = BrandNavyDeep,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_explore_courses_btn"),
                    ) {
                        Text(
                            text = AppStrings.startPreparation.get(language),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = onStartDemoTest,
                        border = BorderStroke(1.dp, BrandWhite.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandWhite),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_demo_test_btn"),
                    ) {
                        Text(
                            text = AppStrings.takeDemoTest.get(language),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryTileData(
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val icon: ImageVector,
    val courseId: String? = null,
    val levelFilter: String? = null,
)

@Composable
private fun EntranceCategoryGrid(
    language: AppLanguage,
    onSelectCourseOrLevel: (courseId: String?, levelFilter: String?) -> Unit,
) {
    val items = remember {
        listOf(
            CategoryTileData("Class VI Entrance", "कक्षा 6 प्रवेश", "School Foundation", "स्कूल फाउंडेशन", Icons.Filled.School, courseId = "class_vi"),
            CategoryTileData("Class IX Entrance", "कक्षा 9 प्रवेश", "Class VIII NCERT", "कक्षा 8 NCERT", Icons.AutoMirrored.Filled.MenuBook, courseId = "class_ix"),
            CategoryTileData("Class XI Entrance", "कक्षा 11 प्रवेश", "Science / Arts / Dip.", "साइंस / आर्ट्स", Icons.Filled.Science, courseId = "class_xi"),
            CategoryTileData("Undergraduate (UG)", "स्नातक (UG)", "BA • BSc • BCom • BBA", "BA • BSc • BCom", Icons.Filled.AccountBalance, levelFilter = "UG"),
            CategoryTileData("Law (BA LLB)", "विधि (BA LLB)", "5-Year Integrated", "5-वर्षीय विधि", Icons.Filled.Gavel, courseId = "ug_law"),
            CategoryTileData("PG & Other Courses", "PG व अन्य कोर्स", "MA • MSc • Tech • Ed", "MA • MSc • Tech", Icons.Filled.AutoStories, levelFilter = "PG"),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowItems.forEach { tile ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectCourseOrLevel(tile.courseId, tile.levelFilter) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (language == AppLanguage.HI) tile.titleHi else tile.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (language == AppLanguage.HI) tile.subtitleHi else tile.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularCourseCard(
    course: Course,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VerificationBadge(isVerifiedPathway = course.isVerifiedPathway, language = language)
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onClick = onToggleBookmark,
                    tag = "bookmark_course_${course.id}",
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = course.title(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = course.summary(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (language == AppLanguage.HI) "सिलेबस और गाइड खोलें" else "Open Syllabus & Guide",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun PreparationQuickHub(
    language: AppLanguage,
    notesCount: Int,
    testsCount: Int,
    papersCount: Int,
    dailyCount: Int,
    onOpenNotes: () -> Unit,
    onOpenMockTests: () -> Unit,
    onOpenPapers: () -> Unit,
    onOpenDaily: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickToolTile(
                title = if (language == AppLanguage.HI) "मुफ़्त नोट्स" else "Free Study Notes",
                subtitle = "$notesCount Chapters",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                onClick = onOpenNotes,
                modifier = Modifier.weight(1f),
            )
            QuickToolTile(
                title = if (language == AppLanguage.HI) "ऑनलाइन मॉक टेस्ट" else "Online Mock Tests",
                subtitle = "$testsCount DEMO Sets",
                icon = Icons.Filled.Quiz,
                onClick = onOpenMockTests,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickToolTile(
                title = if (language == AppLanguage.HI) "पिछले प्रश्न-पत्र" else "Previous Papers",
                subtitle = "$papersCount Pattern Guides",
                icon = Icons.Filled.Description,
                onClick = onOpenPapers,
                modifier = Modifier.weight(1f),
            )
            QuickToolTile(
                title = if (language == AppLanguage.HI) "दैनिक अभ्यास" else "Daily Practice",
                subtitle = "$dailyCount DEMO MCQs",
                icon = Icons.Filled.CheckCircle,
                onClick = onOpenDaily,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
