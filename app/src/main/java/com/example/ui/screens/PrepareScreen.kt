package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.model.StudyNote
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.components.shareText
import com.example.ui.navigation.PrepareTab
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrepareScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    selectedTab: PrepareTab,
    onSelectTab: (PrepareTab) -> Unit,
    onToggleNoteBookmark: (String) -> Unit,
    onStartMockTest: (String) -> Unit,
    onMarkDailyCompleted: (String) -> Unit,
) {
    val lang = progress.language
    var readingNote by remember { mutableStateOf<StudyNote?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        val tabTitles = listOf(
            if (lang == AppLanguage.HI) "स्टडी नोट्स" else "Study Notes",
            if (lang == AppLanguage.HI) "पिछले पेपर" else "Previous Papers",
            if (lang == AppLanguage.HI) "दैनिक अभ्यास" else "Daily Practice",
        )
        SecondaryTabRow(selectedTabIndex = selectedTab.index) {
            tabTitles.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab.index == idx,
                    onClick = { onSelectTab(PrepareTab.entries[idx]) },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("prepare_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            PrepareTab.NOTES -> StudyNotesList(
                bundle = bundle,
                progress = progress,
                onOpenNote = { readingNote = it },
                onToggleBookmark = onToggleNoteBookmark,
            )

            PrepareTab.PAPERS -> PreviousPapersList(
                bundle = bundle,
                language = lang,
                onStartMockTest = onStartMockTest,
            )

            PrepareTab.DAILY -> DailyPracticeList(
                bundle = bundle,
                progress = progress,
                onMarkCompleted = onMarkDailyCompleted,
            )
        }
    }

    readingNote?.let { note ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val context = LocalContext.current
        ModalBottomSheet(
            onDismissRequest = { readingNote = null },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemoPillBadge(label = note.chapterTag)
                    Row {
                        BookmarkIconButton(
                            isBookmarked = note.id in progress.bookmarkedNoteIds,
                            onClick = { onToggleNoteBookmark(note.id) },
                            tag = "reader_bookmark_btn",
                        )
                        IconButton(onClick = { readingNote = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close reader")
                        }
                    }
                }
                Text(
                    text = note.subject(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.title(lang),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = note.content(lang),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (lang == AppLanguage.HI) "मुख्य बिंदु (Key Takeaways)" else "Key Revision Points",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        note.keyPoints(lang).forEach { pt ->
                            Text(
                                text = "• $pt",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            shareText(context, note.title(lang), "${note.title(lang)}\n\n${note.content(lang)}")
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.HI) "शेयर नोट्स" else "Share Notes")
                    }
                    Button(
                        onClick = { openExternalUrl(context, note.pdfPlaceholderUrl) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.HI) "पोर्टल संदर्भ" else "Official Portal")
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyNotesList(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onOpenNote: (StudyNote) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    val lang = progress.language
    var noteLangFilter by remember { mutableStateOf("ALL") }
    var selectedSubject by remember { mutableStateOf("ALL") }

    val subjects = remember(bundle.studyNotes, lang) {
        listOf("ALL") + bundle.studyNotes.map { it.subject(lang) }.distinct()
    }
    val filteredNotes = remember(bundle.studyNotes, noteLangFilter, selectedSubject, lang) {
        bundle.studyNotes.filter { note ->
            val langOk = noteLangFilter == "ALL" || note.language == noteLangFilter || note.language == "BILINGUAL"
            val subjOk = selectedSubject == "ALL" || note.subject(lang) == selectedSubject
            langOk && subjOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.HI) "विषयवार एवं अध्यायवार नोट्स" else "Subject-wise & Chapter-wise Notes",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("ALL" to "All Languages", "EN" to "English", "BILINGUAL" to "EN + HI").forEach { (key, label) ->
                    FilterChip(
                        selected = noteLangFilter == key,
                        onClick = { noteLangFilter = key },
                        label = { Text(label) },
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                subjects.forEach { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(if (subj == "ALL") "All Subjects" else subj) },
                    )
                }
            }
        }

        items(filteredNotes, key = { it.id }) { note ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNote(note) }
                    .testTag("note_card_${note.id}"),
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
                        DemoPillBadge(label = "${note.chapterTag} • ${note.language}")
                        BookmarkIconButton(
                            isBookmarked = note.id in progress.bookmarkedNoteIds,
                            onClick = { onToggleBookmark(note.id) },
                            tag = "bookmark_note_${note.id}",
                        )
                    }
                    Text(
                        text = note.subject(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note.summary(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onOpenNote(note) }) {
                            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.HI) "नोट्स पढ़ें" else "Read Chapter")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviousPapersList(
    bundle: AppContentBundle,
    language: AppLanguage,
    onStartMockTest: (String) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Text(
                    text = if (language == AppLanguage.HI) {
                        "कॉपीराइट सुरक्षा: यहां अनधिकृत PDF अपलोड नहीं किए गए हैं। आप आधिकारिक परीक्षा पैटर्न गाइड देख सकते हैं और मूल DEMO प्रश्न हल कर सकते हैं।"
                    } else {
                        "Copyright & Accuracy Policy: Unverified or copyrighted third-party PDFs are not hosted here. Use these pattern guides alongside our original DEMO mock tests and official AMU archives."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        items(bundle.previousPapers, key = { it.id }) { paper ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DemoPillBadge(label = paper.yearLabel)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = paper.title(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = paper.subjectFocus,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = paper.description(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onStartMockTest(paper.linkedMockTestId) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (language == AppLanguage.HI) "DEMO अभ्यास" else "Practice DEMO", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, paper.officialPortalUrl) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (language == AppLanguage.HI) "आधिकारिक पोर्टल" else "Official Portal", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyPracticeList(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onMarkCompleted: (String) -> Unit,
) {
    val lang = progress.language
    val selectedMap = remember { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.HI) "दैनिक अभ्यास प्रगति" else "Daily Practice Progress",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${progress.completedDailyQuestionIds.size} / ${bundle.dailyPractice.size} DEMO MCQs solved",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        items(bundle.dailyPractice, key = { it.id }) { q ->
            val picked = selectedMap[q.id]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DemoPillBadge(label = "DEMO • ${q.subject(lang)}")
                        if (q.id in progress.completedDailyQuestionIds) {
                            Text(
                                text = if (lang == AppLanguage.HI) "हल किया गया" else "Solved",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = q.question(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    q.options(lang).forEachIndexed { idx, opt ->
                        val isAnswered = picked != null
                        val isCorrect = idx == q.correctIndex
                        val isSelected = picked == idx
                        Surface(
                            onClick = {
                                if (picked == null) {
                                    selectedMap[q.id] = idx
                                    onMarkCompleted(q.id)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    !isAnswered -> MaterialTheme.colorScheme.outline
                                    isCorrect -> SuccessGreen
                                    isSelected -> ErrorCrimson
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            color = when {
                                isAnswered && isCorrect -> SuccessGreen.copy(alpha = 0.1f)
                                isAnswered && isSelected && !isCorrect -> ErrorCrimson.copy(alpha = 0.1f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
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
                    if (picked != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = q.explanation(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
