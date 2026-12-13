package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppContentBundle
import com.example.data.UserProgressState
import com.example.model.AppLanguage
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SubPageTopBar
import com.example.ui.components.openExternalUrl

@Composable
fun UpdatesScreen(
    bundle: AppContentBundle,
    progress: UserProgressState,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = progress.language
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = listOf(
        "ALL" to if (lang == AppLanguage.HI) "सभी" else "All",
        "APPLICATION" to if (lang == AppLanguage.HI) "आवेदन" else "Applications",
        "SCHEDULE" to if (lang == AppLanguage.HI) "कार्यक्रम" else "Schedules",
        "SYLLABUS" to if (lang == AppLanguage.HI) "सिलेबस" else "Syllabus",
        "ANSWER_KEY" to if (lang == AppLanguage.HI) "उत्तर कुंजी" else "Answer Keys",
        "RESULT" to if (lang == AppLanguage.HI) "परिणाम" else "Results",
    )

    val filtered = remember(bundle.updates, selectedCategory) {
        bundle.updates.filter { selectedCategory == "ALL" || it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = if (lang == AppLanguage.HI) "प्रवेश अपडेट्स व सूचनाएं" else "Admission Updates",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Text(
                        text = if (lang == AppLanguage.HI) {
                            "पारदर्शिता सूचना: ये नमूना/प्लेसहोल्डर प्रविष्टियां हैं। कोई काल्पनिक तिथि या परिणाम नहीं दिखाया जाता। सदैव amucontrollerexams.com पर जांचें।"
                        } else {
                            "Verification Policy: Notices below are transparent sample placeholders pointing directly to the official AMU Controller of Examinations portal. Dates, fees, and results are never fabricated."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label) },
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { item ->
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
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DemoPillBadge(label = item.categoryLabel(lang))
                            BookmarkIconButton(
                                isBookmarked = item.id in progress.bookmarkedUpdateIds,
                                onClick = { onToggleBookmark(item.id) },
                                tag = "bookmark_update_${item.id}",
                            )
                        }
                        Text(
                            text = item.title(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.summary(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Date: ${item.publicationDate} • Source: ${item.source}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { openExternalUrl(context, item.officialUrl) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.HI) "आधिकारिक स्रोत खोलें" else "Verify on Official Portal")
                        }
                    }
                }
            }
        }
    }
}
