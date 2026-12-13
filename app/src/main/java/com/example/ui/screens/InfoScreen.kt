package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.IndependentDisclaimerBanner
import com.example.ui.components.SubPageTopBar
import com.example.ui.components.openExternalUrl
import com.example.ui.navigation.InfoTab

@Composable
fun InfoScreen(
    initialTab: InfoTab,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val context = LocalContext.current

    val tabs = listOf(
        InfoTab.ABOUT to if (language == AppLanguage.HI) "परिचय" else "About Imran Alig",
        InfoTab.CONTACT to if (language == AppLanguage.HI) "संपर्क" else "Contact Us",
        InfoTab.PRIVACY to if (language == AppLanguage.HI) "गोपनीयता" else "Privacy Policy",
        InfoTab.TERMS to if (language == AppLanguage.HI) "नियम व शर्तें" else "Terms",
        InfoTab.DISCLAIMER to if (language == AppLanguage.HI) "अस्वीकरण" else "Disclaimer",
    )

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = tabs.first { it.first == activeTab }.second,
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            ScrollableTabRow(selectedTabIndex = activeTab.index, edgePadding = 12.dp) {
                tabs.forEach { (tab, label) ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = { Text(label) },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (activeTab) {
                    InfoTab.ABOUT -> {
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_mentor_imran),
                                    contentDescription = "Imran Alig portrait",
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "AMU Entrance Guide By Imran Alig",
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Text(
                                    text = "Your Dream AMU, Your Preparation Starts Here.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                        item {
                            InfoSectionCard(
                                title = if (language == AppLanguage.HI) "हमारा उद्देश्य" else "Our Educational Mission",
                                body = "AMU Entrance Guide By Imran Alig is an independent, free academic resource designed to help aspirants from every town and background navigate Aligarh Muslim University entrance exams clearly—from Class VI and Class IX to Class XI, Undergraduate (BA, BSc, BCom, BBA, BA LLB), and Postgraduate programmes.\n\nWe prioritize verified syllabus alignment, free bilingual revision notes, original DEMO practice tests, and transparent source links without misleading claims or guaranteed-admission promises.",
                            )
                        }
                        item {
                            InfoSectionCard(
                                title = "Content Architecture (Editable JSON)",
                                body = "All courses, bilingual notes, mock tests, daily practice questions, and sample notices are loaded cleanly from modular JSON files in app/src/main/assets/ (courses.json, study_materials.json, previous_papers.json, mock_tests.json, daily_practice.json, updates.json, guide_extras.json). This allows rapid, zero-cost updates and clean migration to Firebase Firestore with server-side authorization if an admin CMS is added later.",
                            )
                        }
                    }

                    InfoTab.CONTACT -> {
                        item {
                            InfoSectionCard(
                                title = if (language == AppLanguage.HI) "संपर्क एवं मार्गदर्शन" else "Reach Out & Student Support",
                                body = "Have a suggestion, syllabus correction, or note contribution? Use the configurable WhatsApp community channel placeholder below or verify official admission queries directly with the AMU Controller of Examinations.",
                            )
                        }
                        item {
                            Button(
                                onClick = {
                                    // Configurable WhatsApp placeholder link (replace with verified channel/number before release)
                                    openExternalUrl(context, "https://wa.me/?text=Hello%20AMU%20Entrance%20Guide%20By%20Imran%20Alig")
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("WhatsApp Support (Configurable Placeholder)")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { openExternalUrl(context, "https://www.amucontrollerexams.com/") },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Official AMU Controller Portal")
                            }
                        }
                    }

                    InfoTab.PRIVACY -> {
                        item {
                            InfoSectionCard(
                                title = "Privacy Policy",
                                body = "1. No Mandatory Accounts or Tracking: AMU Entrance Guide By Imran Alig does not collect personal credentials, passwords, or private telemetry.\n\n2. Local Storage Only: Language preference, theme mode, bookmarks, daily practice completions, and DEMO mock test history are stored locally on your device using Android DataStore.\n\n3. External Links: Tapping official AMU links opens your device browser to external domains governed by their own privacy policies.",
                            )
                        }
                    }

                    InfoTab.TERMS -> {
                        item {
                            InfoSectionCard(
                                title = "Terms & Conditions",
                                body = "1. Educational Purpose: All study notes, roadmap tips, and DEMO mock tests are provided strictly for free educational practice.\n\n2. No Official Guarantee: Practicing on this platform does not guarantee admission or exam scores.\n\n3. Copyright & Attribution: We do not host unauthorized copyrighted papers or copy official university logos/seals. All original notes and demo questions belong to AMU Entrance Guide By Imran Alig.",
                            )
                        }
                    }

                    InfoTab.DISCLAIMER -> {
                        item {
                            IndependentDisclaimerBanner(language = language)
                        }
                        item {
                            InfoSectionCard(
                                title = "Official Verification Notice",
                                body = "AMU Entrance Guide By Imran Alig is an independent educational initiative and is not affiliated with or officially endorsed by Aligarh Muslim University.\n\nAll course eligibility criteria, fee structures, application deadlines, exam dates, syllabi, answer keys, and final admission results must always be verified against the official AMU Guide to Admissions published at https://www.amucontrollerexams.com/.",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
