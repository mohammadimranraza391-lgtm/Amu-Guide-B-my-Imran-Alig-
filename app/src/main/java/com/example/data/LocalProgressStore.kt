package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.MockTestAttempt
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "amu_guide_prefs")

data class UserProgressState(
    val language: AppLanguage = AppLanguage.EN,
    val darkThemeOverride: Boolean? = null,
    val bookmarkedCourseIds: Set<String> = emptySet(),
    val bookmarkedNoteIds: Set<String> = emptySet(),
    val bookmarkedUpdateIds: Set<String> = emptySet(),
    val completedDailyQuestionIds: Set<String> = emptySet(),
    val mockTestHistory: List<MockTestAttempt> = emptyList(),
    val demoStudentName: String = "",
    val demoTargetCourse: String = "Class XI Science",
)

class LocalProgressStore(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val historyListType = Types.newParameterizedType(List::class.java, MockTestAttempt::class.java)
    private val historyAdapter = moshi.adapter<List<MockTestAttempt>>(historyListType)

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = stringPreferencesKey("dark_theme")
        val BOOKMARKED_COURSES = stringSetPreferencesKey("bookmarked_courses")
        val BOOKMARKED_NOTES = stringSetPreferencesKey("bookmarked_notes")
        val BOOKMARKED_UPDATES = stringSetPreferencesKey("bookmarked_updates")
        val DAILY_COMPLETED = stringSetPreferencesKey("daily_completed")
        val MOCK_HISTORY = stringPreferencesKey("mock_history_json")
        val DEMO_STUDENT_NAME = stringPreferencesKey("demo_student_name")
        val DEMO_TARGET_COURSE = stringPreferencesKey("demo_target_course")
    }

    val progressFlow: Flow<UserProgressState> = context.dataStore.data.map { prefs ->
        val lang = if (prefs[Keys.LANGUAGE] == AppLanguage.HI.code) AppLanguage.HI else AppLanguage.EN
        val darkOverride = when (prefs[Keys.DARK_THEME]) {
            "true" -> true
            "false" -> false
            else -> null
        }
        val history = prefs[Keys.MOCK_HISTORY]?.let { raw ->
            runCatching { historyAdapter.fromJson(raw) }.getOrNull()
        } ?: emptyList()

        UserProgressState(
            language = lang,
            darkThemeOverride = darkOverride,
            bookmarkedCourseIds = prefs[Keys.BOOKMARKED_COURSES] ?: emptySet(),
            bookmarkedNoteIds = prefs[Keys.BOOKMARKED_NOTES] ?: emptySet(),
            bookmarkedUpdateIds = prefs[Keys.BOOKMARKED_UPDATES] ?: emptySet(),
            completedDailyQuestionIds = prefs[Keys.DAILY_COMPLETED] ?: emptySet(),
            mockTestHistory = history.sortedByDescending { it.timestampMillis },
            demoStudentName = prefs[Keys.DEMO_STUDENT_NAME] ?: "",
            demoTargetCourse = prefs[Keys.DEMO_TARGET_COURSE] ?: "Class XI Science",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = isDark.toString() }
    }

    suspend fun toggleCourseBookmark(courseId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_COURSES] ?: emptySet()
            prefs[Keys.BOOKMARKED_COURSES] = if (courseId in current) current - courseId else current + courseId
        }
    }

    suspend fun toggleNoteBookmark(noteId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_NOTES] ?: emptySet()
            prefs[Keys.BOOKMARKED_NOTES] = if (noteId in current) current - noteId else current + noteId
        }
    }

    suspend fun toggleUpdateBookmark(updateId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_UPDATES] ?: emptySet()
            prefs[Keys.BOOKMARKED_UPDATES] = if (updateId in current) current - updateId else current + updateId
        }
    }

    suspend fun markDailyQuestionCompleted(questionId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DAILY_COMPLETED] ?: emptySet()
            prefs[Keys.DAILY_COMPLETED] = current + questionId
        }
    }

    suspend fun saveMockAttempt(attempt: MockTestAttempt) {
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.MOCK_HISTORY]?.let { raw ->
                runCatching { historyAdapter.fromJson(raw) }.getOrNull()
            } ?: emptyList()
            val updated = (listOf(attempt) + existing).take(30)
            prefs[Keys.MOCK_HISTORY] = historyAdapter.toJson(updated)
        }
    }

    suspend fun saveDemoProfile(name: String, targetCourse: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEMO_STUDENT_NAME] = name.trim()
            prefs[Keys.DEMO_TARGET_COURSE] = targetCourse
        }
    }

    suspend fun clearProgressOnly() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.BOOKMARKED_COURSES)
            prefs.remove(Keys.BOOKMARKED_NOTES)
            prefs.remove(Keys.BOOKMARKED_UPDATES)
            prefs.remove(Keys.DAILY_COMPLETED)
            prefs.remove(Keys.MOCK_HISTORY)
        }
    }
}
