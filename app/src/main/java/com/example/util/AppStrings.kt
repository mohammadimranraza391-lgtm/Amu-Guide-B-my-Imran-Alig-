package com.example.util

import com.example.model.AppLanguage

data class LocalizedText(val en: String, val hi: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.HI) hi else en
}

object AppStrings {
    val brandFull = LocalizedText(
        "AMU Entrance Guide By Imran Alig",
        "AMU एंट्रेंस गाइड बाय इमरान अलीग",
    )
    val brandShort = LocalizedText("AMU Entrance Guide", "AMU एंट्रेंस गाइड")
    val tagline = LocalizedText(
        "Your Dream AMU, Your Preparation Starts Here.",
        "आपका सपना AMU, आपकी तैयारी यहीं से शुरू होती है।",
    )
    val heroSubtitle = LocalizedText(
        "Free bilingual notes, syllabus pathways, original DEMO mock tests, and official portal updates across School, UG & PG entrances.",
        "स्कूल, स्नातक और स्नातकोत्तर प्रवेश परीक्षाओं के लिए निःशुल्क नोट्स, सिलेबस, DEMO मॉक टेस्ट और अपडेट्स।",
    )
    val disclaimerShort = LocalizedText(
        "AMU Entrance Guide By Imran Alig is an independent educational initiative and is not affiliated with or officially endorsed by Aligarh Muslim University.",
        "AMU Entrance Guide By Imran Alig एक स्वतंत्र शैक्षिक पहल है और यह अलीगढ़ मुस्लिम विश्वविद्यालय से संबद्ध या आधिकारिक रूप से समर्थित नहीं है।",
    )

    // Bottom Navigation
    val navHome = LocalizedText("Home", "होम")
    val navCourses = LocalizedText("Courses", "कोर्स")
    val navPrepare = LocalizedText("Prepare", "तैयारी")
    val navTests = LocalizedText("Mock Tests", "मॉक टेस्ट")

    // Hero & Home Sections
    val searchPlaceholder = LocalizedText(
        "Search courses, notes, tests, updates...",
        "कोर्स, नोट्स, टेस्ट या अपडेट खोजें...",
    )
    val startPreparation = LocalizedText("Explore Courses", "कोर्स देखें")
    val takeDemoTest = LocalizedText("Take DEMO Test", "DEMO टेस्ट दें")
    val entranceCategories = LocalizedText("Entrance Categories", "प्रवेश श्रेणियां")
    val popularCourses = LocalizedText("Popular Courses", "लोकप्रिय पाठ्यक्रम")
    val freeStudyTools = LocalizedText("Free Preparation Hub", "निःशुल्क तैयारी केंद्र")
    val latestUpdatesTitle = LocalizedText("Admission Updates", "प्रवेश अपडेट्स")
    val viewAll = LocalizedText("View All", "सभी देखें")
    val dailyPracticeTitle = LocalizedText("Daily Practice Challenge", "दैनिक अभ्यास प्रश्न")
    val roadmapTitle = LocalizedText("4-Step Preparation Roadmap", "4-चरणीय तैयारी रोडमैप")
    val aboutFounderTitle = LocalizedText("About Imran Alig", "इमरान अलीग के बारे में")
    val faqTitle = LocalizedText("Frequently Asked Questions", "अक्सर पूछे जाने वाले प्रश्न")
    val contactTitle = LocalizedText("Contact & Community", "संपर्क एवं सहायता")

    // Verification & Demo Badges
    val verifiedPathway = LocalizedText("Verified Pathway", "सत्यापित पाठ्यक्रम")
    val verifyLatestGuide = LocalizedText("Verify Latest Guide", "नवीनतम गाइड जांचें")
    val demoBadge = LocalizedText("DEMO", "DEMO")
    val sampleNoticeBadge = LocalizedText("SAMPLE / PLACEHOLDER", "नमूना सूचना")
}
