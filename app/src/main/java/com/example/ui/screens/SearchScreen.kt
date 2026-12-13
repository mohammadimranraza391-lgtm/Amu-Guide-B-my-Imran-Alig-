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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SubPageTopBar
import com.example.util.AppStrings
import com.example.viewmodel.GlobalSearchResults

@Composable
fun SearchScreen(
    language: AppLanguage,
    onSearch: (String) -> GlobalSearchResults,
    onBack: () -> Unit,
    onOpenCourseDetail: (String) -> Unit,
    onOpenPrepareNotes: () -> Unit,
    onOpenPreparePapers: () -> Unit,
    onOpenPrepareDaily: () -> Unit,
    onStartMockTest: (String) -> Unit,
    onOpenUpdates: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val results = remember(query) { onSearch(query) }

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = if (language == AppLanguage.HI) "ग्लोबल सर्च" else "Global Search",
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(AppStrings.searchPlaceholder.get(language)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input_field"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (query.isBlank()) {
                Text(
                    text = if (language == AppLanguage.HI) "लोकप्रिय खोजें" else "Try searching for:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Class XI", "BA LLB", "Indo-Islamic", "Optics").forEach { suggestion ->
                        SuggestionChip(
                            onClick = { query = suggestion },
                            label = { Text(suggestion) },
                        )
                    }
                }
            } else if (results.totalCount == 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (language == AppLanguage.HI) {
                                "\"$query\" के लिए कोई परिणाम नहीं मिला।"
                            } else {
                                "No matches found for \"$query\"."
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (results.courses.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "कोर्स" else "Courses (${results.courses.size})") }
                        items(results.courses) { c ->
                            SearchResultItem(
                                title = c.title(language),
                                subtitle = c.summary(language),
                                badge = c.shortCode,
                                onClick = { onOpenCourseDetail(c.id) },
                            )
                        }
                    }
                    if (results.notes.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "स्टडी नोट्स" else "Study Notes (${results.notes.size})") }
                        items(results.notes) { n ->
                            SearchResultItem(
                                title = n.title(language),
                                subtitle = n.summary(language),
                                badge = n.subject(language),
                                onClick = onOpenPrepareNotes,
                            )
                        }
                    }
                    if (results.mockTests.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "मॉक टेस्ट" else "Mock Tests (${results.mockTests.size})") }
                        items(results.mockTests) { m ->
                            SearchResultItem(
                                title = m.title(language),
                                subtitle = m.description(language),
                                badge = "DEMO",
                                onClick = { onStartMockTest(m.id) },
                            )
                        }
                    }
                    if (results.papers.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "पिछले प्रश्न-पत्र" else "Previous Papers (${results.papers.size})") }
                        items(results.papers) { p ->
                            SearchResultItem(
                                title = p.title(language),
                                subtitle = p.subjectFocus,
                                badge = "Guide",
                                onClick = onOpenPreparePapers,
                            )
                        }
                    }
                    if (results.dailyQuestions.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "दैनिक प्रश्न" else "Daily Practice (${results.dailyQuestions.size})") }
                        items(results.dailyQuestions) { q ->
                            SearchResultItem(
                                title = q.question(language),
                                subtitle = q.subject(language),
                                badge = "DEMO MCQ",
                                onClick = onOpenPrepareDaily,
                            )
                        }
                    }
                    if (results.updates.isNotEmpty()) {
                        item { SearchCategoryHeading(if (language == AppLanguage.HI) "प्रवेश अपडेट्स" else "Admission Updates (${results.updates.size})") }
                        items(results.updates) { u ->
                            SearchResultItem(
                                title = u.title(language),
                                subtitle = u.summary(language),
                                badge = u.categoryLabel(language),
                                onClick = onOpenUpdates,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchCategoryHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun SearchResultItem(
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DemoPillBadge(label = badge)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}
