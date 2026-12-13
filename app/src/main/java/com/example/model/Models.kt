package com.example.model

import com.squareup.moshi.JsonClass

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी"),
}

@JsonClass(generateAdapter = true)
data class Course(
    val id: String,
    val level: String,
    val categoryLabelEn: String,
    val categoryLabelHi: String,
    val titleEn: String,
    val titleHi: String,
    val shortCode: String,
    val verificationStatus: String,
    val popular: Boolean,
    val summaryEn: String,
    val summaryHi: String,
    val subjects: List<String>,
    val syllabusEn: List<String>,
    val syllabusHi: List<String>,
    val guideNoteEn: String,
    val guideNoteHi: String,
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun categoryLabel(lang: AppLanguage) = if (lang == AppLanguage.HI) categoryLabelHi else categoryLabelEn
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.HI) summaryHi else summaryEn
    fun syllabus(lang: AppLanguage) = if (lang == AppLanguage.HI) syllabusHi else syllabusEn
    fun guideNote(lang: AppLanguage) = if (lang == AppLanguage.HI) guideNoteHi else guideNoteEn
    val isVerifiedPathway: Boolean get() = verificationStatus == "VERIFIED_PATHWAY"
}

@JsonClass(generateAdapter = true)
data class StudyNote(
    val id: String,
    val subjectEn: String,
    val subjectHi: String,
    val titleEn: String,
    val titleHi: String,
    val courseIds: List<String>,
    val language: String,
    val chapterTag: String,
    val summaryEn: String,
    val summaryHi: String,
    val contentEn: String,
    val contentHi: String,
    val keyPointsEn: List<String>,
    val keyPointsHi: List<String>,
    val pdfPlaceholderUrl: String,
) {
    fun subject(lang: AppLanguage) = if (lang == AppLanguage.HI) subjectHi else subjectEn
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.HI) summaryHi else summaryEn
    fun content(lang: AppLanguage) = if (lang == AppLanguage.HI) contentHi else contentEn
    fun keyPoints(lang: AppLanguage) = if (lang == AppLanguage.HI) keyPointsHi else keyPointsEn
}

@JsonClass(generateAdapter = true)
data class PreviousPaperGuide(
    val id: String,
    val courseId: String,
    val titleEn: String,
    val titleHi: String,
    val yearLabel: String,
    val subjectFocus: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val isPlaceholderResource: Boolean,
    val linkedMockTestId: String,
    val officialPortalUrl: String,
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun description(lang: AppLanguage) = if (lang == AppLanguage.HI) descriptionHi else descriptionEn
}

@JsonClass(generateAdapter = true)
data class MockQuestion(
    val id: String,
    val subjectEn: String,
    val subjectHi: String,
    val questionEn: String,
    val questionHi: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
) {
    fun subject(lang: AppLanguage) = if (lang == AppLanguage.HI) subjectHi else subjectEn
    fun question(lang: AppLanguage) = if (lang == AppLanguage.HI) questionHi else questionEn
    fun options(lang: AppLanguage) = if (lang == AppLanguage.HI) optionsHi else optionsEn
    fun explanation(lang: AppLanguage) = if (lang == AppLanguage.HI) explanationHi else explanationEn
}

@JsonClass(generateAdapter = true)
data class MockTest(
    val id: String,
    val courseId: String,
    val titleEn: String,
    val titleHi: String,
    val levelLabel: String,
    val durationMinutes: Int,
    val isDemo: Boolean,
    val descriptionEn: String,
    val descriptionHi: String,
    val questions: List<MockQuestion>,
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun description(lang: AppLanguage) = if (lang == AppLanguage.HI) descriptionHi else descriptionEn
}

@JsonClass(generateAdapter = true)
data class AdmissionUpdate(
    val id: String,
    val category: String,
    val categoryLabelEn: String,
    val categoryLabelHi: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val publicationDate: String,
    val source: String,
    val officialUrl: String,
    val isSamplePlaceholder: Boolean,
) {
    fun categoryLabel(lang: AppLanguage) = if (lang == AppLanguage.HI) categoryLabelHi else categoryLabelEn
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.HI) summaryHi else summaryEn
}

@JsonClass(generateAdapter = true)
data class RoadmapStep(
    val step: Int,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.HI) titleHi else titleEn
    fun desc(lang: AppLanguage) = if (lang == AppLanguage.HI) descHi else descEn
}

@JsonClass(generateAdapter = true)
data class FaqItem(
    val id: String,
    val qEn: String,
    val qHi: String,
    val aEn: String,
    val aHi: String,
) {
    fun question(lang: AppLanguage) = if (lang == AppLanguage.HI) qHi else qEn
    fun answer(lang: AppLanguage) = if (lang == AppLanguage.HI) aHi else aEn
}

@JsonClass(generateAdapter = true)
data class GuideExtras(
    val roadmap: List<RoadmapStep>,
    val faqs: List<FaqItem>,
)

@JsonClass(generateAdapter = true)
data class MockTestAttempt(
    val attemptId: String,
    val testId: String,
    val titleEn: String,
    val titleHi: String,
    val score: Int,
    val totalQuestions: Int,
    val skippedCount: Int,
    val timeSpentSeconds: Int,
    val timestampMillis: Long,
) {
    val accuracyPercent: Int
        get() = if (totalQuestions > 0) ((score.toFloat() / totalQuestions) * 100).toInt() else 0
}

data class MockTestResultDetail(
    val test: MockTest,
    val selectedAnswers: Map<Int, Int>,
    val markedForReview: Set<Int>,
    val score: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val timeSpentSeconds: Int,
)
