package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContentBundle
import com.example.data.ContentRepository
import com.example.data.LocalProgressStore
import com.example.data.UserProgressState
import com.example.model.AdmissionUpdate
import com.example.model.AppLanguage
import com.example.model.Course
import com.example.model.MockQuestion
import com.example.model.MockTest
import com.example.model.MockTestAttempt
import com.example.model.MockTestResultDetail
import com.example.model.PreviousPaperGuide
import com.example.model.StudyNote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface ContentUiState {
    data object Loading : ContentUiState
    data class Ready(val bundle: AppContentBundle) : ContentUiState
    data class Error(val message: String) : ContentUiState
}

data class GlobalSearchResults(
    val courses: List<Course> = emptyList(),
    val notes: List<StudyNote> = emptyList(),
    val papers: List<PreviousPaperGuide> = emptyList(),
    val mockTests: List<MockTest> = emptyList(),
    val dailyQuestions: List<MockQuestion> = emptyList(),
    val updates: List<AdmissionUpdate> = emptyList(),
) {
    val totalCount: Int
        get() = courses.size + notes.size + papers.size + mockTests.size + dailyQuestions.size + updates.size
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContentRepository(application.applicationContext)
    private val progressStore = LocalProgressStore(application.applicationContext)

    private val _contentState = MutableStateFlow<ContentUiState>(ContentUiState.Loading)
    val contentState: StateFlow<ContentUiState> = _contentState.asStateFlow()

    val userProgress: StateFlow<UserProgressState> = progressStore.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProgressState(),
    )

    private val _lastTestResult = MutableStateFlow<MockTestResultDetail?>(null)
    val lastTestResult: StateFlow<MockTestResultDetail?> = _lastTestResult.asStateFlow()

    init {
        loadContent()
    }

    fun loadContent() {
        viewModelScope.launch {
            _contentState.value = ContentUiState.Loading
            val bundle = repository.loadAllContent()
            if (bundle.courses.isEmpty()) {
                _contentState.value = ContentUiState.Error("Unable to load local guide content.")
            } else {
                _contentState.value = ContentUiState.Ready(bundle)
            }
        }
    }

    fun toggleLanguage() {
        val next = if (userProgress.value.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        viewModelScope.launch { progressStore.setLanguage(next) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { progressStore.setLanguage(language) }
    }

    fun toggleDarkTheme(currentIsDark: Boolean) {
        viewModelScope.launch { progressStore.setDarkTheme(!currentIsDark) }
    }

    fun toggleCourseBookmark(courseId: String) {
        viewModelScope.launch { progressStore.toggleCourseBookmark(courseId) }
    }

    fun toggleNoteBookmark(noteId: String) {
        viewModelScope.launch { progressStore.toggleNoteBookmark(noteId) }
    }

    fun toggleUpdateBookmark(updateId: String) {
        viewModelScope.launch { progressStore.toggleUpdateBookmark(updateId) }
    }

    fun markDailyQuestionCompleted(questionId: String) {
        viewModelScope.launch { progressStore.markDailyQuestionCompleted(questionId) }
    }

    fun saveDemoProfile(name: String, targetCourse: String) {
        viewModelScope.launch { progressStore.saveDemoProfile(name, targetCourse) }
    }

    fun clearLocalDemoProgress() {
        viewModelScope.launch { progressStore.clearProgressOnly() }
    }

    fun submitMockTest(
        test: MockTest,
        selectedAnswers: Map<Int, Int>,
        markedForReview: Set<Int>,
        timeSpentSeconds: Int,
    ): MockTestResultDetail {
        var correct = 0
        var incorrect = 0
        var skipped = 0
        test.questions.forEachIndexed { index, q ->
            val selected = selectedAnswers[index]
            when {
                selected == null -> skipped++
                selected == q.correctIndex -> correct++
                else -> incorrect++
            }
        }
        val result = MockTestResultDetail(
            test = test,
            selectedAnswers = selectedAnswers,
            markedForReview = markedForReview,
            score = correct,
            correctCount = correct,
            incorrectCount = incorrect,
            skippedCount = skipped,
            timeSpentSeconds = timeSpentSeconds,
        )
        _lastTestResult.value = result
        viewModelScope.launch {
            progressStore.saveMockAttempt(
                MockTestAttempt(
                    attemptId = UUID.randomUUID().toString(),
                    testId = test.id,
                    titleEn = test.titleEn,
                    titleHi = test.titleHi,
                    score = correct,
                    totalQuestions = test.questions.size,
                    skippedCount = skipped,
                    timeSpentSeconds = timeSpentSeconds,
                    timestampMillis = System.currentTimeMillis(),
                )
            )
        }
        return result
    }

    fun searchAll(query: String): GlobalSearchResults {
        val trimmed = query.trim().lowercase()
        val bundle = (contentState.value as? ContentUiState.Ready)?.bundle ?: return GlobalSearchResults()
        if (trimmed.isEmpty()) return GlobalSearchResults()

        return GlobalSearchResults(
            courses = bundle.courses.filter { c ->
                c.titleEn.lowercase().contains(trimmed) ||
                    c.titleHi.lowercase().contains(trimmed) ||
                    c.summaryEn.lowercase().contains(trimmed) ||
                    c.subjects.any { it.lowercase().contains(trimmed) } ||
                    c.shortCode.lowercase().contains(trimmed)
            },
            notes = bundle.studyNotes.filter { n ->
                n.titleEn.lowercase().contains(trimmed) ||
                    n.titleHi.lowercase().contains(trimmed) ||
                    n.subjectEn.lowercase().contains(trimmed) ||
                    n.summaryEn.lowercase().contains(trimmed)
            },
            papers = bundle.previousPapers.filter { p ->
                p.titleEn.lowercase().contains(trimmed) ||
                    p.titleHi.lowercase().contains(trimmed) ||
                    p.subjectFocus.lowercase().contains(trimmed)
            },
            mockTests = bundle.mockTests.filter { m ->
                m.titleEn.lowercase().contains(trimmed) ||
                    m.titleHi.lowercase().contains(trimmed) ||
                    m.levelLabel.lowercase().contains(trimmed)
            },
            dailyQuestions = bundle.dailyPractice.filter { q ->
                q.questionEn.lowercase().contains(trimmed) ||
                    q.subjectEn.lowercase().contains(trimmed)
            },
            updates = bundle.updates.filter { u ->
                u.titleEn.lowercase().contains(trimmed) ||
                    u.titleHi.lowercase().contains(trimmed) ||
                    u.categoryLabelEn.lowercase().contains(trimmed)
            },
        )
    }
}
