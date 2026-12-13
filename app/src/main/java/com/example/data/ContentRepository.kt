package com.example.data

import android.content.Context
import com.example.model.AdmissionUpdate
import com.example.model.Course
import com.example.model.GuideExtras
import com.example.model.MockQuestion
import com.example.model.MockTest
import com.example.model.PreviousPaperGuide
import com.example.model.StudyNote
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppContentBundle(
    val courses: List<Course> = emptyList(),
    val studyNotes: List<StudyNote> = emptyList(),
    val previousPapers: List<PreviousPaperGuide> = emptyList(),
    val mockTests: List<MockTest> = emptyList(),
    val dailyPractice: List<MockQuestion> = emptyList(),
    val updates: List<AdmissionUpdate> = emptyList(),
    val extras: GuideExtras = GuideExtras(emptyList(), emptyList()),
)

class ContentRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    suspend fun loadAllContent(): AppContentBundle = withContext(Dispatchers.IO) {
        AppContentBundle(
            courses = parseList("courses.json"),
            studyNotes = parseList("study_materials.json"),
            previousPapers = parseList("previous_papers.json"),
            mockTests = parseList("mock_tests.json"),
            dailyPractice = parseList("daily_practice.json"),
            updates = parseList("updates.json"),
            extras = parseObject("guide_extras.json") ?: GuideExtras(emptyList(), emptyList()),
        )
    }

    private inline fun <reified T> parseList(assetFileName: String): List<T> {
        return runCatching {
            val json = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
            val type = Types.newParameterizedType(List::class.java, T::class.java)
            val adapter = moshi.adapter<List<T>>(type)
            adapter.fromJson(json) ?: emptyList()
        }.getOrElse { emptyList() }
    }

    private inline fun <reified T> parseObject(assetFileName: String): T? {
        return runCatching {
            val json = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
            val adapter = moshi.adapter(T::class.java)
            adapter.fromJson(json)
        }.getOrNull()
    }
}
